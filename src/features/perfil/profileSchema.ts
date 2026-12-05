import { z } from 'zod'

export const SEXES = ['male', 'female'] as const

export type Sex = (typeof SEXES)[number]

export const profileSchema = z.object({
  sex: z.enum(SEXES),
  age: z.number(),
  weightKg: z.number(),
  heightCm: z.number(),
})

export type Profile = z.infer<typeof profileSchema>
