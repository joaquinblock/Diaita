import type { Database } from './database'
import type {
  DatabaseRequest,
  DatabaseResponse,
  MessageEndpoint,
} from './workerProtocol'

/** Responde por `endpoint` cada pedido que llega, contra `database`. */
export function serveDatabase(
  endpoint: MessageEndpoint,
  database: Database,
): void {
  endpoint.onmessage = async (event: MessageEvent<DatabaseRequest>) => {
    endpoint.postMessage(await handleDatabaseRequest(database, event.data))
  }
}

/**
 * Corre un pedido y lo convierte en respuesta. Un error de SQLite viaja como
 * respuesta: si se tirara, el pedido quedaría esperando para siempre.
 */
export async function handleDatabaseRequest(
  database: Database,
  request: DatabaseRequest,
): Promise<DatabaseResponse> {
  try {
    const rows =
      request.kind === 'select'
        ? await database.select(request.sql, request.params)
        : await runExec(database, request)
    return { id: request.id, ok: true, rows }
  } catch (error) {
    return { id: request.id, ok: false, message: errorMessage(error) }
  }
}

async function runExec(
  database: Database,
  request: DatabaseRequest,
): Promise<[]> {
  await database.exec(request.sql, request.params)
  return []
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error)
}
