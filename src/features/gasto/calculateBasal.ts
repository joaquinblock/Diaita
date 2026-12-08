import type { Profile, Sex } from '../perfil/profileSchema'

export type BodyMetrics = Pick<Profile, 'sex' | 'age' | 'weightKg' | 'heightCm'>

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

// Ten Haaf se validó hasta los 35 años; después se calcula igual, con aviso.
const MAX_VALIDATED_AGE = 35

const AGE_DEVIATION_WARNING =
  'Esta ecuación se validó en deportistas recreativos de 18 a 35 años. A partir de los ~35–40 años suele bajar la proporción de masa magra respecto al peso total, así que la estimación puede desviarse respecto a una calorimetría real.'

export function calculateBasal(metrics: BodyMetrics): BasalResult {
  const basalKcal = applyTenHaaf(metrics)
  if (metrics.age > MAX_VALIDATED_AGE) {
    return { basalKcal, warning: AGE_DEVIATION_WARNING }
  }
  return { basalKcal }
}

function applyTenHaaf(metrics: BodyMetrics): number {
  const heightMeters = metrics.heightCm / CENTIMETERS_PER_METER
  return (
    TEN_HAAF.perKg * metrics.weightKg +
    TEN_HAAF.perMeter * heightMeters -
    TEN_HAAF.perYear * metrics.age +
    TEN_HAAF.male * SEX_FACTOR[metrics.sex] +
    TEN_HAAF.intercept
  )
}
