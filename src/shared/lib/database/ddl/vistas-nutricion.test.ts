import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import {
  buildAlimento,
  buildBebida,
  buildComida,
  buildMedida,
  buildPlato,
  buildPlatoMedida,
  buildRegistro,
  insertComidaChain,
} from '../../../../testing/foodBuilders'
import {
  insertRow,
  loadSampleData,
  readExpectedPlatoNutricion,
} from '../../../../testing/sampleData'
import type { Database } from '../database'
import { createSchema } from './createSchema'

const ONE_DECIMAL = 1

const PLATO_COLUMNS = [
  'peso_neto',
  'calorias_kcal',
  'proteinas_g',
  'grasas_g',
  'carbohidratos_disponibles_g',
  'azucares_g',
  'fibra_g',
]

function roundToOneDecimal(value: number): number {
  return Math.round(value * 10) / 10
}

describe('v_plato_nutricion', () => {
  databaseTest(
    'el panqueque de 4 huevos da 281,6 g netos, 402,7 kcal y 35,4 g de proteína',
    async ({ database }) => {
      await createSchema(database)
      await loadSampleData(database)

      const [plato] = await database.select<{
        peso_neto: number
        calorias_kcal: number
        proteinas_g: number
      }>(
        'SELECT peso_neto, calorias_kcal, proteinas_g FROM v_plato_nutricion WHERE id_plato = 1',
      )

      // 4 huevos grandes × 80 g × 0,88 = 281,6 g; 143 kcal y 12,56 g c/100 g.
      expect(plato.peso_neto).toBeCloseTo(281.6, ONE_DECIMAL)
      expect(plato.calorias_kcal).toBeCloseTo(402.7, ONE_DECIMAL)
      expect(plato.proteinas_g).toBeCloseTo(35.4, ONE_DECIMAL)
    },
  )

  databaseTest.for(readExpectedPlatoNutricion())(
    'el plato $id_plato ($plato) coincide con vista_plato_calculado.csv',
    async (expected, { database }) => {
      await createSchema(database)
      await loadSampleData(database)

      const [plato] = await database.select<Record<string, number>>(
        `SELECT ${PLATO_COLUMNS.join(', ')} FROM v_plato_nutricion WHERE id_plato = ?`,
        [Number(expected.id_plato)],
      )

      const roundedPlato = Object.fromEntries(
        PLATO_COLUMNS.map((column) => [
          column,
          roundToOneDecimal(plato[column]),
        ]),
      )
      const expectedPlato = Object.fromEntries(
        PLATO_COLUMNS.map((column) => [column, Number(expected[column])]),
      )
      expect(roundedPlato).toEqual(expectedPlato)
    },
  )

  databaseTest(
    'si el único alimento del plato tiene la fibra pendiente, la fibra del plato es NULL',
    async ({ database }) => {
      await createSchema(database)
      await insertRow(database, 'alimento', buildAlimento({ fibra_g: null }))
      await insertRow(database, 'medida', buildMedida())
      await insertRow(database, 'plato', buildPlato({ id_plato: 1 }))
      await insertRow(database, 'plato_medida', buildPlatoMedida())

      expect(
        await database.select(
          'SELECT fibra_g FROM v_plato_nutricion WHERE id_plato = 1',
        ),
      ).toEqual([{ fibra_g: null }])
    },
  )

  databaseTest('un plato sin medidas no aparece', async ({ database }) => {
    await createSchema(database)
    await insertComidaChain(database)
    await insertRow(
      database,
      'plato',
      buildPlato({ id_plato: 2, slug: 'vacio' }),
    )

    expect(
      await database.select('SELECT id_plato FROM v_plato_nutricion'),
    ).toEqual([{ id_plato: 1 }])
  })
})

describe('v_comida_nutricion', () => {
  databaseTest(
    'la comida 1 (panqueque con banana + taza de leche) da 503,0 kcal',
    async ({ database }) => {
      await createSchema(database)
      await loadSampleData(database)

      const [comida] = await database.select<{ calorias_kcal: number }>(
        'SELECT calorias_kcal FROM v_comida_nutricion WHERE id_comida = 1',
      )

      // Plato 2: 347,6 kcal + 370 ml de leche a 42 kcal c/100 ml (155,4).
      expect(comida.calorias_kcal).toBeCloseTo(503.0, ONE_DECIMAL)
    },
  )

  databaseTest(
    'una comida sin vaso aparece con los valores de su plato',
    async ({ database }) => {
      await createSchema(database)
      await insertRow(
        database,
        'alimento',
        buildAlimento({
          cantidad_referencia: 100,
          calorias_kcal: 350,
          proteinas_g: 13,
          grasas_g: 8,
          carbohidratos_disponibles_g: 56,
          azucares_g: 1,
          fibra_g: 11,
        }),
      )
      await insertRow(
        database,
        'medida',
        buildMedida({ cantidad: 50, factor_comestible: 1 }),
      )
      await insertRow(database, 'plato', buildPlato())
      await insertRow(
        database,
        'plato_medida',
        buildPlatoMedida({ cantidad: 2 }),
      )
      await insertRow(database, 'comida', buildComida({ id_bebida: null }))

      // 50 g × 2 = 100 g netos: los valores por 100 g del alimento, tal cual.
      expect(
        await database.select(
          `SELECT calorias_kcal, proteinas_g, grasas_g, carbohidratos_disponibles_g, azucares_g, fibra_g
           FROM v_comida_nutricion WHERE id_comida = 1`,
        ),
      ).toEqual([
        {
          calorias_kcal: 350,
          proteinas_g: 13,
          grasas_g: 8,
          carbohidratos_disponibles_g: 56,
          azucares_g: 1,
          fibra_g: 11,
        },
      ])
    },
  )

  databaseTest(
    'un plato con los azúcares pendientes más un vaso da los azúcares del vaso',
    async ({ database }) => {
      await createSchema(database)
      await insertComidaChain(database)
      await database.exec(
        'UPDATE alimento SET azucares_g = NULL WHERE id_alimento = 1',
      )
      await insertVasoDeLeche(database)
      await database.exec('UPDATE comida SET id_bebida = 1 WHERE id_comida = 1')

      expect(
        await database.select(
          'SELECT azucares_g FROM v_comida_nutricion WHERE id_comida = 1',
        ),
      ).toEqual([{ azucares_g: 5 }])
    },
  )

  databaseTest(
    'un plato sin medidas más un vaso da los valores del vaso',
    async ({ database }) => {
      await createSchema(database)
      await insertVasoDeLeche(database)
      await insertRow(database, 'plato', buildPlato())
      await insertRow(database, 'comida', buildComida({ id_bebida: 1 }))

      expect(
        await database.select(
          `SELECT calorias_kcal, proteinas_g, grasas_g, carbohidratos_disponibles_g, azucares_g, fibra_g
           FROM v_comida_nutricion WHERE id_comida = 1`,
        ),
      ).toEqual([
        {
          calorias_kcal: 42,
          proteinas_g: 3,
          grasas_g: 1,
          carbohidratos_disponibles_g: 5,
          azucares_g: 5,
          fibra_g: 0,
        },
      ])
    },
  )

  databaseTest(
    'sin vaso, un nutriente pendiente en todo el plato sigue pendiente',
    async ({ database }) => {
      await createSchema(database)
      await insertComidaChain(database)
      await database.exec(
        'UPDATE alimento SET fibra_g = NULL WHERE id_alimento = 1',
      )

      expect(
        await database.select(
          'SELECT fibra_g FROM v_comida_nutricion WHERE id_comida = 1',
        ),
      ).toEqual([{ fibra_g: null }])
    },
  )
})

describe('v_dia_nutricion', () => {
  databaseTest(
    'el 2026-11-25 (el desayuno de la comida 1) da 503,0 kcal',
    async ({ database }) => {
      await createSchema(database)
      await loadSampleData(database)

      const [dia] = await database.select<{ calorias_kcal: number }>(
        "SELECT calorias_kcal FROM v_dia_nutricion WHERE fecha = '2026-11-25'",
      )

      expect(dia.calorias_kcal).toBeCloseTo(503.0, ONE_DECIMAL)
    },
  )

  databaseTest(
    'suma los registros de la misma fecha y no mezcla los de otra',
    async ({ database }) => {
      await createSchema(database)
      await insertComidasOf350Kcal(database)
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 1, fecha: '2026-11-25', id_comida: 1 }),
      )
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 2, fecha: '2026-11-25', id_comida: 2 }),
      )
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 3, fecha: '2026-11-26', id_comida: 1 }),
      )

      expect(
        await database.select(
          'SELECT fecha, calorias_kcal FROM v_dia_nutricion ORDER BY fecha',
        ),
      ).toEqual([
        { fecha: '2026-11-25', calorias_kcal: 700 },
        { fecha: '2026-11-26', calorias_kcal: 350 },
      ])
    },
  )

  databaseTest(
    'la misma comida registrada dos veces en un día cuenta dos veces',
    async ({ database }) => {
      await createSchema(database)
      await insertComidasOf350Kcal(database)
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 1, fecha: '2026-11-25', id_comida: 1 }),
      )
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 2, fecha: '2026-11-25', id_comida: 1 }),
      )

      expect(
        await database.select(
          "SELECT calorias_kcal FROM v_dia_nutricion WHERE fecha = '2026-11-25'",
        ),
      ).toEqual([{ calorias_kcal: 700 }])
    },
  )

  databaseTest(
    'una fecha sin registros no tiene fila',
    async ({ database }) => {
      await createSchema(database)
      await insertComidasOf350Kcal(database)
      await insertRow(
        database,
        'registro',
        buildRegistro({ id_registro: 1, fecha: '2026-11-25', id_comida: 1 }),
      )

      expect(
        await database.select(
          "SELECT fecha FROM v_dia_nutricion WHERE fecha = '2026-11-24'",
        ),
      ).toEqual([])
    },
  )
})

/** Leche (alimento 2) y la bebida 1, un vaso de 100 ml (medida 2): 42 kcal y 5 g de azúcares. */
async function insertVasoDeLeche(database: Database): Promise<void> {
  await insertRow(
    database,
    'alimento',
    buildAlimento({
      id_alimento: 2,
      slug: 'leche',
      nombre: 'Leche',
      unidad_base: 'ml',
      cantidad_referencia: 100,
      calorias_kcal: 42,
      proteinas_g: 3,
      grasas_g: 1,
      carbohidratos_disponibles_g: 5,
      azucares_g: 5,
      fibra_g: 0,
    }),
  )
  await insertRow(
    database,
    'medida',
    buildMedida({
      id_medida: 2,
      slug: 'leche-vaso',
      id_alimento: 2,
      cantidad: 100,
    }),
  )
  await insertRow(database, 'bebida', buildBebida({ id_medida: 2 }))
}

/** Dos comidas (ids 1 y 2) con el mismo plato: 100 g de un alimento de 350 kcal c/100 g. */
async function insertComidasOf350Kcal(database: Database): Promise<void> {
  await insertRow(
    database,
    'alimento',
    buildAlimento({ calorias_kcal: 350, cantidad_referencia: 100 }),
  )
  await insertRow(
    database,
    'medida',
    buildMedida({ cantidad: 100, factor_comestible: 1 }),
  )
  await insertRow(database, 'plato', buildPlato())
  await insertRow(database, 'plato_medida', buildPlatoMedida({ cantidad: 1 }))
  await insertRow(
    database,
    'comida',
    buildComida({ id_comida: 1, slug: 'desayuno', id_bebida: null }),
  )
  await insertRow(
    database,
    'comida',
    buildComida({ id_comida: 2, slug: 'cena', tipo: 'cena', id_bebida: null }),
  )
}
