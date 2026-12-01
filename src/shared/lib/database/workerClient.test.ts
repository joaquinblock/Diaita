import { describe, expect } from 'vitest'
import { databaseTest } from '../../../testing/databaseTest'
import type { Database } from './database'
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
})
