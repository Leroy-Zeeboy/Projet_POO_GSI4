import { describe, expect, it } from 'vitest'
import { controlerPhotos, controlerRetrait, numeroMobileMoneyValide } from './validation'

function fichier(nom: string, type: string, octets: number): File {
  return new File([new Uint8Array(octets)], nom, { type })
}

describe('validation', () => {
  it('accepte un numéro Mobile Money camerounais, avec ou sans 237', () => {
    expect(numeroMobileMoneyValide('677123456')).toBe(true)
    expect(numeroMobileMoneyValide('237691234567')).toBe(true)
    expect(numeroMobileMoneyValide('77123456')).toBe(false)
    expect(numeroMobileMoneyValide('577123456')).toBe(false)
  })

  describe('retrait (RG-10)', () => {
    it('refuse un montant nul, négatif ou décimal', () => {
      expect(controlerRetrait(0, 10000)).toMatch(/montant/i)
      expect(controlerRetrait(-5, 10000)).toMatch(/montant/i)
      expect(controlerRetrait(10.5, 10000)).toMatch(/entier/i)
    })

    it('refuse un montant supérieur au solde virtuel', () => {
      expect(controlerRetrait(10001, 10000)).toMatch(/solde/i)
    })

    it('accepte un montant égal au solde', () => {
      expect(controlerRetrait(10000, 10000)).toBeNull()
    })
  })

  describe('photos (RG-15)', () => {
    it('exige au moins une photo', () => {
      expect(controlerPhotos([], 6, 5)).toMatch(/au moins une/i)
    })

    it('refuse plus de six photos', () => {
      const photos = Array.from({ length: 7 }, (_, i) => fichier(`p${i}.jpg`, 'image/jpeg', 10))
      expect(controlerPhotos(photos, 6, 5)).toMatch(/6 photos/)
    })

    it('refuse un fichier qui n’est pas une image', () => {
      expect(controlerPhotos([fichier('a.pdf', 'application/pdf', 10)], 6, 5)).toMatch(/image/i)
    })

    it('refuse une photo de plus de 5 Mo', () => {
      expect(controlerPhotos([fichier('a.jpg', 'image/jpeg', 5 * 1024 * 1024 + 1)], 6, 5)).toMatch(/5 Mo/)
    })

    it('accepte une à six images légères', () => {
      expect(controlerPhotos([fichier('a.jpg', 'image/jpeg', 100)], 6, 5)).toBeNull()
    })
  })
})
