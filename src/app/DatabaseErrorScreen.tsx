import { describeDatabaseError } from './databaseErrorMessage'

type DatabaseErrorScreenProps = {
  reason: string
}

/**
 * Lo que se ve si la base no abre: la app no sigue sin sus datos. El motivo
 * técnico queda plegado, para copiarlo si hace falta reportarlo.
 */
export function DatabaseErrorScreen({ reason }: DatabaseErrorScreenProps) {
  return (
    <main>
      <div role="alert">
        <h1>No se pudo abrir la base</h1>
        <p>{describeDatabaseError(reason)}</p>
      </div>
      <details>
        <summary>Detalle técnico</summary>
        <p>{reason}</p>
      </details>
    </main>
  )
}
