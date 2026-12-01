import { errorMessage } from '../errorMessage'
import { DatabaseOpenError, type Database } from './database'
import { migrate } from './migrate'
import { MIGRATIONS } from './migrations'
import { requestPersistentStorage } from './persistentStorage'
import { createWorkerClient } from './workerClient'

export type AppDatabase = {
  database: Database
  /** Si el navegador prometió no borrar la base por falta de espacio. */
  isStoragePersisted: boolean
}

/**
 * Abre la base en su worker, la migra y pide almacenamiento persistente.
 * Cualquier falla sale como `DatabaseOpenError` con el motivo.
 */
export async function openAppDatabase(): Promise<AppDatabase> {
  try {
    const worker = new Worker(
      new URL('./database.worker.ts', import.meta.url),
      { type: 'module' },
    )
    const database = createWorkerClient(worker)
    await migrate(database, MIGRATIONS)
    const isStoragePersisted = await requestPersistentStorage(navigator.storage)
    return { database, isStoragePersisted }
  } catch (error) {
    throw new DatabaseOpenError(errorMessage(error), { cause: error })
  }
}
