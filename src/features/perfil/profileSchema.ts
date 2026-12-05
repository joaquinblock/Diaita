export const SEXES = ['male', 'female'] as const

export type Sex = (typeof SEXES)[number]

export type Profile = {
  sex: Sex
  age: number
  weightKg: number
  heightCm: number
}
