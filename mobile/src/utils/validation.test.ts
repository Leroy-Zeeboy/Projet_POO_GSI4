import { dateVisiteValide, normaliserNumero, numeroMobileMoneyValide, validerDossier, validerInscription } from './validation'

const midiDouala = new Date('2026-12-07T11:00:00Z')

test('numéro Mobile Money camerounais, avec ou sans indicatif', () => {
  expect(numeroMobileMoneyValide('677123456')).toBe(true)
  expect(numeroMobileMoneyValide('+237 677 12 34 56')).toBe(true)
  expect(numeroMobileMoneyValide('577123456')).toBe(false)
  expect(numeroMobileMoneyValide('67712345')).toBe(false)
  expect(normaliserNumero('677-12.34 56')).toBe('677123456')
})

test('EF-25 : une visite se demande à partir d’aujourd’hui à Douala', () => {
  expect(dateVisiteValide('2026-12-07', midiDouala)).toBe(true)
  expect(dateVisiteValide('2026-12-06', midiDouala)).toBe(false)
  expect(dateVisiteValide('2026-02-30', midiDouala)).toBe(false)
  // 23 h 30 UTC le 6 = 00 h 30 le 7 à Douala
  expect(dateVisiteValide('2026-12-06', new Date('2026-12-06T23:30:00Z'))).toBe(false)
})

test('inscription : nom et numéro obligatoires', () => {
  expect(validerInscription({ nomComplet: 'Aïcha Ndongo', numero: '677123456' })).toEqual({})
  expect(Object.keys(validerInscription({ nomComplet: 'A', numero: '12' }))).toEqual(['nomComplet', 'numero'])
})

test('dossier : téléphone, date future et message de 500 caractères au plus', () => {
  expect(validerDossier({ contact: '677123456', dateEntree: '2027-01-01', message: '' }, midiDouala)).toEqual({})
  const erreurs = validerDossier({ contact: 'x', dateEntree: '2026-01-01', message: 'a'.repeat(501) }, midiDouala)
  expect(Object.keys(erreurs).sort()).toEqual(['contact', 'dateEntree', 'message'])
})
