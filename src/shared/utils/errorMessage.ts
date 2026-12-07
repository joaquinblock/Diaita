/** El texto de un error cualquiera: un `catch` puede recibir algo que no es `Error`. */
export function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error)
}
