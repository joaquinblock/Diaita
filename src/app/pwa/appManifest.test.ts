import { describe, expect, it } from 'vitest'
import { APP_MANIFEST } from './appManifest'

describe('APP_MANIFEST', () => {
  it('se llama Diaita, con nombre largo y corto', () => {
    expect(APP_MANIFEST.name).toBe('Diaita')
    expect(APP_MANIFEST.short_name).toBe('Diaita')
  })

  it('tiene íconos PNG de 192 y de 512 px, que Chrome pide para instalar', () => {
    const pngSizes = APP_MANIFEST.icons
      .filter((icon) => icon.type === 'image/png')
      .map((icon) => icon.sizes)

    expect(pngSizes).toEqual(expect.arrayContaining(['192x192', '512x512']))
  })

  it('abre en su propia ventana con los colores de la app', () => {
    expect(APP_MANIFEST.display).toBe('standalone')
    expect(APP_MANIFEST.start_url).toBe('/')
    expect(APP_MANIFEST.theme_color).toBe('#9C5418')
    expect(APP_MANIFEST.background_color).toBe('#F8F5F0')
  })
})
