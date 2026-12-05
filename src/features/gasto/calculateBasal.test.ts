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

  test('con 36 años calcula con la misma ecuación y avisa que puede tener más desvío', () => {
    const result = calculateBasal({
      sex: 'male',
      age: 36,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.basalKcal).toBeCloseTo(1928.69784, 5)
    expect(result.warning).toBe(
      'A partir de los ~35–40 años empieza a cambiar ligeramente la proporción de masa magra respecto al peso total, por lo que la estimación teórica inicial puede tener un poco más de desvío respecto a una calorimetría real.',
    )
  })
})
