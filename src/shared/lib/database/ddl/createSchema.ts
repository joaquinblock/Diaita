import type { Database } from '../database'
import alimentos from './alimentos.sql?raw'
import perfil from './perfil.sql?raw'
import vistasNutricion from './vistas-nutricion.sql?raw'

// Las vistas van al final porque leen las tablas de alimentos.
const SCHEMA_FILES = [alimentos, perfil, vistasNutricion] as const

/** Crea las tablas y vistas que falten; con `IF NOT EXISTS`, correrlo otra vez no toca los datos. */
export async function createSchema(database: Database): Promise<void> {
  for (const sql of SCHEMA_FILES) {
    await database.exec(sql)
  }
}
