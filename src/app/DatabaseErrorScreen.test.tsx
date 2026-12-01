// @vitest-environment jsdom
import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { DatabaseErrorScreen } from './DatabaseErrorScreen'

describe('DatabaseErrorScreen', () => {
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
})
