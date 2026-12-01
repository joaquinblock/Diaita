import sqlite3InitModule from '@sqlite.org/sqlite-wasm'
import { DatabaseOpenError, type Database } from './database'
import { wrapSqliteConnection } from './sqliteDatabase'

const DATABASE_FILENAME = '/diaita.sqlite3'

/** Abre la base guardada en el navegador (OPFS); sin OPFS rechaza, nunca cae a memoria. */
export async function openPersistentDatabase(): Promise<Database> {
  try {
    const sqlite = await sqlite3InitModule()
    // opfs-sahpool guarda en OPFS sin SharedArrayBuffer: no pide COOP/COEP (ADR 0002).
    const pool = await sqlite.installOpfsSAHPoolVfs({})
    return wrapSqliteConnection(new pool.OpfsSAHPoolDb(DATABASE_FILENAME))
  } catch (error) {
    throw new DatabaseOpenError(errorMessage(error), { cause: error })
  }
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error)
}
