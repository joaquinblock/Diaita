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
    expect(alert.getByText('Access Handles cannot be created')).toHaveProperty(
      'tagName',
      'P',
    )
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
    expect(alert.getByText(reason).parentElement).toHaveProperty(
      'tagName',
      'DETAILS',
    )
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
    expect(alert.getByText(reason).parentElement).toHaveProperty(
      'tagName',
      'DETAILS',
    )
  })
})
