// @vitest-environment jsdom
import { cleanup, render, screen, within } from '@testing-library/react'
import { afterEach, describe, expect, it } from 'vitest'
import { DatabaseErrorScreen } from './DatabaseErrorScreen'

describe('DatabaseErrorScreen', () => {
  afterEach(cleanup)

  it('muestra una alerta con "No se pudo abrir la base" y el motivo', () => {
    render(<DatabaseErrorScreen reason="Access Handles cannot be created" />)

    const alert = within(screen.getByRole('alert'))
    expect(
      alert.getByRole('heading', { name: 'No se pudo abrir la base' }),
    ).toHaveProperty('tagName', 'H1')
    expect(
      within(screen.getByRole('main')).getByText(
        'Access Handles cannot be created',
      ),
    ).toHaveProperty('tagName', 'P')
  })

  it('con otra pestaña abierta dice qué hacer y deja el error técnico plegado', () => {
    const reason =
      "Failed to execute 'createSyncAccessHandle' on 'FileSystemFileHandle': Access Handles cannot be created if there is another open Access Handle or Writable stream associated with the same file."

    render(<DatabaseErrorScreen reason={reason} />)

    const alert = within(screen.getByRole('alert'))
    expect(
      alert.getByText(
        'Diaita ya está abierta en otra pestaña. Cerrala y recargá esta.',
      ),
    ).toHaveProperty('tagName', 'P')
    expectTechnicalDetailFolded(reason)
  })

  it('con cualquier otro error da un mensaje genérico y deja el error técnico plegado', () => {
    const reason =
      'Falló la migración 1 (esquema-comida): SQLITE_FULL: database or disk is full'

    render(<DatabaseErrorScreen reason={reason} />)

    const alert = within(screen.getByRole('alert'))
    expect(
      alert.getByText(
        'Algo falló al abrir tus datos. Recargá la página; si sigue pasando, copiá el detalle técnico.',
      ),
    ).toHaveProperty('tagName', 'P')
    expectTechnicalDetailFolded(reason)
  })
})

/** El motivo técnico queda cerrado en "Detalle técnico", fuera de la alerta. */
function expectTechnicalDetailFolded(reason: string): void {
  const details = screen.getByRole('group')
  expect(within(details).getByText('Detalle técnico')).toBeDefined()
  expect(within(details).getByText(reason)).toBeDefined()
  expect(details).toHaveProperty('open', false)
  expect(within(screen.getByRole('alert')).queryByText(reason)).toBeNull()
}
