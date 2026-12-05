import type { SqlParams, SqlRow } from '../database'

/** Lo que el cliente le pide al worker; `id` empareja cada respuesta con su pedido. */
export type DatabaseRequest = {
  id: number
  kind: 'exec' | 'select'
  sql: string
  params?: SqlParams
}

export type DatabaseResponse =
  | { id: number; ok: true; rows: SqlRow[] }
  | { id: number; ok: false; message: string }

/** Lo mínimo de un `Worker` o un `MessagePort` que usan los dos lados. */
export type MessageEndpoint = {
  postMessage(message: unknown): void
  onmessage: ((event: MessageEvent) => void) | null
}

/** Del lado del cliente también se escucha el `error` del worker. */
export type ClientEndpoint = MessageEndpoint &
  Pick<EventTarget, 'addEventListener'>
