import { describe, expect } from 'vitest'
import { databaseTest } from '../../../testing/databaseTest'
import { migrate, readSchemaVersion, type Migration } from './migrate'

const CREATE_NOTE: Migration = {
  version: 1,
  name: 'crea-nota',
  sql: 'CREATE TABLE nota (id INTEGER PRIMARY KEY, texto TEXT NOT NULL) STRICT',
}

const ADD_NOTE: Migration = {
  version: 2,
  name: 'agrega-nota',
  sql: "INSERT INTO nota (id, texto) VALUES (1, 'hola')",
}

describe('migrate', () => {
  databaseTest(
    'sobre una base vacía aplica [1, 2] en orden y deja la versión en 2',
    async ({ database }) => {
      await migrate(database, [CREATE_NOTE, ADD_NOTE])

      expect(await readSchemaVersion(database)).toBe(2)
      expect(await database.select('SELECT id, texto FROM nota')).toEqual([
        { id: 1, texto: 'hola' },
      ])
    },
  )

  databaseTest(
    'con la base en la versión 1 y [1, 2] aplica solo la 2',
    async ({ database }) => {
      await migrate(database, [CREATE_NOTE])
      await database.exec("INSERT INTO nota (id, texto) VALUES (7, 'previa')")

      await migrate(database, [CREATE_NOTE, ADD_NOTE])

      expect(await readSchemaVersion(database)).toBe(2)
      expect(
        await database.select('SELECT id, texto FROM nota ORDER BY id'),
      ).toEqual([
        { id: 1, texto: 'hola' },
        { id: 7, texto: 'previa' },
      ])
    },
  )
})
