import type { Database } from '../../shared/lib/database/database'
import { profileSchema, type Profile, type Sex } from './profileSchema'

export interface ProfileRepository {
  getProfile(): Promise<Profile | null>
  saveProfile(profile: Profile): Promise<void>
}

// La tabla admite una sola fila, siempre con este id (CHECK en 0002-perfil).
const PROFILE_ID = 1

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
    async saveProfile(profile) {
      const row = toPerfilRow(profileSchema.parse(profile))
      await database.exec(
        `INSERT INTO perfil (id, sexo, edad, peso_kg, altura_cm) VALUES (?, ?, ?, ?, ?)
         ON CONFLICT(id) DO UPDATE SET
           sexo = excluded.sexo,
           edad = excluded.edad,
           peso_kg = excluded.peso_kg,
           altura_cm = excluded.altura_cm`,
        [PROFILE_ID, row.sexo, row.edad, row.peso_kg, row.altura_cm],
      )
    },
  }
}

function toPerfilRow(profile: Profile): PerfilRow {
  return {
    sexo: profile.sex,
    edad: profile.age,
    peso_kg: profile.weightKg,
    altura_cm: profile.heightCm,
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
