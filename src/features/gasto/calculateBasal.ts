import type { Profile } from '../perfil/profileSchema'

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

const CENTIMETERS_PER_METER = 100

export function calculateBasal(profile: Profile): BasalResult {
  const heightMeters = profile.heightCm / CENTIMETERS_PER_METER
  const basalKcal =
    TEN_HAAF.perKg * profile.weightKg +
    TEN_HAAF.perMeter * heightMeters -
    TEN_HAAF.perYear * profile.age +
    TEN_HAAF.male +
    TEN_HAAF.intercept
  return { basalKcal }
}
