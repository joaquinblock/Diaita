import { test } from 'vitest'
import type { Database } from '../shared/lib/database/database'
import { openMemoryDatabase } from '../shared/lib/database/memoryDatabase'

export const databaseTest = test.extend<{ database: Database }>({
  // Vitest exige desestructurar el primer argumento aunque no se use.
  // eslint-disable-next-line no-empty-pattern
  database: async ({}, provide) => {
    await provide(await openMemoryDatabase())
  },
})

export async function listSchemaObjects(
  database: Database,
  type: 'table' | 'view',
): Promise<string[]> {
  const rows = await database.select<{ name: string }>(
    "SELECT name FROM sqlite_schema WHERE type = ? AND name NOT LIKE 'sqlite_%' ORDER BY name",
    [type],
  )
  return rows.map((row) => row.name)
}
