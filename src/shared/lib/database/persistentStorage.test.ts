import { describe, expect, it, vi } from 'vitest'
import { requestPersistentStorage } from './persistentStorage'

function fakeStorage({
  isPersisted,
  grantsPersistence,
}: {
  isPersisted: boolean
  grantsPersistence: boolean
}) {
  return {
    persisted: vi.fn(async () => isPersisted),
    persist: vi.fn(async () => grantsPersistence),
  }
}

describe('requestPersistentStorage', () => {
  it('si no estaba persistido y el navegador concede, devuelve true y pide una sola vez', async () => {
    const storage = fakeStorage({ isPersisted: false, grantsPersistence: true })

    expect(await requestPersistentStorage(storage)).toBe(true)
    expect(storage.persist).toHaveBeenCalledTimes(1)
  })

  it('si el navegador lo rechaza, devuelve false sin error', async () => {
    const storage = fakeStorage({
      isPersisted: false,
      grantsPersistence: false,
    })

    expect(await requestPersistentStorage(storage)).toBe(false)
  })

  it('si ya estaba persistido, devuelve true sin volver a pedir', async () => {
    const storage = fakeStorage({ isPersisted: true, grantsPersistence: true })

    expect(await requestPersistentStorage(storage)).toBe(true)
    expect(storage.persist).not.toHaveBeenCalled()
  })

  it.for([
    { situation: 'sin navigator.storage', storage: undefined },
    {
      situation: 'si persist() tira un error',
      storage: {
        persisted: async () => false,
        persist: async () => {
          throw new Error('SecurityError')
        },
      },
    },
  ])('$situation devuelve false sin error', async ({ storage }) => {
    expect(await requestPersistentStorage(storage)).toBe(false)
  })
})
