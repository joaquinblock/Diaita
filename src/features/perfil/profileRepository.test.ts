import { describe, expect } from 'vitest'
import { databaseTest } from '../../testing/databaseTest'
import { migrate } from '../../shared/lib/database/migrations/migrate'
import { MIGRATIONS } from '../../shared/lib/database/migrations/migrations'
import { createProfileRepository } from './profileRepository'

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
    'guardar un perfil y leerlo devuelve el mismo, campo por campo',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      const repository = createProfileRepository(database)

      await repository.saveProfile({
        sex: 'male',
        age: 26,
        weightKg: 80,
        heightCm: 178,
      })

      expect(await repository.getProfile()).toEqual({
        sex: 'male',
        age: 26,
        weightKg: 80,
        heightCm: 178,
      })
    },
  )
})
