import { describe, expect } from 'vitest'
import {
  databaseTest,
  listSchemaObjects,
} from '../../../../testing/databaseTest'
import { migrate, readSchemaVersion } from './migrate'
import { MIGRATIONS } from './migrations'

describe('MIGRATIONS', () => {
  databaseTest(
    'sobre una base vacía aplica la 1 y la 2: las tablas y vistas de comida y la tabla perfil',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      expect(await readSchemaVersion(database)).toBe(2)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'alimento',
        'comida',
        'medida',
        'perfil',
        'plato',
        'plato_medida',
        'rango_tamano',
        'recipiente',
        'registro',
        'schema_version',
      ])
      expect(await listSchemaObjects(database, 'view')).toEqual([
        'v_comida_nutricion',
        'v_dia_nutricion',
        'v_plato_nutricion',
      ])
    },
  )

  databaseTest(
    'migrar otra vez no reaplica nada y conserva los datos',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      await database.exec(
        "INSERT INTO plato (id, slug, nombre) VALUES (1, 'panqueque', 'Panqueque')",
      )

      await migrate(database, MIGRATIONS)

      expect(await readSchemaVersion(database)).toBe(2)
      expect(await database.select('SELECT id, slug FROM plato')).toEqual([
        { id: 1, slug: 'panqueque' },
      ])
    },
  )
})
