import { describe, expect, test } from 'vitest'
import { buildProfile } from '../../testing/profileBuilders'
import { calculateDailyExpenditure } from './calculateDailyExpenditure'

// Valores esperados: CA1 y CA2 de la story 4. Basal del perfil de ejemplo 2009,98784 (story 3) × PAL base.
describe('calculateDailyExpenditure', () => {
  test('un hombre de 80 kg, 178 cm y 26 años, sentado, gasta 2813,982976 kcal, sin redondear', () => {
    const result = calculateDailyExpenditure(
      buildProfile({
        sex: 'male',
        age: 26,
        weightKg: 80,
        heightCm: 178,
        workType: 'sitting',
      }),
    )

    expect(result.dailyKcal).toBeCloseTo(2813.982976, 5)
  })
})
