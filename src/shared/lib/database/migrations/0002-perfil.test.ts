import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import { buildPerfilRow } from '../../../../testing/profileBuilders'
import { insertRow } from '../../../../testing/sampleData'
import { migrate } from './migrate'
import { MIGRATIONS } from './migrations'

describe('0002-perfil', () => {
  databaseTest.for([
    { edad: 18 },
    { edad: 100 },
    { peso_kg: 30 },
    { peso_kg: 300 },
    { altura_cm: 100 },
    { altura_cm: 250 },
  ])('guarda el límite %o', async (limit, { database }) => {
    await migrate(database, MIGRATIONS)
    const row = buildPerfilRow(limit)

    await insertRow(database, 'perfil', row)

    expect(await database.select('SELECT * FROM perfil')).toEqual([row])
  })

  databaseTest.for([
    { column: 'edad', value: 17 },
    { column: 'edad', value: 101 },
    { column: 'peso_kg', value: 29.99 },
    { column: 'peso_kg', value: 300.01 },
    { column: 'altura_cm', value: 99 },
    { column: 'altura_cm', value: 251 },
    { column: 'sexo', value: 'other' },
  ])(
    'rechaza $column = $value fuera de su rango',
    async ({ column, value }, { database }) => {
      await migrate(database, MIGRATIONS)

      await expect(
        insertRow(database, 'perfil', buildPerfilRow({ [column]: value })),
      ).rejects.toThrow('CHECK constraint failed')
    },
  )

  databaseTest(
    'rechaza una segunda fila: el perfil es uno solo',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      await expect(
        insertRow(database, 'perfil', buildPerfilRow({ id: 2 })),
      ).rejects.toThrow('CHECK constraint failed')
    },
  )

  databaseTest.for([
    { column: 'sexo' },
    { column: 'edad' },
    { column: 'peso_kg' },
    { column: 'altura_cm' },
  ])('rechaza $column en NULL', async ({ column }, { database }) => {
    await migrate(database, MIGRATIONS)

    await expect(
      insertRow(database, 'perfil', buildPerfilRow({ [column]: null })),
    ).rejects.toThrow(`NOT NULL constraint failed: perfil.${column}`)
  })

  databaseTest.for([
    { trabajo: 'sitting' },
    { trabajo: 'standing' },
    { trabajo: 'moving' },
    { trabajo: 'heavy' },
    { trabajo: null },
  ])('guarda trabajo = $trabajo', async ({ trabajo }, { database }) => {
    await migrate(database, MIGRATIONS)
    const row = buildPerfilRow({ trabajo })

    await insertRow(database, 'perfil', row)

    expect(await database.select('SELECT * FROM perfil')).toEqual([row])
  })

  databaseTest(
    'rechaza un trabajo fuera de los cuatro niveles',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      await expect(
        insertRow(database, 'perfil', buildPerfilRow({ trabajo: 'office' })),
      ).rejects.toThrow('CHECK constraint failed')
    },
  )

  // STRICT rechaza un decimal en una columna INTEGER antes de mirar el CHECK.
  databaseTest.for([
    { column: 'edad', value: 26.5 },
    { column: 'altura_cm', value: 178.5 },
  ])(
    'rechaza $column = $value porque es entero',
    async ({ column, value }, { database }) => {
      await migrate(database, MIGRATIONS)

      await expect(
        insertRow(database, 'perfil', buildPerfilRow({ [column]: value })),
      ).rejects.toThrow(
        `cannot store REAL value in INTEGER column perfil.${column}`,
      )
    },
  )
})
