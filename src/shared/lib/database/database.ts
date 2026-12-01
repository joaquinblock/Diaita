export type SqlValue = string | number | null

export type SqlParams = readonly SqlValue[]

export type SqlRow = Record<string, SqlValue>

/**
 * Acceso a la base, igual en el worker y en los tests (memoria): los
 * repositorios no saben qué SQLite hay abajo.
 */
export interface Database {
  /** Corre SQL sin devolver filas (CREATE, INSERT, UPDATE...). */
  exec(sql: string, params?: SqlParams): Promise<void>
  /** Devuelve las filas como objetos `{ columna: valor }`. */
  select<Row extends SqlRow>(sql: string, params?: SqlParams): Promise<Row[]>
}
