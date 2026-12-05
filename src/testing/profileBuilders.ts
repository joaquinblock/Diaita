import type { Profile } from '../features/perfil/profileSchema'

/** Un perfil válido (el hombre de CA1 de la story 3): el test pisa solo lo que le importa. */
export function buildProfile(overrides: Partial<Profile> = {}): Profile {
  return { sex: 'male', age: 26, weightKg: 80, heightCm: 178, ...overrides }
}
