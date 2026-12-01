import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import {
  buildAlimento,
  buildComida,
  buildMedida,
  buildPlato,
  buildPlatoMedida,
  buildRangoTamano,
  buildRecipiente,
  buildRegistro,
  insertComidaChain,
} from '../../../../testing/foodBuilders'
import { insertRow, loadSampleData } from '../../../../testing/sampleData'
import type { SqlValue } from '../database'
import { migrate } from '../migrate'
import { MIGRATIONS } from '../migrations'

const REQUIRED_COLUMNS = [
  {
    table: 'alimento',
    validRow: buildAlimento({ id: 2, slug: 'otro' }),
    columns: [
      'slug',
      'nombre',
      'categoria',
      'cantidad_referencia',
      'unidad_base',
    ],
  },
  {
    table: 'recipiente',
    validRow: buildRecipiente(),
    columns: ['slug', 'nombre', 'capacidad_ml'],
  },
  {
    table: 'medida',
    validRow: buildMedida({ id: 3, slug: 'tercera' }),
    columns: [
      'slug',
      'alimento_id',
      'nombre',
      'cantidad',
      'factor_comestible',
      'verificada',
    ],
  },
  {
    table: 'rango_tamano',
    validRow: buildRangoTamano(),
    columns: ['alimento_id', 'nombre'],
  },
  {
    table: 'plato',
    validRow: buildPlato({ id: 2, slug: 'otro' }),
    columns: ['slug', 'nombre'],
  },
  {
    table: 'plato_medida',
    validRow: buildPlatoMedida({ plato_id: 1, medida_id: 2 }),
    columns: ['plato_id', 'medida_id', 'cantidad'],
  },
  {
    table: 'comida',
    validRow: buildComida({ id: 2, slug: 'otra' }),
    columns: ['slug', 'nombre', 'tipo', 'plato_id'],
  },
  {
    table: 'registro',
    validRow: buildRegistro(),
    columns: ['fecha', 'comida_id'],
  },
].flatMap(({ table, validRow, columns }) =>
  columns.map((column) => ({
    column: `${table}.${column}`,
    table,
    row: { ...validRow, [column]: null },
  })),
)

const NUTRIENTS = [
  'calorias_kcal',
  'proteinas_g',
  'grasas_g',
  'carbohidratos_disponibles_g',
  'azucares_g',
  'fibra_g',
]

const newAlimento = (overrides: Record<string, SqlValue>) =>
  buildAlimento({ id: 2, slug: 'otro', ...overrides })
const newMedida = (overrides: Record<string, SqlValue>) =>
  buildMedida({ id: 3, slug: 'tercera', ...overrides })

const INVALID_VALUES = [
  {
    value: "unidad_base = 'kg'",
    table: 'alimento',
    row: newAlimento({ unidad_base: 'kg' }),
  },
  {
    value: "categoria = 'postre'",
    table: 'alimento',
    row: newAlimento({ categoria: 'postre' }),
  },
  {
    value: 'cantidad_referencia = 0',
    table: 'alimento',
    row: newAlimento({ cantidad_referencia: 0 }),
  },
  ...NUTRIENTS.map((nutrient) => ({
    value: `${nutrient} = -1`,
    table: 'alimento',
    row: newAlimento({ [nutrient]: -1 }),
  })),
  {
    value: 'capacidad_ml = 0',
    table: 'recipiente',
    row: buildRecipiente({ capacidad_ml: 0 }),
  },
  {
    value: 'medida.cantidad = 0',
    table: 'medida',
    row: newMedida({ cantidad: 0 }),
  },
  {
    value: 'factor_comestible = 0',
    table: 'medida',
    row: newMedida({ factor_comestible: 0 }),
  },
  {
    value: 'factor_comestible = 1.01',
    table: 'medida',
    row: newMedida({ factor_comestible: 1.01 }),
  },
  {
    value: 'verificada = 2',
    table: 'medida',
    row: newMedida({ verificada: 2 }),
  },
  {
    value: 'peso_min_g = 0',
    table: 'rango_tamano',
    row: buildRangoTamano({ peso_min_g: 0 }),
  },
  {
    value: 'peso_max_g = 0',
    table: 'rango_tamano',
    row: buildRangoTamano({ peso_max_g: 0 }),
  },
  {
    value: 'peso_min_g mayor que peso_max_g',
    table: 'rango_tamano',
    row: buildRangoTamano({ peso_min_g: 60, peso_max_g: 50 }),
  },
  {
    value: 'plato_medida.cantidad = 0',
    table: 'plato_medida',
    row: buildPlatoMedida({ plato_id: 1, medida_id: 2, cantidad: 0 }),
  },
  {
    value: "tipo = 'brunch'",
    table: 'comida',
    row: buildComida({ id: 2, slug: 'otra', tipo: 'brunch' }),
  },
  {
    value: "fecha = '2026-02-30'",
    table: 'registro',
    row: buildRegistro({ fecha: '2026-02-30' }),
  },
  {
    value: "fecha = '25/11/2026'",
    table: 'registro',
    row: buildRegistro({ fecha: '25/11/2026' }),
  },
]

describe('0001-esquema-comida', () => {
  databaseTest(
    'acepta los 8 CSV completos, con todas sus filas',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      await loadSampleData(database)

      const counts = await database.select(
        `SELECT
          (SELECT COUNT(*) FROM alimento) AS alimento,
          (SELECT COUNT(*) FROM recipiente) AS recipiente,
          (SELECT COUNT(*) FROM medida) AS medida,
          (SELECT COUNT(*) FROM rango_tamano) AS rango_tamano,
          (SELECT COUNT(*) FROM plato) AS plato,
          (SELECT COUNT(*) FROM plato_medida) AS plato_medida,
          (SELECT COUNT(*) FROM comida) AS comida,
          (SELECT COUNT(*) FROM registro) AS registro`,
      )
      expect(counts).toEqual([
        {
          alimento: 59,
          recipiente: 11,
          medida: 46,
          rango_tamano: 21,
          plato: 3,
          plato_medida: 7,
          comida: 1,
          registro: 1,
        },
      ])
    },
  )

  databaseTest(
    'un vacío del CSV queda como NULL, no como 0',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      await loadSampleData(database)

      expect(
        await database.select(
          "SELECT slug, azucares_g FROM alimento WHERE slug IN ('clara-huevo', 'banana-muy-madura') ORDER BY slug",
        ),
      ).toEqual([
        { slug: 'banana-muy-madura', azucares_g: null },
        { slug: 'clara-huevo', azucares_g: null },
      ])
      expect(
        await database.select(
          "SELECT recipiente_id FROM medida WHERE slug = 'huevo-grande-entero'",
        ),
      ).toEqual([{ recipiente_id: null }])
    },
  )

  databaseTest.for([
    {
      column: 'medida.alimento_id',
      table: 'medida',
      row: buildMedida({ id: 2, slug: 'otra', alimento_id: 99 }),
    },
    {
      column: 'medida.recipiente_id',
      table: 'medida',
      row: buildMedida({ id: 2, slug: 'otra', recipiente_id: 99 }),
    },
    {
      column: 'rango_tamano.alimento_id',
      table: 'rango_tamano',
      row: buildRangoTamano({ alimento_id: 99 }),
    },
    {
      column: 'plato_medida.plato_id',
      table: 'plato_medida',
      row: buildPlatoMedida({ plato_id: 99 }),
    },
    {
      column: 'plato_medida.medida_id',
      table: 'plato_medida',
      row: buildPlatoMedida({ medida_id: 99 }),
    },
    {
      column: 'comida.plato_id',
      table: 'comida',
      row: buildComida({ id: 2, slug: 'otra', plato_id: 99 }),
    },
    {
      column: 'comida.bebida_id',
      table: 'comida',
      row: buildComida({ id: 2, slug: 'otra', bebida_id: 99 }),
    },
    {
      column: 'registro.comida_id',
      table: 'registro',
      row: buildRegistro({ comida_id: 99 }),
    },
  ])(
    'rechaza $column apuntando a una fila que no existe',
    async ({ table, row }, { database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)

      await expect(insertRow(database, table, row)).rejects.toThrow(
        'FOREIGN KEY constraint failed',
      )
    },
  )

  databaseTest.for([
    { table: 'alimento', row: buildAlimento({ id: 2 }) },
    { table: 'recipiente', row: buildRecipiente({ id: 2 }) },
    { table: 'medida', row: buildMedida({ id: 2 }) },
    { table: 'plato', row: buildPlato({ id: 2 }) },
    { table: 'comida', row: buildComida({ id: 2 }) },
  ])(
    'rechaza un slug repetido en $table',
    async ({ table, row }, { database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)
      await insertRow(database, 'recipiente', buildRecipiente())

      await expect(insertRow(database, table, row)).rejects.toThrow(
        `UNIQUE constraint failed: ${table}.slug`,
      )
    },
  )

  databaseTest(
    'rechaza la misma medida dos veces en el mismo plato',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)

      await expect(
        insertRow(
          database,
          'plato_medida',
          buildPlatoMedida({ plato_id: 1, medida_id: 1, cantidad: 2 }),
        ),
      ).rejects.toThrow(
        'UNIQUE constraint failed: plato_medida.plato_id, plato_medida.medida_id',
      )
    },
  )

  databaseTest.for(REQUIRED_COLUMNS)(
    'rechaza $column vacío',
    async ({ column, table, row }, { database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)
      await insertRow(database, 'medida', buildMedida({ id: 2, slug: 'otra' }))

      await expect(insertRow(database, table, row)).rejects.toThrow(
        `NOT NULL constraint failed: ${column}`,
      )
    },
  )

  databaseTest.for(INVALID_VALUES)(
    'rechaza $value',
    async ({ table, row }, { database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)
      await insertRow(database, 'medida', buildMedida({ id: 2, slug: 'otra' }))

      await expect(insertRow(database, table, row)).rejects.toThrow(
        'CHECK constraint failed',
      )
    },
  )

  databaseTest.for([
    {
      value: 'todos los nutrientes pendientes (NULL)',
      table: 'alimento',
      row: newAlimento(
        Object.fromEntries(NUTRIENTS.map((nutrient) => [nutrient, null])),
      ),
      expectedCount: 2,
    },
    {
      value: 'factor_comestible = 1',
      table: 'medida',
      row: newMedida({ factor_comestible: 1 }),
      expectedCount: 3,
    },
    {
      value: "fecha = '2028-02-29'",
      table: 'registro',
      row: buildRegistro({ fecha: '2028-02-29' }),
      expectedCount: 1,
    },
    {
      value: 'un rango con solo peso_min_g',
      table: 'rango_tamano',
      row: buildRangoTamano({ peso_min_g: 62, peso_max_g: null }),
      expectedCount: 1,
    },
    {
      value: 'un rango con solo peso_max_g',
      table: 'rango_tamano',
      row: buildRangoTamano({ peso_min_g: null, peso_max_g: 142 }),
      expectedCount: 1,
    },
  ])('acepta $value', async ({ table, row, expectedCount }, { database }) => {
    await migrate(database, MIGRATIONS)
    await insertComidaChain(database)
    await insertRow(database, 'medida', buildMedida({ id: 2, slug: 'otra' }))

    await insertRow(database, table, row)

    expect(
      await database.select(`SELECT COUNT(*) AS total FROM ${table}`),
    ).toEqual([{ total: expectedCount }])
  })

  databaseTest(
    'no deja borrar un alimento que tiene medidas',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)
      await insertComidaChain(database)

      await expect(
        database.exec('DELETE FROM alimento WHERE id = 1'),
      ).rejects.toThrow('FOREIGN KEY constraint failed')
    },
  )

  databaseTest(
    'rechaza un texto en una columna numérica',
    async ({ database }) => {
      await migrate(database, MIGRATIONS)

      await expect(
        insertRow(
          database,
          'alimento',
          buildAlimento({ calorias_kcal: 'abc' }),
        ),
      ).rejects.toThrow(
        'cannot store TEXT value in REAL column alimento.calorias_kcal',
      )
    },
  )
})
