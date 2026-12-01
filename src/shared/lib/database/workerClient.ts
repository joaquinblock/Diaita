import type { Database, SqlParams, SqlRow } from './database'
import type {
  DatabaseRequest,
  DatabaseResponse,
  MessageEndpoint,
} from './workerProtocol'

type PendingRequest = {
  resolve: (rows: SqlRow[]) => void
  reject: (error: Error) => void
}

/**
 * Una `Database` que manda cada pedido al worker por `endpoint`. Cada pedido
 * lleva un id, así las respuestas se reparten bien aunque lleguen en paralelo.
 */
export function createWorkerClient(endpoint: MessageEndpoint): Database {
  let nextId = 0
  const pending = new Map<number, PendingRequest>()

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
