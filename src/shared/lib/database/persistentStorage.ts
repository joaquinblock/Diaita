/** La parte de `navigator.storage` que se usa: se inyecta para poder probarla. */
export type PersistableStorage = Pick<StorageManager, 'persisted' | 'persist'>

/**
 * Pide que el navegador no borre la base cuando le falta espacio. Devuelve si
 * quedó persistida.
 */
export async function requestPersistentStorage(
  storage: PersistableStorage | undefined,
): Promise<boolean> {
  if (await storage!.persisted()) return true
  return storage!.persist()
}
