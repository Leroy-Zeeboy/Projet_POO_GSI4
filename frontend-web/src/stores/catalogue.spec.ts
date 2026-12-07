import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useFiltresCatalogue } from './catalogue'

describe('filtres du catalogue', () => {
  beforeEach(() => setActivePinia(createPinia()))

  it('convertit le budget lors de la bascule mensuel-annuel (EF-18)', () => {
    const filtres = useFiltresCatalogue()
    filtres.budgetMax = 25000
    filtres.basculerPeriode()
    expect(filtres.periode).toBe('ANNEE')
    expect(filtres.budgetMax).toBe(300000)
    expect(filtres.libelleBudget).toContain('annuel')
    filtres.basculerPeriode()
    expect(filtres.budgetMax).toBe(25000)
  })
})
