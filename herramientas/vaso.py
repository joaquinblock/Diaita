"""Saca el fondo de la foto de un vaso: blanco, o de un color liso con --color.

Inunda desde los bordes los píxeles de fondo; el contorno del vaso corta la
inundación. Recorta al vaso y lo deja en un lienzo de ALTO px de alto.

Uso: python vaso.py ENTRADA SALIDA [--claro 175] [--croma 14] [--color 18]
"""
import argparse

import numpy as np
from PIL import Image
from scipy import ndimage

ALTO = 600
MARGEN = 8


def mascara_de_fondo(rgb, claro, croma):
    luz = rgb.mean(axis=-1)
    sin_color = rgb.max(axis=-1) - rgb.min(axis=-1) < croma
    candidato = (luz > claro) & sin_color
    etiquetas, _ = ndimage.label(candidato)
    borde = np.unique(np.concatenate([etiquetas[0], etiquetas[-1], etiquetas[:, 0], etiquetas[:, -1]]))
    return np.isin(etiquetas, borde[borde > 0])


def alfa_sobre_fondo_claro(rgb, claro, croma):
    fondo = ndimage.binary_dilation(mascara_de_fondo(rgb, claro, croma), iterations=1)
    # Borde suave de un par de píxeles para que no quede serruchado
    alfa = 1 - ndimage.gaussian_filter(fondo.astype(float), 1.2)
    alfa[fondo] = 0
    return alfa


def alfa_sobre_fondo_de_color(rgb, tolerancia):
    """Para fondos de color liso (por ejemplo celeste).

    Se inunda desde los bordes lo que se parece al color de las esquinas. Lo que
    queda adentro del vaso y tiene ese color es el fondo visto a través del
    vidrio: pasa a blanco translúcido.
    """
    esquinas = np.array([rgb[2, 2], rgb[2, -3], rgb[-3, 2], rgb[-3, -3]])
    tinte = rgb - rgb.mean(axis=-1, keepdims=True)
    tinte_fondo = (esquinas - esquinas.mean(axis=-1, keepdims=True)).mean(axis=0)
    parecido = np.linalg.norm(tinte - tinte_fondo, axis=-1) < tolerancia
    etiquetas, _ = ndimage.label(parecido)
    borde = np.unique(np.concatenate([etiquetas[0], etiquetas[-1], etiquetas[:, 0], etiquetas[:, -1]]))
    fondo = ndimage.binary_dilation(np.isin(etiquetas, borde[borde > 0]), iterations=1)
    vaso = ndimage.binary_fill_holes(~fondo)
    alfa = ndimage.gaussian_filter(vaso.astype(float), 1.0)
    alfa[~vaso] = 0
    vidrio = vaso & parecido
    rgb = rgb.copy()
    # El reflejo del fondo en el vidrio trae su color: solo ese tinte se pasa a gris
    hacia_el_fondo = tinte @ (tinte_fondo / np.linalg.norm(tinte_fondo))
    reflejo = vaso & (hacia_el_fondo > 3)
    rgb[reflejo] = rgb[reflejo].mean(axis=-1, keepdims=True)
    rgb[vidrio] = 250
    alfa[vidrio] = np.minimum(alfa[vidrio], 0.35)
    return rgb, alfa


def recortar(rgba):
    filas = np.where(rgba[..., 3].max(axis=1) > 0)[0]
    columnas = np.where(rgba[..., 3].max(axis=0) > 0)[0]
    return rgba[filas[0]:filas[-1] + 1, columnas[0]:columnas[-1] + 1]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("entrada")
    parser.add_argument("salida")
    parser.add_argument("--claro", type=float, default=175)
    parser.add_argument("--croma", type=float, default=14)
    parser.add_argument("--color", type=float, help="el fondo es de un color liso: tolerancia del tinte (por ejemplo 18)")
    args = parser.parse_args()

    rgb = np.asarray(Image.open(args.entrada).convert("RGB")).astype(float)
    if args.color:
        rgb, alfa = alfa_sobre_fondo_de_color(rgb, args.color)
    else:
        alfa = alfa_sobre_fondo_claro(rgb, args.claro, args.croma)
    rgba = np.dstack([rgb, alfa * 255]).clip(0, 255).astype(np.uint8)
    vaso = Image.fromarray(recortar(rgba))
    ancho = round(vaso.width * (ALTO - 2 * MARGEN) / vaso.height)
    vaso = vaso.resize((ancho, ALTO - 2 * MARGEN), Image.LANCZOS)
    lienzo = Image.new("RGBA", (ancho + 2 * MARGEN, ALTO), (0, 0, 0, 0))
    lienzo.paste(vaso, (MARGEN, MARGEN))
    lienzo.save(args.salida)
    print(f"{args.salida}  {lienzo.width} x {lienzo.height}")


if __name__ == "__main__":
    main()
