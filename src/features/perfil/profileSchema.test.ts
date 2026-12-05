import { describe, expect, test } from 'vitest'
import { buildProfile } from '../../testing/profileBuilders'
import { profileSchema } from './profileSchema'

const ABSENT = Symbol('ausente')

/** El perfil válido con un campo cambiado por `value`, o sin ese campo si es `ABSENT`. */
function profileWith(field: string, value: unknown): Record<string, unknown> {
  const profile: Record<string, unknown> = { ...buildProfile(), [field]: value }
  if (value === ABSENT) delete profile[field]
  return profile
}

function issuesOf(input: unknown) {
  const result = profileSchema.safeParse(input)
  return result.error?.issues.map(({ path, message }) => ({ path, message }))
}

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

  test.each([
    { label: '17', age: 17 },
    { label: '101', age: 101 },
    { label: '0', age: 0 },
    { label: '-1', age: -1 },
    { label: '26,5', age: 26.5 },
    { label: 'NaN', age: NaN },
    { label: 'Infinity', age: Infinity },
    { label: 'ausente', age: ABSENT },
    { label: 'el texto "26"', age: '26' },
  ])('una edad $label falla en age con su rango', ({ age }) => {
    expect(issuesOf(profileWith('age', age))).toEqual([
      {
        path: ['age'],
        message: 'La edad tiene que ser un número entero entre 18 y 100',
      },
    ])
  })
})
