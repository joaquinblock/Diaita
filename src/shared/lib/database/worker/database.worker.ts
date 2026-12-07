import type { Database } from '../database'
import { openPersistentDatabase } from '../persistentDatabase'
import { serveDatabase } from './workerHandler'
import type { MessageEndpoint } from './workerProtocol'

// Se abre una sola vez. Si falla, cada pedido rechaza con el motivo, así que
// el error llega al hilo principal y no queda como promesa sin atender.
const opening = openPersistentDatabase()
opening.catch(() => undefined)

const openedDatabase: Database = {
  exec: async (sql, params) => (await opening).exec(sql, params),
  select: async (sql, params) => (await opening).select(sql, params),
}

// El tsconfig tipa `self` como Window (lib DOM); dentro del worker es su scope,
// que tiene postMessage y onmessage.
serveDatabase(self as unknown as MessageEndpoint, openedDatabase)
