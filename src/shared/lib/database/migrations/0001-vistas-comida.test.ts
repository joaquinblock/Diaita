import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import { loadSampleData } from '../../../../testing/sampleData'
import { migrate } from '../migrate'
import { MIGRATIONS } from '../migrations'

const ONE_DECIMAL = 1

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
})
