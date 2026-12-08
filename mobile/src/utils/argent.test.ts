import { loyerAnnuel } from './argent'

test('le loyer annuel vaut douze mois', () => {
  expect(loyerAnnuel(25000)).toBe(300000)
})
