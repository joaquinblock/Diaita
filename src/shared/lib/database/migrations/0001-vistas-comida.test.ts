import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import {
  loadSampleData,
  readExpectedPlatoNutricion,
} from '../../../../testing/sampleData'
import { migrate } from '../migrate'
import { MIGRATIONS } from '../migrations'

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
      await migrate(database, MIGRATIONS)
      await loadSampleData(database)

      const [plato] = await database.select<{
        peso_neto: number
        calorias_kcal: number
        proteinas_g: number
      }>(
        'SELECT peso_neto, calorias_kcal, proteinas_g FROM v_plato_nutricion WHERE plato_id = 1',
      )

      // 4 huevos grandes × 80 g × 0,88 = 281,6 g; 143 kcal y 12,56 g c/100 g.
      expect(plato.peso_neto).toBeCloseTo(281.6, ONE_DECIMAL)
      expect(plato.calorias_kcal).toBeCloseTo(402.7, ONE_DECIMAL)
      expect(plato.proteinas_g).toBeCloseTo(35.4, ONE_DECIMAL)
    },
  )

  databaseTest.for(readExpectedPlatoNutricion())(
    'el plato $plato_id ($plato) coincide con vista_plato_calculado.csv',
    async (expected, { database }) => {
      await migrate(database, MIGRATIONS)
      await loadSampleData(database)

      const [plato] = await database.select<Record<string, number>>(
        `SELECT ${PLATO_COLUMNS.join(', ')} FROM v_plato_nutricion WHERE plato_id = ?`,
        [Number(expected.plato_id)],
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
})
