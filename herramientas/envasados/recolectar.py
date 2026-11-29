"""Collects packaged products from Jumbo (VTEX) and their Open Food Facts record.

Usage:  python recolectar.py
Output: datos/jumbo.json; caches in datos/jumbo_busquedas/ and datos/off/ (re-runs skip what exists).
"""
import ast
import hashlib
import json
import time
import urllib.error
import urllib.parse
import urllib.request
from collections import namedtuple
from pathlib import Path

from cuotas import CATEGORY_QUOTAS, SEARCH_QUOTAS

JUMBO_SEARCH_URL = "https://www.jumbo.com.ar/api/catalog_system/pub/products/search/"
OFF_SEARCH_URL = "https://world.openfoodfacts.org/api/v2/search"
OFF_FIELDS = "product_name,brands,nutriments,image_nutrition_url,image_front_url,serving_size,nutrition_data_per"
USER_AGENT = "TablesFoodCatalog/0.1 (personal non-commercial project)"
VTEX_MAX_PAGE = 50
OFF_BATCH_SIZE = 50
# OFF allows about 10 searches per minute.
OFF_DELAY_SECONDS = 7
MAX_ATTEMPTS = 4
RETRY_DELAY_SECONDS = 3
SERVER_ERROR = 500
TOO_MANY_REQUESTS = 429
RATE_LIMIT_WAIT_SECONDS = 60
VARIABLE_WEIGHT_PREFIX = "2"
VALID_EAN_LENGTHS = (8, 12, 13, 14)
# Jumbo departments with food: Almacén, Bebidas, Frutas y Verduras, Carnes, Pescados,
# Quesos y Fiambres, Lácteos, Congelados, Panadería and Rotisería. Text searches also hit pet food and soap.
FOOD_DEPARTMENTS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"}

Category = namedtuple("Category", "group label moments")

DATA_DIR = Path(__file__).parent / "datos"
OFF_CACHE_DIR = DATA_DIR / "off"
JUMBO_CACHE_DIR = DATA_DIR / "jumbo_busquedas"
JUMBO_FILE = DATA_DIR / "jumbo.json"


def main():
    OFF_CACHE_DIR.mkdir(parents=True, exist_ok=True)
    JUMBO_CACHE_DIR.mkdir(parents=True, exist_ok=True)
    products = collect_jumbo_products()
    JUMBO_FILE.write_text(json.dumps(products, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"Jumbo: {len(products)} productos")
    fetch_off_records([product["ean"] for product in products])


def collect_jumbo_products():
    products_by_ean = {}
    for group, label, category_path, quota, moments in CATEGORY_QUOTAS:
        query = {"fq": f"C:/{category_path}/"}
        add_top_sellers(products_by_ean, Category(group, label, moments), query, quota)
    for group, label, text, quota, moments in SEARCH_QUOTAS:
        add_top_sellers(products_by_ean, Category(group, label, moments), {"ft": text}, quota)
    return list(products_by_ean.values())


def add_top_sellers(products_by_ean, category, query, quota):
    added = 0
    for raw in search_jumbo({**query, "O": "OrderByTopSaleDESC"}):
        if added == quota:
            break
        product = to_product(raw, category)
        if product and product["ean"] not in products_by_ean:
            products_by_ean[product["ean"]] = product
            added += 1
    print(f"  {category.label}: {added}/{quota}")


def search_jumbo(query):
    url = JUMBO_SEARCH_URL + "?" + urllib.parse.urlencode({**query, "_from": 0, "_to": VTEX_MAX_PAGE - 1}, quote_via=urllib.parse.quote)
    # VTEX rejects "+" as a space in ft, it needs %20.
    cache_file = JUMBO_CACHE_DIR / (hashlib.sha1(url.encode()).hexdigest() + ".json")
    if cache_file.exists():
        return json.loads(cache_file.read_text(encoding="utf-8"))
    results = get_json(url)
    cache_file.write_text(json.dumps(results, ensure_ascii=False), encoding="utf-8")
    return results


def to_product(raw, category):
    sku = raw["items"][0]
    ean = (sku.get("ean") or "").strip()
    if not is_catalog_ean(ean) or not is_food(raw):
        return None
    return {
        "ean": ean,
        "nombre": raw["productName"],
        "marca": raw.get("brand", ""),
        "grupo": category.group,
        "categoria": category.label,
        "momentos": list(category.moments),
        "contenido_neto": first_value(raw, "Contenido Neto"),
        "url": raw.get("link", ""),
        "imagenes": [image["imageUrl"].split("?")[0] for image in sku.get("images", [])],
        "tabla": parse_nutrition_table(first_value(raw, "Tabla Nutricional")),
    }


def is_food(raw):
    department = raw["categoriesIds"][-1].strip("/")
    return department in FOOD_DEPARTMENTS


def is_catalog_ean(ean):
    return ean.isdigit() and len(ean) in VALID_EAN_LENGTHS and not ean.startswith(VARIABLE_WEIGHT_PREFIX)


def first_value(raw, key):
    values = raw.get(key) or [""]
    return values[0]


def parse_nutrition_table(text):
    if not text.startswith(("{", "[")):
        return None
    # Jumbo stores the table as a Python dict literal, not JSON.
    table = ast.literal_eval(text)
    return table[0] if isinstance(table, list) else table


def fetch_off_records(eans):
    pending = [ean for ean in eans if not (OFF_CACHE_DIR / f"{ean}.json").exists()]
    print(f"OFF: {len(pending)} pendientes de {len(eans)}")
    for start in range(0, len(pending), OFF_BATCH_SIZE):
        batch = pending[start:start + OFF_BATCH_SIZE]
        found = search_off(batch)
        for ean in batch:
            product = found.get(ean)
            record = {"status": 1, "code": ean, "product": product} if product else {"status": 0, "code": ean}
            (OFF_CACHE_DIR / f"{ean}.json").write_text(json.dumps(record, ensure_ascii=False), encoding="utf-8")
        print(f"  OFF {start + len(batch)}/{len(pending)}: {len(found)} encontrados")
        time.sleep(OFF_DELAY_SECONDS)


def search_off(eans):
    """One search request for many barcodes: OFF throttles single-product reads hard."""
    query = {"code": ",".join(eans), "fields": "code," + OFF_FIELDS, "page_size": OFF_BATCH_SIZE}
    response = get_json(OFF_SEARCH_URL + "?" + urllib.parse.urlencode(query, safe=","))
    return {product["code"]: product for product in response.get("products", [])}


def get_json(url):
    for attempt in range(1, MAX_ATTEMPTS + 1):
        try:
            return read_json(url)
        except urllib.error.HTTPError as error:
            if not is_retryable(error) or attempt == MAX_ATTEMPTS:
                raise
            time.sleep(retry_delay(error, attempt))


def is_retryable(error):
    return error.code == TOO_MANY_REQUESTS or error.code >= SERVER_ERROR


def retry_delay(error, attempt):
    if error.code == TOO_MANY_REQUESTS:
        return int(error.headers.get("Retry-After") or RATE_LIMIT_WAIT_SECONDS)
    return RETRY_DELAY_SECONDS * attempt


def read_json(url):
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.loads(response.read().decode("utf-8"))


if __name__ == "__main__":
    main()
