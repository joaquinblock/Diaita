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
})
