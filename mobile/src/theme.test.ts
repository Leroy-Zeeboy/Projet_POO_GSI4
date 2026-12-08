import { choisirCouleurs, couleurs, couleursSombres } from './theme'

test('le thème sombre suit le réglage de l’appareil', () => {
  expect(choisirCouleurs('dark')).toBe(couleursSombres)
  expect(choisirCouleurs('light')).toBe(couleurs)
  expect(choisirCouleurs(null)).toBe(couleurs)
})

test('la couleur d’action reste le vert de la charte', () => {
  expect(couleursSombres.vert).toBe('#14764F')
})
