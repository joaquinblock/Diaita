import type { Profile } from '../features/perfil/profileSchema'
import type { SqlValue } from '../shared/lib/database/database'

/** Un perfil válido (el hombre de CA1 de la story 3): el test pisa solo lo que le importa. */
export function buildProfile(overrides: Partial<Profile> = {}): Profile {
  return {
    sex: 'male',
    age: 26,
    weightKg: 80,
    heightCm: 178,
    workType: 'sitting',
    ...overrides,
  }
}

type PerfilColumn =
  'id_perfil' | 'sexo' | 'edad' | 'peso_kg' | 'altura_cm' | 'trabajo'

/** El mismo perfil como fila de la tabla `perfil`, para insertarlo directo por SQL. */
export function buildPerfilRow(
  overrides: Partial<Record<PerfilColumn, SqlValue>> = {},
): Record<string, SqlValue> {
  return {
    id_perfil: 1,
    sexo: 'male',
    edad: 26,
    peso_kg: 80,
    altura_cm: 178,
    trabajo: 'sitting',
    ...overrides,
  }
}
