import sqlite3InitModule from '@sqlite.org/sqlite-wasm'
import type { Database } from './database'
import { wrapSqliteConnection } from './sqliteDatabase'

// Nombre especial de SQLite: la base vive solo en RAM, sin disco ni OPFS.
const MEMORY_FILENAME = ':memory:'

// Cargar el .wasm es caro: se inicializa una vez y la promesa se reusa.
let sqlitePromise: ReturnType<typeof sqlite3InitModule> | undefined

/** Una base nueva y vacía en RAM, para los tests en Node. */
export async function openMemoryDatabase(): Promise<Database> {
  sqlitePromise ??= sqlite3InitModule()
  const sqlite = await sqlitePromise
  // oo1 es la API de objetos de sqlite-wasm; cada DB nueva es una base limpia.
  return wrapSqliteConnection(new sqlite.oo1.DB(MEMORY_FILENAME))
}
