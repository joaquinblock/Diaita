import { describe, expect, test } from 'vitest'
import { formatKcal } from '../../shared/utils/formatKcal'
import { buildProfile } from '../../testing/profileBuilders'
import {
  calculateDailyExpenditure,
  MissingWorkTypeError,
} from './calculateDailyExpenditure'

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

  test.each([
    { workType: 'sitting', dailyKcal: 2813.982976, shown: '2.814 kcal' },
    { workType: 'standing', dailyKcal: 3215.980544, shown: '3.216 kcal' },
    { workType: 'moving', dailyKcal: 3617.978112, shown: '3.618 kcal' },
    { workType: 'heavy', dailyKcal: 4019.97568, shown: '4.020 kcal' },
  ] as const)(
    'con trabajo $workType gasta $dailyKcal kcal y se muestra "$shown"',
    ({ workType, dailyKcal, shown }) => {
      const result = calculateDailyExpenditure(buildProfile({ workType }))

      expect(result.dailyKcal).toBeCloseTo(dailyKcal, 5)
      expect(formatKcal(result.dailyKcal)).toBe(shown)
    },
  )

  test('un perfil sin trabajo no calcula y avisa que falta elegirlo', () => {
    const calculating = () =>
      calculateDailyExpenditure(buildProfile({ workType: null }))

    expect(calculating).toThrow(MissingWorkTypeError)
    expect(calculating).toThrow(
      'Falta elegir el trabajo para calcular el gasto del día',
    )
  })

  test('con 36 años trae el mismo aviso que la basal', () => {
    const profile = buildProfile({ age: 36 })

    const result = calculateDailyExpenditure(profile)

    expect(result.warning).toBe(
      'Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real.',
    )
  })

  test('con 35 años no trae aviso', () => {
    const result = calculateDailyExpenditure(buildProfile({ age: 35 }))

    expect(result).not.toHaveProperty('warning')
  })
})
