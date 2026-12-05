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
})
