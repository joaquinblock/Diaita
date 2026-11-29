"""Builds salida/revision.html with the comparison data embedded, so it opens straight from disk.

Usage:  python armar_pagina.py   (after comparar.py)
"""
import json
from pathlib import Path

ROOT = Path(__file__).parent
TEMPLATE_FILE = ROOT / "plantilla_revision.html"
DATA_FILE = ROOT / "salida" / "revision.json"
DECISIONS_FILE = ROOT / "datos" / "decisiones.json"
PAGE_FILE = ROOT / "salida" / "revision.html"
DATA_PLACEHOLDER = "/*DATA*/[]"
# The rest was accepted without review and goes straight to exportar.py; decided products are not shown again.
STATUSES_TO_REVIEW = {"difiere", "dudoso"}


def main():
    decided = json.loads(DECISIONS_FILE.read_text(encoding="utf-8"))
    products = [item for item in json.loads(DATA_FILE.read_text(encoding="utf-8"))
                if item["estado"] in STATUSES_TO_REVIEW and item["ean"] not in decided]
    # "</" inside a string would close the <script> tag early.
    data = json.dumps(products, ensure_ascii=False).replace("</", "<\\/")
    page = TEMPLATE_FILE.read_text(encoding="utf-8").replace(DATA_PLACEHOLDER, data)
    PAGE_FILE.write_text(page, encoding="utf-8")
    print(f"Página: {PAGE_FILE} ({len(products)} productos)")


if __name__ == "__main__":
    main()
