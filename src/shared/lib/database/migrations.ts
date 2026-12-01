import type { Migration } from './migrate'
import esquemaComida from './migrations/0001-esquema-comida.sql?raw'

/** Todas las migraciones de la app, en orden: la versión es su posición. */
export const MIGRATIONS = [
  { version: 1, name: 'esquema-comida', sql: esquemaComida },
] as const satisfies readonly Migration[]
