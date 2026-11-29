"""Saca la comida de una foto de plato y la deja sobre fondo transparente.

Port de capas.ps1 (modo comida). Todas las capas comparten el lienzo: plato
centrado y con radio = 40 % del lado, para apilarlas sobre plato/plato.png.

Uso: python capas.py ENTRADA SALIDA [--rim 0.92] [--cierre 7] [--croma 16] [--textura 14]
"""
import argparse

import numpy as np
from PIL import Image
from scipy import ndimage

RAYOS = 1440
PASO = 0.5
NEUTROS_SEGUIDOS = 12
LADO = 1000
RADIO_EN_LIENZO = 0.4
RADIO_MEDIO_MAXIMO = 0.8
# Sombra: marrón oscuro semitransparente, igual que en las fotos del desayuno
SOMBRA_RGB = np.array([60, 40, 25], dtype=float)
SOMBRA_L = SOMBRA_RGB.mean()


def luminancia(rgb):
    return rgb.mean(axis=-1)


def calidez(rgb):
    return rgb[..., 0] - rgb[..., 2]


class Plato:
    """Detecta el borde del plato con rayos que van desde afuera hacia el centro."""

    def __init__(self, rgb):
        self.rgb = rgb
        self.h, self.w = rgb.shape[:2]
        self.detectar()

    def medida(self, rgb):
        # El fondo es más cálido y más claro que la loza: la medida suma las dos cosas
        return calidez(rgb) + np.maximum(0, luminancia(rgb) - self.loza_l)

    def calibrar_loza(self, cx, cy, r_max):
        # Loza: el cuarto menos cálido de los píxeles del centro (la comida es más cálida o más saturada)
        dentro = 0.3 * min(self.w, self.h)
        ys = np.arange(int(cy - dentro), int(cy + dentro), 4)
        xs = np.arange(int(cx - dentro), int(cx + dentro), 4)
        muestra = self.rgb[np.ix_(ys, xs)].reshape(-1, 3)
        clave = calidez(muestra).astype(int) * 256 + luminancia(muestra).astype(int)
        cuarto = muestra[np.argsort(clave, kind="stable")][: len(muestra) // 4]
        self.loza_l = np.sort(luminancia(cuarto).astype(int))[len(cuarto) // 2]
        calidez_loza = calidez(cuarto)[len(cuarto) // 2]
        angulos = 2 * np.pi * np.arange(720) / 720
        x = (cx + r_max * np.cos(angulos)).astype(int)
        y = (cy + r_max * np.sin(angulos)).astype(int)
        validos = (x >= 0) & (y >= 0) & (x < self.w) & (y < self.h)
        fondo = np.median(self.medida(self.rgb[y[validos], x[validos]]))
        self.umbral = int((calidez_loza + fondo) / 2)

    def radios(self, cx, cy, r_max):
        angulos = 2 * np.pi * np.arange(RAYOS) / RAYOS
        r = np.arange(r_max, 10, -PASO)
        x = (cx + np.outer(np.cos(angulos), r)).astype(int)
        y = (cy + np.outer(np.sin(angulos), r)).astype(int)
        validos = (x >= 0) & (y >= 0) & (x < self.w) & (y < self.h)
        neutro = np.zeros(x.shape, dtype=bool)
        neutro[validos] = self.medida(self.rgb[y[validos], x[validos]]) < self.umbral
        # Primer tramo de NEUTROS_SEGUIDOS muestras neutras, recorriendo desde afuera
        acumulado = np.pad(np.cumsum(neutro, axis=1), ((0, 0), (NEUTROS_SEGUIDOS, 0)))
        tramo = acumulado[:, NEUTROS_SEGUIDOS:] - acumulado[:, :-NEUTROS_SEGUIDOS] == NEUTROS_SEGUIDOS
        hay = tramo.any(axis=1)
        primero = tramo.argmax(axis=1)
        return np.where(hay, r[primero] + NEUTROS_SEGUIDOS / 2 * PASO, 0.0)

    def detectar(self):
        # Las esquinas tienen viñeta casi blanca: los rayos arrancan cerca del plato, no en las esquinas
        cx, cy, r_max = self.w / 2, self.h / 2, 0.43 * min(self.w, self.h)
        self.calibrar_loza(cx, cy, r_max)
        angulos = 2 * np.pi * np.arange(RAYOS) / RAYOS
        for _ in range(4):
            radio = self.radios(cx, cy, r_max)
            cx = np.mean(cx + radio * np.cos(angulos))
            cy = np.mean(cy + radio * np.sin(angulos))
        # Mediana móvil para borrar picos de ruido
        self.borde = ndimage.median_filter(radio, size=15, mode="wrap") - 1.5
        self.cx, self.cy, self.radio = cx, cy, np.median(self.borde)

    def borde_en(self, dx, dy):
        f = (np.arctan2(dy, dx) % (2 * np.pi)) / (2 * np.pi) * RAYOS
        k0 = f.astype(int) % RAYOS
        t = f - np.floor(f)
        return self.borde[k0] * (1 - t) + self.borde[(k0 + 1) % RAYOS] * t


def textura(rgb):
    # Diferencia absoluta con los vecinos, promediada en una ventana
    lum = luminancia(rgb)
    tex = np.zeros_like(lum)
    centro = lum[1:-1, 1:-1]
    tex[1:-1, 1:-1] = (np.abs(centro - lum[1:-1, 2:]) + np.abs(centro - lum[1:-1, :-2])
                       + np.abs(centro - lum[2:, 1:-1]) + np.abs(centro - lum[:-2, 1:-1])) / 4
    return ndimage.uniform_filter(tex, size=9, mode="constant")


def cerrar(mascara, radio):
    dilatada = ndimage.distance_transform_edt(~mascara) <= radio
    return ndimage.distance_transform_edt(dilatada) > radio


def quitar_chicos(mascara, minimo):
    etiquetas, _ = ndimage.label(mascara)
    tamanos = np.bincount(etiquetas.ravel())
    grandes = tamanos >= minimo
    grandes[0] = False
    return grandes[etiquetas]


def quitar_canto(mascara, r, radio_plato):
    # La sombra del canto del plato es una media luna pegada al borde; la comida está más adentro
    etiquetas, cantidad = ndimage.label(mascara)
    if cantidad == 0:
        return mascara
    radio_medio = ndimage.mean(r, etiquetas, index=np.arange(1, cantidad + 1))
    adentro = np.concatenate([[False], radio_medio < RADIO_MEDIO_MAXIMO * radio_plato])
    return adentro[etiquetas]


def capa_de_comida(rgb, opciones):
    plato = Plato(rgb)
    h, w = rgb.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    dx, dy = xx - plato.cx, yy - plato.cy
    r = np.hypot(dx, dy)
    borde = plato.borde_en(dx, dy)
    # Color de referencia de la loza: mediana de cada canal dentro del plato
    adentro = r[::3, ::3] < 0.85 * plato.radio
    referencia = np.median(rgb[::3, ::3][adentro], axis=0)
    referencia_l = referencia.mean()
    diferencia = (rgb - referencia)
    d_rb = diferencia[..., 0] - diferencia[..., 2]
    d_gb = diferencia[..., 1] - diferencia[..., 2]
    d_rg = diferencia[..., 0] - diferencia[..., 1]
    croma = np.sqrt((d_rb ** 2 + d_gb ** 2 + d_rg ** 2) / 2)
    lum = luminancia(rgb)
    comida = ((croma > opciones.croma) | (referencia_l - lum > 90)
              | ((textura(rgb) > opciones.textura) & (r < 0.9 * plato.radio)))
    comida &= r <= opciones.rim * borde
    comida = cerrar(comida, opciones.cierre)
    comida = quitar_chicos(comida, int(0.002 * np.pi * plato.radio ** 2))
    comida = quitar_canto(comida, r, plato.radio)
    comida = ndimage.binary_fill_holes(comida)

    distancia = ndimage.distance_transform_edt(~comida)
    alcance = 0.07 * plato.radio
    oscuro = referencia_l - lum
    alfa_sombra = (np.minimum(0.55, (oscuro - 5) / (referencia_l - SOMBRA_L)) * (1 - distancia / alcance))
    hay_sombra = ~comida & (distancia <= alcance) & (r <= opciones.rim * borde) & (oscuro >= 5)
    alfa_sombra = np.where(hay_sombra, np.clip(alfa_sombra, 0, 1), 0)

    salida = np.zeros((h, w, 4))
    salida[..., :3] = SOMBRA_RGB
    salida[..., 3] = alfa_sombra
    # Borde suave de un píxel entre la comida y la sombra
    transicion = hay_sombra & (distancia <= 1.5)
    t = np.where(transicion, 1 - distancia / 1.5, 0)
    alfa = t + alfa_sombra * (1 - t)
    mezcla = (rgb * t[..., None] + SOMBRA_RGB * (alfa_sombra * (1 - t))[..., None]) / np.maximum(alfa, 1e-9)[..., None]
    salida[transicion, :3] = mezcla[transicion]
    salida[transicion, 3] = alfa[transicion]
    salida[comida, :3] = rgb[comida]
    salida[comida, 3] = 1
    salida[..., 3] *= 255
    return Image.fromarray(np.round(salida).astype(np.uint8), "RGBA"), plato


def encuadrar(capa, plato):
    lado_fuente = LADO * plato.radio / (RADIO_EN_LIENZO * LADO)
    caja = (plato.cx - lado_fuente / 2, plato.cy - lado_fuente / 2,
            plato.cx + lado_fuente / 2, plato.cy + lado_fuente / 2)
    return capa.resize((LADO, LADO), Image.Resampling.BICUBIC, box=caja)


def main():
    argumentos = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    argumentos.add_argument("entrada")
    argumentos.add_argument("salida")
    argumentos.add_argument("--rim", type=float, default=0.92)
    argumentos.add_argument("--cierre", type=int, default=7)
    argumentos.add_argument("--croma", type=float, default=16)
    argumentos.add_argument("--textura", type=float, default=14)
    opciones = argumentos.parse_args()
    rgb = np.asarray(Image.open(opciones.entrada).convert("RGB"), dtype=float)
    capa, plato = capa_de_comida(rgb, opciones)
    encuadrar(capa, plato).save(opciones.salida)
    print(f"{opciones.salida}  centro=({plato.cx:.0f},{plato.cy:.0f}) R={plato.radio:.0f} umbral={plato.umbral}")


if __name__ == "__main__":
    main()
