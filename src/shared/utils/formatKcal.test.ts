import { describe, expect, test } from 'vitest'
import { formatKcal } from './formatKcal'

describe('formatKcal', () => {
  // Las basales de CA1 de la story 3, con punto de miles como se escribe en Argentina.
  test.each([
    { kcal: 2009.98784, text: '2.010 kcal' },
    { kcal: 1818.96084, text: '1.819 kcal' },
  ])('muestra $kcal como "$text"', ({ kcal, text }) => {
    expect(formatKcal(kcal)).toBe(text)
  })
})
