import type { Profile, Sex } from '../perfil/profileSchema'

export type BasalResult = {
  basalKcal: number
  warning?: string
}

// Coeficientes de Ten Haaf, en kcal/día (ADR 0001, punto 3.1).
const TEN_HAAF = {
  perKg: 11.936,
  perMeter: 587.728,
  perYear: 8.129,
  male: 191.027,
  intercept: 29.279,
} as const

// Ten Haaf codifica el sexo como 1 (hombre) o 0 (mujer).
const SEX_FACTOR = { male: 1, female: 0 } as const satisfies Record<Sex, number>

const CENTIMETERS_PER_METER = 100

export function calculateBasal(profile: Profile): BasalResult {
  const heightMeters = profile.heightCm / CENTIMETERS_PER_METER
  const basalKcal =
    TEN_HAAF.perKg * profile.weightKg +
    TEN_HAAF.perMeter * heightMeters -
    TEN_HAAF.perYear * profile.age +
    TEN_HAAF.male * SEX_FACTOR[profile.sex] +
    TEN_HAAF.intercept
  return { basalKcal }
}
