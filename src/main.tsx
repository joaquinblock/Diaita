import { StrictMode, type ReactNode } from 'react'
import { createRoot } from 'react-dom/client'
import { App } from './app/App.tsx'
import { DatabaseErrorScreen } from './app/DatabaseErrorScreen.tsx'
import { errorMessage } from './shared/utils/errorMessage.ts'
import { openAppDatabase } from './shared/lib/database/openAppDatabase.ts'

const rootElement = document.getElementById('root')
if (!rootElement) throw new Error('Falta el elemento #root en index.html')

// La base se abre antes del primer render: sin ella la app no tiene datos.
async function renderStartScreen(): Promise<ReactNode> {
  try {
    await openAppDatabase()
    return <App />
  } catch (error) {
    return <DatabaseErrorScreen reason={errorMessage(error)} />
  }
}

createRoot(rootElement).render(
  <StrictMode>{await renderStartScreen()}</StrictMode>,
)
