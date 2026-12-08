import { describe, expect } from 'vitest'
import { ZodError } from 'zod'
import type { Database } from '../../shared/lib/database/database'
import { databaseTest } from '../../testing/databaseTest'
import { buildPerfilRow, buildProfile } from '../../testing/profileBuilders'
import { insertRow } from '../../testing/sampleData'
import { migrate } from '../../shared/lib/database/migrations/migrate'
import { MIGRATIONS } from '../../shared/lib/database/migrations/migrations'
import { createProfileRepository } from './profileRepository'
import type { WorkType } from './profileSchema'

describe('createProfileRepository', () => {
  databaseTest(
    'sobre una base migrada y vacía, getProfile devuelve null',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)

      expect(await repository.getProfile()).toBeNull()
    },
  )

  databaseTest(
    'guardar un perfil y leerlo devuelve el mismo, campo por campo, trabajo incluido',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)

      await repository.saveProfile({
        sex: 'male',
        age: 26,
        weightKg: 80,
        heightCm: 178,
        workType: 'moving',
      })

      expect(await repository.getProfile()).toEqual({
        sex: 'male',
        age: 26,
        weightKg: 80,
        heightCm: 178,
        workType: 'moving',
      })
    },
  )

  databaseTest(
    'editar el peso de 80 a 78 kg y reabrir deja un único perfil, con 78 kg',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)
      await repository.saveProfile(buildProfile({ weightKg: 80 }))

      await repository.saveProfile(buildProfile({ weightKg: 78 }))

      const reopened = createProfileRepository(database)
      expect(await reopened.getProfile()).toEqual(
        buildProfile({ weightKg: 78 }),
      )
      expect(await countProfileRows(database)).toBe(1)
    },
  )

  databaseTest(
    'guardar dos veces el mismo perfil deja una sola fila',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)
      const profile = buildProfile()

      await repository.saveProfile(profile)
      await repository.saveProfile(profile)

      expect(await countProfileRows(database)).toBe(1)
      expect(await repository.getProfile()).toEqual(profile)
    },
  )

  databaseTest(
    'guardar un peso de 301 kg lo rechaza el esquema, antes de la base',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)

      const saving = repository.saveProfile(buildProfile({ weightKg: 301 }))

      await expect(saving).rejects.toBeInstanceOf(ZodError)
      await expect(saving).rejects.toThrow(
        'El peso tiene que estar entre 30 y 300 kg',
      )
      expect(await repository.getProfile()).toBeNull()
    },
  )

  databaseTest(
    'guardar una edad de 17 rechaza y conserva el perfil de 80 kg ya guardado',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)
      const saved = buildProfile({ age: 26, weightKg: 80 })
      await repository.saveProfile(saved)

      const saving = repository.saveProfile(buildProfile({ age: 17 }))

      await expect(saving).rejects.toThrow(
        'La edad tiene que ser un número entero entre 18 y 100',
      )
      expect(await repository.getProfile()).toEqual(saved)
    },
  )

  databaseTest(
    'guardar con trabajo sentado, cambiarlo a de pie y reabrir deja un único perfil, de pie',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)
      await repository.saveProfile(buildProfile({ workType: 'sitting' }))

      await repository.saveProfile(buildProfile({ workType: 'standing' }))

      const reopened = createProfileRepository(database)
      expect(await reopened.getProfile()).toEqual(
        buildProfile({ workType: 'standing' }),
      )
      expect(await countProfileRows(database)).toBe(1)
    },
  )

  databaseTest(
    'guardar sin trabajo lo rechaza el esquema y la base sigue sin perfil',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)

      const saving = repository.saveProfile(buildProfile({ workType: null }))

      await expect(saving).rejects.toBeInstanceOf(ZodError)
      await expect(saving).rejects.toThrow(
        'Elegí qué tan exigente es tu trabajo',
      )
      expect(await repository.getProfile()).toBeNull()
    },
  )

  databaseTest(
    'guardar un trabajo inválido rechaza y conserva el perfil sentado ya guardado',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)
      const saved = buildProfile({ workType: 'sitting' })
      await repository.saveProfile(saved)

      const saving = repository.saveProfile({
        ...saved,
        workType: 'office' as WorkType,
      })

      await expect(saving).rejects.toThrow(
        'Elegí qué tan exigente es tu trabajo',
      )
      expect(await repository.getProfile()).toEqual(saved)
    },
  )

  databaseTest(
    'un perfil guardado antes del trabajo se lee con workType null y el resto intacto',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      await insertRow(
        database,
        'perfil',
        buildPerfilRow({
          sexo: 'female',
          edad: 40,
          peso_kg: 62.5,
          altura_cm: 165,
          trabajo: null,
        }),
      )
      const repository = createProfileRepository(database)

      expect(await repository.getProfile()).toEqual({
        sex: 'female',
        age: 40,
        weightKg: 62.5,
        heightCm: 165,
        workType: null,
      })
    },
  )
})

async function countProfileRows(database: Database): Promise<number> {
  const [{ total }] = await database.select<{ total: number }>(
    'SELECT COUNT(*) AS total FROM perfil',
  )
  return total
}
