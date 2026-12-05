import { describe, expect, test } from 'vitest'
import { profileSchema } from './profileSchema'

describe('profileSchema', () => {
  test('un perfil válido típico pasa y devuelve los mismos valores', () => {
    const result = profileSchema.safeParse({
      sex: 'male',
      age: 26,
      weightKg: 80,
      heightCm: 178,
    })

    expect(result.data).toEqual({
      sex: 'male',
      age: 26,
      weightKg: 80,
      heightCm: 178,
    })
  })
})
