// es-AR explícito: "es" y "es-ES" no separan los miles en 4 cifras ("2010").
const KCAL_FORMAT = new Intl.NumberFormat('es-AR', { maximumFractionDigits: 0 })

/** Redondea al mostrar: el dominio guarda las kcal sin redondear. */
export function formatKcal(kcal: number): string {
  return `${KCAL_FORMAT.format(kcal)} kcal`
}
