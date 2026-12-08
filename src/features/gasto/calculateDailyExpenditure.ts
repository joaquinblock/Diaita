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

export function calculateDailyExpenditure(
  profile: Profile,
): DailyExpenditureResult {
  const { basalKcal } = calculateBasal(profile)
  return {
    dailyKcal: basalKcal * PAL_BY_WORK_TYPE[profile.workType ?? 'sitting'],
  }
}
