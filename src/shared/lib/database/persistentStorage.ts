/** La parte de `navigator.storage` que se usa: se inyecta para poder probarla. */
export type PersistableStorage = Pick<StorageManager, 'persisted' | 'persist'>

/**
 * Pide que el navegador no borre la base cuando le falta espacio. Devuelve si
 * quedó persistida. Es una protección extra: si el navegador no la da o falla,
 * la app abre igual (false).
 */
export async function requestPersistentStorage(
  storage: PersistableStorage | undefined,
): Promise<boolean> {
  if (!storage) return false
  try {
    if (await storage.persisted()) return true
    return await storage.persist()
  } catch {
    return false
  }
}
