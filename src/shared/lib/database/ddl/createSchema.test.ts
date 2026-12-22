import { describe, expect } from 'vitest'
import {
  databaseTest,
  listSchemaObjects,
} from '../../../../testing/databaseTest'
import { createSchema } from './createSchema'

describe('createSchema', () => {
  databaseTest(
    'sobre una base vacía crea las tablas de comida, la de perfil y las vistas de nutrición',
    async ({ database }) => {
      await createSchema(database)

      expect(await listSchemaObjects(database, 'table')).toEqual([
        'alimento',
        'bebida',
        'comida',
        'medida',
        'perfil',
        'plato',
        'plato_medida',
        'rango_tamano',
        'recipiente',
        'registro',
      ])
      expect(await listSchemaObjects(database, 'view')).toEqual([
        'v_comida_nutricion',
        'v_dia_nutricion',
        'v_plato_nutricion',
      ])
    },
  )

  databaseTest(
    'correrlo otra vez no falla y conserva los datos',
    async ({ database }) => {
      await createSchema(database)
      await database.exec(
        "INSERT INTO plato (id_plato, slug, nombre) VALUES (1, 'panqueque', 'Panqueque')",
      )

      await createSchema(database)

      expect(await database.select('SELECT id_plato, slug FROM plato')).toEqual(
        [{ id_plato: 1, slug: 'panqueque' }],
      )
    },
  )
})
