import { basculerCanal, canauxActifs } from './preferences'

test('un type absent garde tous ses canaux ; couper un canal l’écrit explicitement', () => {
  const vide = { preferences: [] }
  expect(canauxActifs(vide, 'LOYER')).toEqual(['PUSH', 'SMS', 'EMAIL'])
  const sansSms = basculerCanal(vide, 'LOYER', 'SMS', false)
  expect(sansSms.preferences).toEqual([{ type: 'LOYER', canaux: ['PUSH', 'EMAIL'] }])
  expect(canauxActifs(basculerCanal(sansSms, 'LOYER', 'SMS', true), 'LOYER')).toEqual(['PUSH', 'SMS', 'EMAIL'])
})
