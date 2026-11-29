"""Compares Jumbo's nutrition table against Open Food Facts for every collected product.

Usage:  python comparar.py
Input:  datos/jumbo.json, datos/off/<ean>.json, datos/rotulos.json (values read from label photos)
Output: salida/revision.json (feeds revision.html)
"""
import json
import math
import statistics
from pathlib import Path

ROOT = Path(__file__).parent
JUMBO_FILE = ROOT / "datos" / "jumbo.json"
OFF_CACHE_DIR = ROOT / "datos" / "off"
LABELS_FILE = ROOT / "datos" / "rotulos.json"
OUTPUT_FILE = ROOT / "salida" / "revision.json"

MACROS = ("kcal", "proteinas_g", "carbohidratos_g", "grasas_g")
JUMBO_FIELDS = {
    "kcal": "energy_value",
    "proteinas_g": "protein_value",
    "carbohidratos_g": "carb_value",
    "grasas_g": "fat_total_value",
    "grasas_saturadas_g": "fat_sat_value",
    "azucares_g": "sugars_value",
    "fibra_g": "fiber_value",
    "sodio_mg": "sodium_value",
}
OFF_FIELDS = {
    "kcal": "energy-kcal_100g",
    "proteinas_g": "proteins_100g",
    "carbohidratos_g": "carbohydrates_100g",
    "grasas_g": "fat_100g",
    "grasas_saturadas_g": "saturated-fat_100g",
    "azucares_g": "sugars_100g",
    "fibra_g": "fiber_100g",
    "sodio_mg": "sodium_100g",
}
KJ_PER_KCAL = 4.184
MG_PER_G = 1000
REFERENCE_AMOUNT = 100
RELATIVE_TOLERANCE = 0.10
MIN_KCAL_TOLERANCE = 10
MIN_GRAMS_TOLERANCE = 1.0
# A label rounds each value per portion; scaled to 100 g that rounding grows.
LABEL_ROUNDING_PER_PORTION = 0.5
# kcal plus at least one of protein, carbs and fat: drinks only carry kcal and carbs.
MIN_LOADED_MACROS = 2
# No food goes over pure fat (9 kcal/g); a reading above it is the wrong one.
MAX_KCAL_PER_100 = 900

AS_PER_100 = "por_100"
AS_PER_PORTION = "por_porcion"
MIN_CONFIRMED_FOR_MEDIAN = 2
MIN_RATIO_TO_MEDIAN = 0.6
MAX_RATIO_TO_MEDIAN = 1.7
READING_LABELS = {AS_PER_100: "tal cual", AS_PER_PORTION: "÷ porción"}

MATCH = "coincide"
MISMATCH = "difiere"
ONLY_JUMBO = "solo_jumbo"
ONLY_OFF = "solo_off"
NO_DATA = "sin_datos"
FROM_LABEL = "rotulo"
DOUBTFUL = "dudoso"


def main():
    products = json.loads(JUMBO_FILE.read_text(encoding="utf-8"))
    labels = load_labels()
    reviewed = [review(product, load_off(product["ean"]), labels.get(product["ean"])) for product in products]
    propose_by_category(reviewed)
    flag_outliers(reviewed)
    OUTPUT_FILE.parent.mkdir(exist_ok=True)
    OUTPUT_FILE.write_text(json.dumps(reviewed, ensure_ascii=False, indent=1), encoding="utf-8")
    print_summary(reviewed)


def load_labels():
    if not LABELS_FILE.exists():
        return {}
    return json.loads(LABELS_FILE.read_text(encoding="utf-8"))


def load_off(ean):
    path = OFF_CACHE_DIR / f"{ean}.json"
    if not path.exists():
        return {}
    record = json.loads(path.read_text(encoding="utf-8"))
    return record.get("product") or {}


def review(product, off_product, label):
    jumbo_readings = read_jumbo(product["tabla"])
    off_values = read_off(off_product)
    status, reading = classify(jumbo_readings, off_values)
    chosen, source = choose_values(status, reading, jumbo_readings, off_values, label)
    if label:
        status = FROM_LABEL
    return {
        **{key: product[key] for key in ("ean", "nombre", "marca", "grupo", "categoria", "momentos", "contenido_neto", "url", "imagenes")},
        "porcion": portion_text(product["tabla"]),
        "unidad_base": base_unit(product["tabla"], off_product),
        "jumbo": jumbo_readings,
        "off": off_values,
        "off_nombre": off_product.get("product_name", ""),
        "off_imagen_tabla": off_product.get("image_nutrition_url", ""),
        "rotulo": label,
        "estado": status,
        "lectura_jumbo": reading,
        "elegido": chosen,
        "fuente": source,
        "atwater_cierra": closes_atwater(chosen),
    }


def read_jumbo(table):
    """Returns the table read both ways, because Jumbo mixes per-100 and per-portion values."""
    if not table or table.get("energy_value") is None:
        return {}
    as_per_100 = {name: table.get(field) for name, field in JUMBO_FIELDS.items()}
    portion = table.get("portion_value") or 0
    if portion <= 0:
        return {AS_PER_100: as_per_100}
    as_per_portion = {name: scale(value, REFERENCE_AMOUNT / portion) for name, value in as_per_100.items()}
    return {AS_PER_100: as_per_100, AS_PER_PORTION: as_per_portion, "porcion_g": portion}


def read_off(off_product):
    nutriments = off_product.get("nutriments") or {}
    values = {name: nutriments.get(field) for name, field in OFF_FIELDS.items()}
    if values["kcal"] is None and nutriments.get("energy_100g") is not None:
        values["kcal"] = nutriments["energy_100g"] / KJ_PER_KCAL
    if values["sodio_mg"] is not None:
        values["sodio_mg"] = values["sodio_mg"] * MG_PER_G
    if any(values[name] is None for name in MACROS):
        return {}
    return {name: scale(value, 1) for name, value in values.items()}


def classify(jumbo_readings, off_values):
    if not jumbo_readings and not off_values:
        return NO_DATA, None
    if not off_values:
        return ONLY_JUMBO, None
    if not jumbo_readings:
        return ONLY_OFF, None
    portion = jumbo_readings.get("porcion_g")
    for reading in (AS_PER_100, AS_PER_PORTION):
        if reading in jumbo_readings and agrees(jumbo_readings[reading], off_values, portion):
            return MATCH, reading
    return MISMATCH, None


def agrees(jumbo_values, off_values, portion):
    """Compares only what Jumbo loaded: it often leaves carbs or fat empty."""
    loaded = [name for name in MACROS if jumbo_values[name] is not None]
    if "kcal" not in loaded or len(loaded) < MIN_LOADED_MACROS:
        return False
    return all(is_close(jumbo_values[name], off_values[name], name, portion) for name in loaded)


def is_close(jumbo_value, off_value, name, portion):
    minimum = MIN_KCAL_TOLERANCE if name == "kcal" else MIN_GRAMS_TOLERANCE
    rounding = LABEL_ROUNDING_PER_PORTION * REFERENCE_AMOUNT / portion if portion and name != "kcal" else 0
    tolerance = max(RELATIVE_TOLERANCE * abs(off_value), minimum, rounding)
    return abs(jumbo_value - off_value) <= tolerance


def choose_values(status, reading, jumbo_readings, off_values, label):
    if label:
        return label["valores"], "Rótulo (foto)"
    if status == MATCH:
        return off_values, "Open Food Facts, coincide con Jumbo"
    if status == ONLY_OFF:
        return off_values, "Open Food Facts, sin tabla en Jumbo"
    if status == MISMATCH:
        return propose_closest_to(jumbo_readings, off_values, "la más cercana a OFF")
    if status == ONLY_JUMBO:
        return propose_plausible(jumbo_readings)
    return {}, ""


def propose_closest_to(jumbo_readings, reference, reason):
    """When the sources differ, OFF is usually the wrong one: keep Jumbo, read the way closest to the reference."""
    readings = plausible_readings(jumbo_readings)
    if not readings:
        return {}, ""
    name = min(readings, key=lambda reading: kcal_distance(jumbo_readings[reading], reference))
    return jumbo_readings[name], f"Jumbo {READING_LABELS[name]} ({reason}: revisar rótulo)"


def propose_plausible(jumbo_readings):
    readings = plausible_readings(jumbo_readings)
    if len(readings) != 1:
        return {}, ""
    return jumbo_readings[readings[0]], f"Jumbo {READING_LABELS[readings[0]]} (única lectura posible: revisar rótulo)"


def propose_by_category(reviewed):
    """Picks the Jumbo reading nearest to the category's confirmed median kcal.

    Mismatches use it only when OFF's own numbers do not add up (often per-portion values in OFF).
    """
    medians = confirmed_kcal_medians(reviewed)
    for item in reviewed:
        if item["estado"] not in (ONLY_JUMBO, MISMATCH) or item["categoria"] not in medians:
            continue
        if item["estado"] == ONLY_JUMBO and item["elegido"]:
            continue
        if item["estado"] == MISMATCH and is_usable_reference(item["off"]):
            continue
        chosen, source = propose_closest_to(item["jumbo"], {"kcal": medians[item["categoria"]]}, "la más cercana a su categoría")
        if chosen:
            item["elegido"], item["fuente"] = chosen, source
            item["atwater_cierra"] = closes_atwater(chosen)


def is_usable_reference(off_values):
    return off_values["kcal"] > 0 and closes_atwater(off_values)


def flag_outliers(reviewed):
    """Jumbo-only values far from their category's confirmed median go to manual review."""
    medians = confirmed_kcal_medians(reviewed)
    for item in reviewed:
        if item["estado"] != ONLY_JUMBO or not item["elegido"] or item["categoria"] not in medians:
            continue
        ratio = (item["elegido"]["kcal"] + 1) / (medians[item["categoria"]] + 1)
        if not MIN_RATIO_TO_MEDIAN <= ratio <= MAX_RATIO_TO_MEDIAN:
            item["estado"] = DOUBTFUL


def confirmed_kcal_medians(reviewed):
    kcal_by_category = {}
    for item in reviewed:
        if item["estado"] in (MATCH, FROM_LABEL):
            kcal_by_category.setdefault(item["categoria"], []).append(item["elegido"]["kcal"])
    return {category: statistics.median(values) for category, values in kcal_by_category.items()
            if len(values) >= MIN_CONFIRMED_FOR_MEDIAN}


def plausible_readings(jumbo_readings):
    return [name for name in (AS_PER_100, AS_PER_PORTION)
            if name in jumbo_readings and (jumbo_readings[name]["kcal"] or 0) <= MAX_KCAL_PER_100]


def kcal_distance(values, off_values):
    return abs(math.log((values["kcal"] + 1) / (off_values["kcal"] + 1)))


def closes_atwater(values):
    """Checks that kcal roughly match 4/4/9 kcal per gram of protein, carbs and fat."""
    if not values or any(values.get(name) is None for name in MACROS):
        return None
    estimated = 4 * values["proteinas_g"] + 4 * values["carbohidratos_g"] + 9 * values["grasas_g"]
    return abs(estimated - values["kcal"]) <= max(0.15 * values["kcal"], 20)


def portion_text(table):
    if not table:
        return ""
    return f'{table.get("portion_text") or ""} ({table.get("portion_value")} {table.get("portion_unit_name") or ""})'.strip()


def base_unit(table, off_product):
    """Jumbo's portion unit wins when present: OFF sometimes marks solids as per 100 ml."""
    unit = ((table or {}).get("portion_unit_name") or "").lower()
    if unit:
        return "ml" if unit in ("ml", "cc", "l") else "g"
    return "ml" if off_product.get("nutrition_data_per") == "100ml" else "g"


def scale(value, factor):
    return None if value is None else rounded(value * factor)


def rounded(value):
    return round(value, 2)


def print_summary(reviewed):
    counts = {}
    for item in reviewed:
        counts[item["estado"]] = counts.get(item["estado"], 0) + 1
    readings = {}
    for item in reviewed:
        if item["lectura_jumbo"]:
            readings[item["lectura_jumbo"]] = readings.get(item["lectura_jumbo"], 0) + 1
    print(f"Total: {len(reviewed)}")
    print("Estados:", counts)
    print("Lectura de Jumbo cuando coincide:", readings)
    print("Atwater no cierra:", sum(1 for item in reviewed if item["atwater_cierra"] is False))


if __name__ == "__main__":
    main()
