"""Exports the accepted products to salida/envasados.csv, in the same shape as alimento.csv.

Usage:  python exportar.py   (after comparar.py)
Manual review decisions (remove, approve, corrected values or portion) come from datos/decisiones.json.
Values are given per `cantidad_referencia`: the whole portion for what is eaten as a unit
(a yogurt pot, a slice of bread, an alfajor), 100 ml for drinks and 100 g for the rest.
"""
import csv
import json
import re
from pathlib import Path

from cuotas import CATEGORY_QUOTAS, SEARCH_QUOTAS, FITNESS

ROOT = Path(__file__).parent
REVIEW_FILE = ROOT / "salida" / "revision.json"
LABEL_IMAGES_FILE = ROOT / "datos" / "rotulo_jumbo.json"
DECISIONS_FILE = ROOT / "datos" / "decisiones.json"
OUTPUT_FILE = ROOT / "salida" / "envasados.csv"

ACCEPTED_STATUSES = {"coincide", "rotulo", "solo_off", "solo_jumbo"}
REMOVE = "sacar"
APPROVE = "aprobar"
EATEN_AS_A_UNIT = {
    "Yogures descremados", "Yogures enteros", "Postres lácteos", "Quesos untables",
    "Panificados envasados", "Panificados de panadería", "Huevos", "Hamburguesas y milanesas",
    "Mantecas y margarinas", "Dulce de leche", "Mermeladas", "Aderezos",
    "Galletitas dulces", "Galletitas saladas", "Bizcochuelos y budines", "Alfajores", "Chocolates",
    "Caramelos y chicles", "Bocaditos y postres", "Turrones y grageas", "Barras de cereal",
    "Pizzas y empanadas congeladas",
}
REFERENCE_AMOUNT = 100
VALUE_COLUMNS = {
    "calorias_kcal": "kcal",
    "proteinas_g": "proteinas_g",
    "grasas_g": "grasas_g",
    "carbohidratos_disponibles_g": "carbohidratos_g",
    "azucares_g": "azucares_g",
    "fibra_g": "fibra_g",
    "grasas_saturadas_g": "grasas_saturadas_g",
    "sodio_mg": "sodio_mg",
}
COLUMNS = ["ean", "nombre", "marca", "categoria", "grupo", "momentos", "cantidad_referencia", "unidad_base",
           "base_referencia", *VALUE_COLUMNS, "fuente", "fuente_ref", "img_portada", "img_rotulo"]
OFF_PRODUCT_PAGE = "https://world.openfoodfacts.org/product/{ean}"
OFF_THUMBNAIL_SIZE = ".400.jpg"
OFF_FULL_SIZE = ".full.jpg"


def main():
    check_category_names()
    reviewed = json.loads(REVIEW_FILE.read_text(encoding="utf-8"))
    label_images = json.loads(LABEL_IMAGES_FILE.read_text(encoding="utf-8"))
    decisions = json.loads(DECISIONS_FILE.read_text(encoding="utf-8"))
    rows = [to_row(apply_decision(item, decisions.get(item["ean"], {})), label_images.get(item["ean"]))
            for item in reviewed if is_accepted(item, decisions.get(item["ean"], {}))]
    with OUTPUT_FILE.open("w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=COLUMNS)
        writer.writeheader()
        writer.writerows(rows)
    with_label = sum(1 for row in rows if row["img_rotulo"])
    print(f"CSV: {OUTPUT_FILE} ({len(rows)} productos, {with_label} con foto del rótulo)")


def check_category_names():
    known = {label for _, label, *_ in CATEGORY_QUOTAS + SEARCH_QUOTAS}
    unknown = EATEN_AS_A_UNIT - known
    if unknown:
        raise ValueError(f"Unknown categories in EATEN_AS_A_UNIT: {unknown}")


def is_accepted(item, decision):
    """Manual decisions win; without one, only statuses that need no review get in."""
    action = decision.get("accion")
    if action == REMOVE:
        return False
    has_values = bool(item["elegido"] or decision.get("valores"))
    return has_values and (action == APPROVE or item["estado"] in ACCEPTED_STATUSES)


def apply_decision(item, decision):
    """Returns the item with the values and portion corrected by hand during the review."""
    corrected = {**item, "elegido": {**item["elegido"], **decision.get("valores", {})}}
    if "porcion" in decision:
        corrected["porcion_forzada"] = decision["porcion"]
    if decision.get("valores"):
        corrected["fuente"] = f'{item["fuente"]}; corregido a mano con el rótulo'
    return corrected


def to_row(item, label_image_number):
    amount, description = reference_for(item)
    factor = amount / REFERENCE_AMOUNT
    values = {column: scaled(item["elegido"].get(key), factor) for column, key in VALUE_COLUMNS.items()}
    return {
        "ean": item["ean"],
        "nombre": item["nombre"],
        "marca": item["marca"],
        "categoria": item["categoria"],
        "grupo": item["grupo"],
        "momentos": "|".join(item["momentos"]),
        "cantidad_referencia": round(amount, 2),
        "unidad_base": item["unidad_base"],
        "base_referencia": description,
        **values,
        "fuente": item["fuente"],
        "fuente_ref": f'{item["url"]} ; {OFF_PRODUCT_PAGE.format(ean=item["ean"])}',
        "img_portada": item["imagenes"][0] if item["imagenes"] else "",
        "img_rotulo": label_image(item, label_image_number),
    }


def reference_for(item):
    """Returns how much the values refer to, and that amount described for people."""
    unit = item["unidad_base"]
    if "porcion_forzada" in item:
        forced = item["porcion_forzada"]
        return forced["cantidad"], f'{forced["texto"]} ({forced["cantidad"]:g} {unit})'
    portion = item["jumbo"].get("porcion_g")
    if portion and is_eaten_as_a_unit(item):
        return portion, portion_description(item["porcion"], portion, unit)
    return REFERENCE_AMOUNT, f"{REFERENCE_AMOUNT} {unit}"


def is_eaten_as_a_unit(item):
    if item["categoria"] in EATEN_AS_A_UNIT:
        return True
    return item["grupo"] == FITNESS and item["unidad_base"] == "g"


def portion_description(portion_text, portion, unit):
    # Jumbo's portion text looks like "1 pote (190 g)"; keep just the words before the amount.
    words = re.sub(r"\(.*\)$", "", portion_text).strip()
    amount = f"{portion:g} {unit}"
    return f"{words} ({amount})" if words else amount


def label_image(item, label_image_number):
    if label_image_number:
        return item["imagenes"][label_image_number - 1]
    return item["off_imagen_tabla"].replace(OFF_THUMBNAIL_SIZE, OFF_FULL_SIZE)


def scaled(value, factor):
    return "" if value is None else round(value * factor, 2)


if __name__ == "__main__":
    main()
