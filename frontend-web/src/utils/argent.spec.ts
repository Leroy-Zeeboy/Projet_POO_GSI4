import { describe, expect, it } from 'vitest'
import { formaterFcfa, loyerAnnuel } from './argent'

describe('argent', () => {
  it('calcule le loyer annuel', () => {
    expect(loyerAnnuel(25000)).toBe(300000)
  })

  it('formate en FCFA', () => {
    expect(formaterFcfa(500)).toContain('FCFA')
  })
})
