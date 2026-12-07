import { describe, expect, test } from 'vitest'
import { calculateBasal } from './calculateBasal'

// Valores esperados: ejemplo de CA1 y CA6 de la story 3, calculados con Ten Haaf (ADR 0001, 3.1).
describe('calculateBasal', () => {
  test('un hombre de 80 kg, 178 cm y 26 años gasta 2009,98784 kcal, sin redondear', () => {
    const result = calculateBasal({
      sex: 'male',
      age: 26,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.basalKcal).toBeCloseTo(2009.98784, 5)
  })

  test('una mujer con los mismos datos gasta 1818,96084 kcal: sin el término de hombre', () => {
    const result = calculateBasal({
      sex: 'female',
      age: 26,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.basalKcal).toBeCloseTo(1818.96084, 5)
  })

  test('con 35 años devuelve el resultado completo, sin aviso', () => {
    const result = calculateBasal({
      sex: 'male',
      age: 35,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.basalKcal).toBeCloseTo(1936.82684, 5)
    expect(result).not.toHaveProperty('warning')
  })

  test.each([
    { age: 18, hasWarning: false },
    { age: 100, hasWarning: true },
  ])(
    'con $age años, en el borde del rango válido, ¿avisa? $hasWarning',
    ({ age, hasWarning }) => {
      const result = calculateBasal({
        sex: 'male',
        age,
        weightKg: 80,
        heightCm: 178,
      })

      expect(Object.hasOwn(result, 'warning')).toBe(hasWarning)
    },
  )

  test('con 36 años calcula con la misma ecuación y avisa que puede desviarse', () => {
    const result = calculateBasal({
      sex: 'male',
      age: 36,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.basalKcal).toBeCloseTo(1928.69784, 5)
    expect(result.warning).toBe(
      'Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real.',
    )
  })
})
