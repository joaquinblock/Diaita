// Así lo dice Chrome cuando otra pestaña ya tiene abierto el pool de opfs-sahpool.
const ANOTHER_TAB_REASON = 'Access Handles cannot be created'

const ANOTHER_TAB_MESSAGE =
  'Diaita ya está abierta en otra pestaña. Cerrala y recargá esta.'

const UNKNOWN_ERROR_MESSAGE =
  'Algo falló al abrir tus datos. Recargá la página; si sigue pasando, copiá el detalle técnico.'

/** Traduce el motivo técnico a lo que la persona puede hacer. */
export function describeDatabaseError(reason: string): string {
  if (reason.includes(ANOTHER_TAB_REASON)) return ANOTHER_TAB_MESSAGE
  return UNKNOWN_ERROR_MESSAGE
}
