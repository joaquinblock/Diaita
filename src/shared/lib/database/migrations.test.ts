import { describe, expect } from 'vitest'
import { databaseTest, listSchemaObjects } from '../../../testing/databaseTest'
import { migrate, readSchemaVersion } from './migrate'
import { MIGRATIONS } from './migrations'

describe('MIGRATIONS', () => {
  databaseTest(
    'sobre una base vacía aplica la 1 y crea las 8 tablas y las 3 vistas de comida',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      expect(await readSchemaVersion(database)).toBe(1)
      expect(await listSchemaObjects(database, 'table')).toEqual([
        'alimento',
        'comida',
        'medida',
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
})
