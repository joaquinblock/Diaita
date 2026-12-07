import type { Migration } from './migrate'
import esquemaComida from './0001-esquema-comida.sql?raw'
import perfil from './0002-perfil.sql?raw'

/** Todas las migraciones de la app, en orden: la versión es su posición. */
export const MIGRATIONS = [
  { version: 1, name: 'esquema-comida', sql: esquemaComida },
  { version: 2, name: 'perfil', sql: perfil },
] as const satisfies readonly Migration[]
