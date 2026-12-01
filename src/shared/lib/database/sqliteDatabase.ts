import type { Database as SqliteConnection } from '@sqlite.org/sqlite-wasm'
import type { Database, SqlParams, SqlRow } from './database'

/** Adapta una conexión de sqlite-wasm a `Database`, con las claves foráneas activas. */
export function wrapSqliteConnection(connection: SqliteConnection): Database {
  // SQLite no controla las claves foráneas salvo que se pida en cada conexión.
  connection.exec('PRAGMA foreign_keys = ON')

  return {
    async exec(sql: string, params?: SqlParams) {
      // bind pasa los valores aparte del SQL: nunca se interpretan como código.
      // sql:   "INSERT INTO users (name, age) VALUES (?, ?)"
      // bind:  ["Ana", 28]
      connection.exec({ sql, bind: params })
    },
    async select<Row extends SqlRow>(sql: string, params?: SqlParams) {
      // selectObjects devuelve cada fila como { columna: valor }.
      return connection.selectObjects(sql, params) as Row[]
    },
  }
}
