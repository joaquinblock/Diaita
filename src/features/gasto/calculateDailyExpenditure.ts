import type { Profile, WorkType } from '../perfil/profileSchema'
import { calculateBasal } from './calculateBasal'

export type DailyExpenditureResult = {
  dailyKcal: number
  warning?: string
}

// PAL base de un día sin entrenar según el trabajo (ADR 0001, punto 3.2).
const PAL_BY_WORK_TYPE = {
  sitting: 1.4,
  standing: 1.6,
  moving: 1.8,
  heavy: 2.0,
} as const satisfies Record<WorkType, number>

const MISSING_WORK_TYPE_MESSAGE =
  'Falta elegir el trabajo para calcular el gasto del día'

/** Un perfil guardado antes de la story 4 no tiene trabajo: sin él no hay PAL base. */
export class MissingWorkTypeError extends Error {
  constructor() {
    super(MISSING_WORK_TYPE_MESSAGE)
    this.name = 'MissingWorkTypeError'
  }
}

export function calculateDailyExpenditure(
  profile: Profile,
): DailyExpenditureResult {
  if (profile.workType === null) throw new MissingWorkTypeError()
  const { basalKcal, ...warning } = calculateBasal(profile)
  return {
    dailyKcal: basalKcal * PAL_BY_WORK_TYPE[profile.workType],
    ...warning,
  }
}
