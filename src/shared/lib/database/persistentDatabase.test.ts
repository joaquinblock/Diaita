import { describe, expect, it } from 'vitest'
import { DatabaseOpenError } from './database'
import { openPersistentDatabase } from './persistentDatabase'

describe('openPersistentDatabase', () => {
  it('sin OPFS (Node) rechaza con un DatabaseOpenError que trae el motivo', async () => {
    const opening = openPersistentDatabase()

    await expect(opening).rejects.toThrow(DatabaseOpenError)
    await expect(opening).rejects.toThrow(
      'installOpfsSAHPoolVfs is not a function',
    )
  })
})
