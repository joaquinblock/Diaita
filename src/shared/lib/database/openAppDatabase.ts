import { errorMessage } from '../../utils/errorMessage'
import { DatabaseOpenError, type Database } from './database'
import { migrate } from './migrations/migrate'
import { MIGRATIONS } from './migrations/migrations'
import { requestPersistentStorage } from './persistentStorage'
import { createWorkerClient } from './worker/workerClient'

export type AppDatabase = {
  database: Database
  /**
   * Si el navegador prometió no borrar la base por falta de espacio. No se
   * espera al abrir: en Firefox `persist()` muestra un aviso que puede quedar sin contestar.
   */
  isStoragePersisted: Promise<boolean>
}

/**
 * Abre la base en su worker, la migra y pide almacenamiento persistente sin esperarlo.
 * Cualquier falla sale como `DatabaseOpenError` con el motivo.
 */
export async function openAppDatabase(): Promise<AppDatabase> {
  try {
    const worker = new Worker(
      new URL('./worker/database.worker.ts', import.meta.url),
      { type: 'module' },
    )
    const database = createWorkerClient(worker)
    await migrate(database, MIGRATIONS)
    return {
      database,
      isStoragePersisted: requestPersistentStorage(navigator.storage),
    }
  } catch (error) {
    throw new DatabaseOpenError(errorMessage(error), { cause: error })
  }
}
