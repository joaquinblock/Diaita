export type SqlValue = string | number | null

export type SqlParams = readonly SqlValue[]

export type SqlRow = Record<string, SqlValue>

/**
 * La base no abrió o no migró. El mensaje es solo el motivo: "No se pudo abrir
 * la base" lo pone la pantalla de error.
 */
export class DatabaseOpenError extends Error {
  constructor(reason: string, options?: ErrorOptions) {
    super(reason, options)
    this.name = 'DatabaseOpenError'
  }
}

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
