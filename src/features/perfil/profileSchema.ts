import { z } from 'zod'

export const SEXES = ['male', 'female'] as const

export type Sex = (typeof SEXES)[number]

/** Rangos válidos del perfil, límites incluidos. La tabla `perfil` los repite en sus CHECK. */
export const PROFILE_RANGES = {
  age: { min: 18, max: 100 },
  weightKg: { min: 30, max: 300 },
} as const

const { age, weightKg } = PROFILE_RANGES
const AGE_MESSAGE = `La edad tiene que ser un número entero entre ${age.min} y ${age.max}`
const WEIGHT_MESSAGE = `El peso tiene que estar entre ${weightKg.min} y ${weightKg.max} kg`

export const profileSchema = z.object({
  sex: z.enum(SEXES),
  age: z
    .number({ error: AGE_MESSAGE })
    .int({ error: AGE_MESSAGE })
    .min(age.min, { error: AGE_MESSAGE })
    .max(age.max, { error: AGE_MESSAGE }),
  weightKg: z
    .number({ error: WEIGHT_MESSAGE })
    .min(weightKg.min, { error: WEIGHT_MESSAGE })
    .max(weightKg.max, { error: WEIGHT_MESSAGE }),
  heightCm: z.number(),
})

export type Profile = z.infer<typeof profileSchema>
