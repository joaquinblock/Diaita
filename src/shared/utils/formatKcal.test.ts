import { describe, expect, test } from 'vitest'
import { formatKcal } from './formatKcal'

describe('formatKcal', () => {
  // Las basales de CA1 de la story 3, con punto de miles como se escribe en Argentina.
  test.each([
    { kcal: 2009.98784, text: '2.010 kcal' },
    { kcal: 1818.96084, text: '1.819 kcal' },
  ])('muestra $kcal como "$text"', ({ kcal, text }) => {
    expect(formatKcal(kcal)).toBe(text)
  })

  test.each([
    { kcal: 2009.5, text: '2.010 kcal' },
    { kcal: 2009.49, text: '2.009 kcal' },
  ])('redondea $kcal a "$text" en vez de truncar', ({ kcal, text }) => {
    expect(formatKcal(kcal)).toBe(text)
  })

  // Basal más baja posible en los rangos válidos: mujer de 30 kg, 100 cm y 100 años.
  // 11,936 × 30 + 587,728 × 1 − 8,129 × 100 + 29,279 = 162,187.
  test('una basal de 3 cifras no lleva separador: 162,187 es "162 kcal"', () => {
    expect(formatKcal(162.187)).toBe('162 kcal')
  })
})
