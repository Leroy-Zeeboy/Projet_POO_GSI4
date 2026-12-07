import { describe, expect, it } from 'vitest'
import { aujourdhuiDouala, formaterDate, formaterDateHeure } from './dates'

describe('dates (Africa/Douala)', () => {
  it('donne la date du jour à Douala, UTC+1', () => {
    expect(aujourdhuiDouala(new Date('2026-12-06T23:30:00Z'))).toBe('2026-12-07')
  })

  it('affiche une date-heure UTC dans le fuseau de Douala', () => {
    expect(formaterDateHeure('2026-12-06T23:30:00Z')).toContain('00:30')
  })

  it('affiche une date seule sans décalage', () => {
    expect(formaterDate('2026-12-07')).toContain('7')
    expect(formaterDate(null)).toBe('—')
  })
})
