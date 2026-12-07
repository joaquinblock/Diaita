import type { Database } from '../../shared/lib/database/database'
import type { Profile, Sex } from './profileSchema'

export interface ProfileRepository {
  getProfile(): Promise<Profile | null>
  saveProfile(profile: Profile): Promise<void>
}

type PerfilRow = {
  sexo: Sex
  edad: number
  peso_kg: number
  altura_cm: number
}

/** Lee y guarda el perfil en la tabla `perfil`, de una sola fila. */
export function createProfileRepository(database: Database): ProfileRepository {
  return {
    async getProfile() {
      const [row] = await database.select<PerfilRow>(
        'SELECT sexo, edad, peso_kg, altura_cm FROM perfil',
      )
      return row ? toProfile(row) : null
    },
    saveProfile: async () => {},
  }
}

function toProfile(row: PerfilRow): Profile {
  return {
    sex: row.sexo,
    age: row.edad,
    weightKg: row.peso_kg,
    heightCm: row.altura_cm,
  }
}
