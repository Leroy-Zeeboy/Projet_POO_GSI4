import { ajouterJours, aujourdhuiDouala, formaterDate, formaterDateHeure, formaterMois } from './dates'

test('stocké en UTC, affiché à l’heure de Douala (UTC+1)', () => {
  expect(aujourdhuiDouala(new Date('2026-12-06T23:30:00Z'))).toBe('2026-12-07')
  expect(formaterDateHeure('2026-12-07T13:05:00Z')).toBe('7 déc. 2026 à 14:05')
})

test('formats de date', () => {
  expect(formaterDate('2026-12-07')).toBe('lun. 7 déc. 2026')
  expect(ajouterJours('2026-12-31', 1)).toBe('2027-01-01')
  expect(formaterMois('2027-01')).toBe('janvier 2027')
})
