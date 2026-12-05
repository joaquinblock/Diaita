import { describe, expect, it } from 'vitest'
import { databaseTest } from '../../../../testing/databaseTest'
import type { Database } from '../database'
import { createWorkerClient } from './workerClient'
import { serveDatabase } from './workerHandler'

const workerTest = databaseTest.extend<{ client: Database }>({
  client: async ({ database }, provide) => {
    const channel = new MessageChannel()
    serveDatabase(channel.port1, database)
    await provide(createWorkerClient(channel.port2))
    channel.port1.close()
    channel.port2.close()
  },
})

describe('createWorkerClient', () => {
  workerTest(
    'select devuelve las filas como objetos con los nombres de las columnas',
    async ({ client }) => {
      await client.exec(
        'CREATE TABLE nota (id INTEGER PRIMARY KEY, texto TEXT) STRICT',
      )
      await client.exec("INSERT INTO nota VALUES (1, 'hola'), (2, 'chau')")

      expect(
        await client.select('SELECT id, texto FROM nota ORDER BY id'),
      ).toEqual([
        { id: 1, texto: 'hola' },
        { id: 2, texto: 'chau' },
      ])
    },
  )

  workerTest(
    'exec con parámetros guarda literal un texto con comillas, sin ejecutarlo como SQL',
    async ({ client }) => {
      const injection = "O'Brien' OR 1=1; DROP TABLE nota; --"
      await client.exec(
        'CREATE TABLE nota (id INTEGER PRIMARY KEY, texto TEXT) STRICT',
      )

      await client.exec('INSERT INTO nota (id, texto) VALUES (?, ?)', [
        1,
        injection,
      ])

      expect(await client.select('SELECT id, texto FROM nota')).toEqual([
        { id: 1, texto: injection },
      ])
    },
  )

  workerTest(
    'un SQL inválido rechaza con el mensaje de SQLite y el pedido siguiente funciona',
    async ({ client }) => {
      await expect(client.select('SELEC 1')).rejects.toThrow(
        'near "SELEC": syntax error',
      )

      expect(await client.select('SELECT 1 AS uno')).toEqual([{ uno: 1 }])
    },
  )

  workerTest(
    'dos pedidos en paralelo reciben cada uno su respuesta',
    async ({ client }) => {
      const [first, second] = await Promise.all([
        client.select('SELECT 1 AS valor'),
        client.select('SELECT 2 AS valor'),
      ])

      expect(first).toEqual([{ valor: 1 }])
      expect(second).toEqual([{ valor: 2 }])
    },
  )

  it('si el worker no carga, rechaza el pedido pendiente y los siguientes', async () => {
    const worker = Object.assign(new EventTarget(), {
      postMessage: () => undefined,
      onmessage: null,
    })
    const client = createWorkerClient(worker)
    const pendingRequest = client.select('SELECT 1')

    worker.dispatchEvent(new Event('error'))

    await expect(pendingRequest).rejects.toThrow(
      'No se pudo cargar el worker de la base',
    )
    await expect(client.select('SELECT 1')).rejects.toThrow(
      'No se pudo cargar el worker de la base',
    )
  })
})
