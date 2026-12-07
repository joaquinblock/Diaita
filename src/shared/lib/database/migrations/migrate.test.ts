import { describe, expect } from 'vitest'
import {
  databaseTest,
  listSchemaObjects,
} from '../../../../testing/databaseTest'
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

const FAILS_HALFWAY: Migration = {
  version: 2,
  name: 'falla-a-mitad',
  sql: `CREATE TABLE etiqueta (id INTEGER PRIMARY KEY) STRICT;
        INSERT INTO tabla_inexistente VALUES (1)`,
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

  databaseTest(
    'si la migración 2 falla a mitad, la revierte entera y el error la nombra',
    async ({ database }) => {
      await migrate(database, [CREATE_NOTE])

      await expect(
        migrate(database, [CREATE_NOTE, FAILS_HALFWAY]),
      ).rejects.toThrow(
        /^Falló la migración 2 \(falla-a-mitad\): .*no such table: tabla_inexistente$/,
      )

      expect(await readSchemaVersion(database)).toBe(1)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'nota',
        'schema_version',
      ])
    },
  )

  databaseTest(
    'si falla la migración 1 sobre una base vacía, no deja tablas y la versión queda en 0',
    async ({ database }) => {
      const failingFirst: Migration = { ...FAILS_HALFWAY, version: 1 }

      await expect(migrate(database, [failingFirst])).rejects.toThrow(
        /^Falló la migración 1 \(falla-a-mitad\): /,
      )

      expect(await readSchemaVersion(database)).toBe(0)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'schema_version',
      ])
    },
  )

  databaseTest(
    'con la base en la versión 3 y la app hasta la 2, rechaza sin aplicar nada',
    async ({ database }) => {
      const thirdMigration: Migration = {
        version: 3,
        name: 'agrega-otra-nota',
        sql: "INSERT INTO nota (id, texto) VALUES (2, 'futura')",
      }
      await migrate(database, [CREATE_NOTE, ADD_NOTE, thirdMigration])

      await expect(migrate(database, [CREATE_NOTE, ADD_NOTE])).rejects.toThrow(
        new Error('La base es de la versión 3 y la app conoce hasta la 2'),
      )

      expect(await readSchemaVersion(database)).toBe(3)
      expect(
        await database.select('SELECT id, texto FROM nota ORDER BY id'),
      ).toEqual([
        { id: 1, texto: 'hola' },
        { id: 2, texto: 'futura' },
      ])
    },
  )

  databaseTest.for([
    { order: '[1, 3]', migrations: [CREATE_NOTE, { ...ADD_NOTE, version: 3 }] },
    { order: '[2, 1]', migrations: [ADD_NOTE, CREATE_NOTE] },
  ])(
    'con las migraciones $order rechaza sin aplicar nada',
    async ({ migrations }, { database }) => {
      await expect(migrate(database, migrations)).rejects.toThrow(
        new Error('Las migraciones tienen que ser consecutivas desde 1'),
      )

      expect(await readSchemaVersion(database)).toBe(0)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'schema_version',
      ])
    },
  )

  databaseTest(
    'sobre una base vacía con [1, 2], si falla la 2 la 1 queda aplicada',
    async ({ database }) => {
      await expect(
        migrate(database, [CREATE_NOTE, FAILS_HALFWAY]),
      ).rejects.toThrow(/^Falló la migración 2 \(falla-a-mitad\): /)

      expect(await readSchemaVersion(database)).toBe(1)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'nota',
        'schema_version',
      ])
    },
  )
})
