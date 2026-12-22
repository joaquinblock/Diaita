import type { Database, SqlValue } from '../shared/lib/database/database'
import { insertRow } from './sampleData'

type Row = Record<string, SqlValue>

/** Filas válidas para cada tabla de comida: el test pisa solo lo que le importa. */
export function buildAlimento(overrides: Row = {}): Row {
  return {
    id_alimento: 1,
    slug: 'avena',
    nombre: 'Avena',
    categoria: 'carbo',
    cantidad_referencia: 100,
    unidad_base: 'g',
    calorias_kcal: 350,
    proteinas_g: 13,
    grasas_g: 8,
    carbohidratos_disponibles_g: 56.67,
    azucares_g: 1,
    fibra_g: 11,
    ...overrides,
  }
}

export function buildRecipiente(overrides: Row = {}): Row {
  return {
    id_recipiente: 1,
    slug: 'vaso',
    nombre: 'Vaso',
    capacidad_ml: 200,
    ...overrides,
  }
}

export function buildMedida(overrides: Row = {}): Row {
  return {
    id_medida: 1,
    slug: 'avena-taza',
    id_alimento: 1,
    id_recipiente: null,
    nombre: 'Taza',
    cantidad: 100,
    factor_comestible: 1,
    verificada: 1,
    ...overrides,
  }
}

export function buildRangoTamano(overrides: Row = {}): Row {
  return {
    id_rango_tamano: 1,
    id_alimento: 1,
    nombre: 'Mediano',
    peso_min_g: 48,
    peso_max_g: 54,
    ...overrides,
  }
}

export function buildPlato(overrides: Row = {}): Row {
  return { id_plato: 1, slug: 'panqueque', nombre: 'Panqueque', ...overrides }
}

export function buildPlatoMedida(overrides: Row = {}): Row {
  return { id_plato: 1, id_medida: 1, cantidad: 1, ...overrides }
}

export function buildBebida(overrides: Row = {}): Row {
  return {
    id_bebida: 1,
    slug: 'leche-taza',
    nombre: 'Taza de leche',
    id_medida: 1,
    ...overrides,
  }
}

export function buildComida(overrides: Row = {}): Row {
  return {
    id_comida: 1,
    slug: 'desayuno',
    nombre: 'Desayuno',
    tipo: 'desayuno',
    id_plato: 1,
    id_bebida: null,
    ...overrides,
  }
}

export function buildRegistro(overrides: Row = {}): Row {
  return { id_registro: 1, fecha: '2026-11-25', id_comida: 1, ...overrides }
}

/** Un alimento, su medida, un plato que la usa y una comida con ese plato (todos con id 1). */
export async function insertComidaChain(database: Database): Promise<void> {
  await insertRow(database, 'alimento', buildAlimento())
  await insertRow(database, 'medida', buildMedida())
  await insertRow(database, 'plato', buildPlato())
  await insertRow(database, 'plato_medida', buildPlatoMedida())
  await insertRow(database, 'comida', buildComida())
}
