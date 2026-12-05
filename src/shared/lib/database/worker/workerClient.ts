import type { Database, SqlParams, SqlRow } from '../database'
import type {
  ClientEndpoint,
  DatabaseRequest,
  DatabaseResponse,
} from './workerProtocol'

const WORKER_FAILED_MESSAGE = 'No se pudo cargar el worker de la base'

type PendingRequest = {
  resolve: (rows: SqlRow[]) => void
  reject: (error: Error) => void
}

/**
 * Una `Database` que manda cada pedido al worker por `endpoint`. Cada pedido
 * lleva un id, así las respuestas se reparten bien aunque lleguen en paralelo.
 * Si el worker no carga, rechaza todo: si no, el arranque esperaría para siempre.
 */
export function createWorkerClient(endpoint: ClientEndpoint): Database {
  let nextId = 0
  const pending = new Map<number, PendingRequest>()
  let workerFailure: Error | undefined

  endpoint.addEventListener('error', () => {
    workerFailure = new Error(WORKER_FAILED_MESSAGE)
    for (const request of pending.values()) request.reject(workerFailure)
    pending.clear()
  })

  endpoint.onmessage = (event: MessageEvent<DatabaseResponse>) => {
    const response = event.data
    const request = pending.get(response.id)
    if (!request) return
    pending.delete(response.id)
    if (response.ok) request.resolve(response.rows)
    else request.reject(new Error(response.message))
  }

  function send(
    kind: DatabaseRequest['kind'],
    sql: string,
    params?: SqlParams,
  ): Promise<SqlRow[]> {
    if (workerFailure) return Promise.reject(workerFailure)
    const id = nextId++
    return new Promise((resolve, reject) => {
      pending.set(id, { resolve, reject })
      endpoint.postMessage({ id, kind, sql, params } satisfies DatabaseRequest)
    })
  }

  return {
    async exec(sql, params) {
      await send('exec', sql, params)
    },
    async select<Row extends SqlRow>(sql: string, params?: SqlParams) {
      return (await send('select', sql, params)) as Row[]
    },
  }
}
