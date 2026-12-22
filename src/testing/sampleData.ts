import { parse } from 'csv-parse/sync'
import alimentoCsv from '../../alimento.csv?raw'
import comidaCsv from '../../comida.csv?raw'
import medidaCsv from '../../medida.csv?raw'
import platoCsv from '../../plato.csv?raw'
import platoMedidaCsv from '../../plato_medida.csv?raw'
import rangoTamanoCsv from '../../rango_tamano.csv?raw'
import recipienteCsv from '../../recipiente.csv?raw'
import registroCsv from '../../registro.csv?raw'
import vistaPlatoCalculadoCsv from '../../vista_plato_calculado.csv?raw'
import type { Database, SqlValue } from '../shared/lib/database/database'

type CsvRow = Record<string, string>

/** Los CSV de la raíz en orden de claves foráneas: cada tabla después de las que referencia. */
const CATALOG_AND_PLATOS = [
  { table: 'alimento', csv: alimentoCsv },
  { table: 'recipiente', csv: recipienteCsv },
  { table: 'medida', csv: medidaCsv },
  { table: 'rango_tamano', csv: rangoTamanoCsv },
  { table: 'plato', csv: platoCsv },
  { table: 'plato_medida', csv: platoMedidaCsv },
] as const

const COMIDAS = [
  { table: 'comida', csv: comidaCsv },
  { table: 'registro', csv: registroCsv },
] as const

/** La bebida de la comida 1: leche en la taza mariposa (medida 14). */
const EXAMPLE_BEBIDA = {
  id_bebida: 1,
  slug: 'taza-grande-leche',
  nombre: 'Taza grande de leche',
  id_medida: 14,
}

export function parseCsv(csv: string): CsvRow[] {
  return parse(csv, { columns: true, skip_empty_lines: true })
}

export function readExpectedPlatoNutricion(): CsvRow[] {
  return parseCsv(vistaPlatoCalculadoCsv)
}

/** En los CSV el vacío es PENDIENTE (NULL, no 0) y los booleanos van como true/false. */
function toSqlValue(text: string): SqlValue {
  if (text === '') return null
  if (text === 'true') return 1
  if (text === 'false') return 0
  return text
}

export async function insertRow(
  database: Database,
  table: string,
  row: Record<string, SqlValue>,
): Promise<void> {
  const columns = Object.keys(row)
  const placeholders = columns.map(() => '?').join(', ')
  await database.exec(
    `INSERT INTO ${table} (${columns.join(', ')}) VALUES (${placeholders})`,
    Object.values(row),
  )
}

export async function loadSampleData(database: Database): Promise<void> {
  await insertCsvTables(database, CATALOG_AND_PLATOS)
  await insertRow(database, 'bebida', EXAMPLE_BEBIDA)
  await insertCsvTables(database, COMIDAS)
}

async function insertCsvTables(
  database: Database,
  tables: readonly { table: string; csv: string }[],
): Promise<void> {
  for (const { table, csv } of tables) {
    for (const row of parseCsv(csv)) {
      const values = Object.fromEntries(
        Object.entries(row).map(([column, text]) => [column, toSqlValue(text)]),
      )
      await insertRow(database, table, values)
    }
  }
}
