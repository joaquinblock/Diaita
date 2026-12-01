import type { Database } from './database'

/** Un cambio de esquema en SQL puro; `version` define el orden en que se aplica. */
export type Migration = {
  version: number
  name: string
  sql: string
}

/** Una fila por migración aplicada: la versión actual es la mayor. */
const CREATE_SCHEMA_VERSION = `CREATE TABLE IF NOT EXISTS schema_version (
  version INTEGER PRIMARY KEY,
  name TEXT NOT NULL
) STRICT`

/**
 * Lleva la base a la última versión: aplica solo las migraciones posteriores a
 * la actual, así abrir la base dos veces no reaplica nada.
 */
export async function migrate(
  database: Database,
  migrations: readonly Migration[],
): Promise<void> {
  assertConsecutiveFromOne(migrations)
  const currentVersion = await readSchemaVersion(database)
  assertAppKnowsVersion(currentVersion, migrations)
  const pending = migrations.filter(({ version }) => version > currentVersion)

  for (const migration of pending) {
    await applyMigration(database, migration)
  }
}

/** Versión del esquema; 0 si la base es nueva. Crea la tabla de versión si falta. */
export async function readSchemaVersion(database: Database): Promise<number> {
  await database.exec(CREATE_SCHEMA_VERSION)
  const [row] = await database.select<{ version: number }>(
    'SELECT COALESCE(MAX(version), 0) AS version FROM schema_version',
  )
  return row.version
}

/** La versión de la app es la cantidad de migraciones: no puede haber huecos. */
function assertConsecutiveFromOne(migrations: readonly Migration[]): void {
  const isConsecutive = migrations.every(
    ({ version }, index) => version === index + 1,
  )
  if (!isConsecutive) {
    throw new Error('Las migraciones tienen que ser consecutivas desde 1')
  }
}

/**
 * Una base migrada por una versión más nueva de la app no se toca: esta app no
 * conoce su esquema.
 */
function assertAppKnowsVersion(
  databaseVersion: number,
  migrations: readonly Migration[],
): void {
  const appVersion = migrations.length
  if (databaseVersion > appVersion) {
    throw new Error(
      `La base es de la versión ${databaseVersion} y la app conoce hasta la ${appVersion}`,
    )
  }
}

/**
 * Corre el SQL de la migración y registra su versión en una sola transacción:
 * si algo falla, no queda nada a medias.
 */
async function applyMigration(
  database: Database,
  migration: Migration,
): Promise<void> {
  await database.exec('BEGIN')
  try {
    await database.exec(migration.sql)
    await database.exec(
      'INSERT INTO schema_version (version, name) VALUES (?, ?)',
      [migration.version, migration.name],
    )
    await database.exec('COMMIT')
  } catch (error) {
    await database.exec('ROLLBACK')
    throw new Error(
      `Falló la migración ${migration.version} (${migration.name}): ${errorMessage(error)}`,
      { cause: error },
    )
  }
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error)
}
