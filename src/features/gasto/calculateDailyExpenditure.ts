import type { Profile } from '../perfil/profileSchema'
import { calculateBasal } from './calculateBasal'

export type DailyExpenditureResult = {
  dailyKcal: number
  warning?: string
}

const SITTING_PAL = 1.4

export function calculateDailyExpenditure(
  profile: Profile,
): DailyExpenditureResult {
  const { basalKcal } = calculateBasal(profile)
  return { dailyKcal: basalKcal * SITTING_PAL }
}
