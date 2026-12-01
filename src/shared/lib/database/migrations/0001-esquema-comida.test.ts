import { describe, expect } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import { loadSampleData } from '../../../../testing/sampleData'
import { migrate } from '../migrate'
import { MIGRATIONS } from '../migrations'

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
})
