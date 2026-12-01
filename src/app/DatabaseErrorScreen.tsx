type DatabaseErrorScreenProps = {
  reason: string
}

/** Lo que se ve si la base no abre: la app no sigue sin sus datos. */
export function DatabaseErrorScreen({ reason }: DatabaseErrorScreenProps) {
  return (
    <main role="alert">
      <h1>No se pudo abrir la base</h1>
      <p>{reason}</p>
    </main>
  )
}
