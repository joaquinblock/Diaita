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
      workType: 'sitting',
    })

    expect(result.data).toEqual({
      sex: 'male',
      age: 26,
      weightKg: 80,
      heightCm: 178,
      workType: 'sitting',
    })
  })

  test.each([
    { age: 18 },
    { age: 100 },
    { weightKg: 30 },
    { weightKg: 300 },
    { heightCm: 100 },
    { heightCm: 250 },
  ])('el límite %o es válido', (limit) => {
    const profile = buildProfile(limit)

    expect(profileSchema.safeParse(profile).data).toEqual(profile)
  })

  test('un peso con decimales, 78,5 kg, es válido', () => {
    const profile = buildProfile({ weightKg: 78.5 })

    expect(profileSchema.safeParse(profile).data).toEqual(profile)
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

  test.each([
    { label: '29,99', weightKg: 29.99 },
    { label: '300,01', weightKg: 300.01 },
    { label: '0', weightKg: 0 },
    { label: '-1', weightKg: -1 },
    { label: 'NaN', weightKg: NaN },
    { label: 'Infinity', weightKg: Infinity },
    { label: 'ausente', weightKg: ABSENT },
    { label: 'el texto "80"', weightKg: '80' },
  ])('un peso $label falla en weightKg con su rango', ({ weightKg }) => {
    expect(issuesOf(profileWith('weightKg', weightKg))).toEqual([
      {
        path: ['weightKg'],
        message: 'El peso tiene que estar entre 30 y 300 kg',
      },
    ])
  })

  test.each([
    { label: '99', heightCm: 99 },
    { label: '251', heightCm: 251 },
    { label: '0', heightCm: 0 },
    { label: '-1', heightCm: -1 },
    { label: '178,5', heightCm: 178.5 },
    { label: '1,78 (en metros)', heightCm: 1.78 },
    { label: 'NaN', heightCm: NaN },
    { label: 'Infinity', heightCm: Infinity },
    { label: 'ausente', heightCm: ABSENT },
    { label: 'el texto "178"', heightCm: '178' },
  ])('una altura $label falla en heightCm con su rango', ({ heightCm }) => {
    expect(issuesOf(profileWith('heightCm', heightCm))).toEqual([
      {
        path: ['heightCm'],
        message: 'La altura tiene que ser un número entero entre 100 y 250 cm',
      },
    ])
  })

  test.each([
    { label: '"other"', sex: 'other' },
    { label: 'vacío', sex: '' },
    { label: '"MALE"', sex: 'MALE' },
    { label: 'ausente', sex: ABSENT },
  ])('un sexo $label falla en sex', ({ sex }) => {
    expect(issuesOf(profileWith('sex', sex))).toEqual([
      { path: ['sex'], message: 'Elegí hombre o mujer' },
    ])
  })

  test.each([
    { workType: 'sitting' },
    { workType: 'standing' },
    { workType: 'moving' },
    { workType: 'heavy' },
  ] as const)(
    'el trabajo $workType es válido y vuelve igual',
    ({ workType }) => {
      const profile = buildProfile({ workType })

      expect(profileSchema.safeParse(profile).data?.workType).toBe(workType)
    },
  )

  test.each([
    { label: '"office"', workType: 'office' },
    { label: 'vacío', workType: '' },
    { label: 'null', workType: null },
    { label: 'ausente', workType: ABSENT },
    { label: '"SITTING"', workType: 'SITTING' },
  ])('un trabajo $label falla en workType', ({ workType }) => {
    expect(issuesOf(profileWith('workType', workType))).toEqual([
      { path: ['workType'], message: 'Elegí qué tan exigente es tu trabajo' },
    ])
  })

  test('una edad de 17 y un peso de 301 a la vez dan un error en cada campo', () => {
    const profile = buildProfile({ age: 17, weightKg: 301 })

    expect(issuesOf(profile)).toEqual([
      {
        path: ['age'],
        message: 'La edad tiene que ser un número entero entre 18 y 100',
      },
      {
        path: ['weightKg'],
        message: 'El peso tiene que estar entre 30 y 300 kg',
      },
    ])
  })

  test.each([
    {
      field: 'sex',
      message: 'Elegí hombre o mujer',
    },
    {
      field: 'age',
      message: 'La edad tiene que ser un número entero entre 18 y 100',
    },
    {
      field: 'weightKg',
      message: 'El peso tiene que estar entre 30 y 300 kg',
    },
    {
      field: 'heightCm',
      message: 'La altura tiene que ser un número entero entre 100 y 250 cm',
    },
  ])('$field en null explícito falla con su mensaje', ({ field, message }) => {
    expect(issuesOf(profileWith(field, null))).toEqual([
      { path: [field], message },
    ])
  })
})
