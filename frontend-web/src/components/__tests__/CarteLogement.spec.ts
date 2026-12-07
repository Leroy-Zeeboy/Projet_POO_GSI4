import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import CarteLogement from '../CarteLogement.vue'

const base = { titre: 'Studio Ngoa-Ekellé', type: 'Studio', distanceMinutes: 8, loyerMensuelFcfa: 25000, verifie: true }

describe('CarteLogement', () => {
  it('affiche le loyer mensuel par défaut', () => {
    const carte = mount(CarteLogement, { props: base })
    expect(carte.text()).toContain('/ mois')
    expect(carte.text()).toContain('Vérifié')
  })

  it('affiche le loyer annuel égal à douze mois (EF-18)', () => {
    const carte = mount(CarteLogement, { props: { ...base, annuel: true } })
    expect(carte.text()).toMatch(/300\s000 FCFA/)
    expect(carte.text()).toContain('/ an')
  })

  it('ne montre pas le cœur au visiteur et le montre à l’inscrit', async () => {
    expect(mount(CarteLogement, { props: base }).find('button').exists()).toBe(false)
    const carte = mount(CarteLogement, { props: { ...base, favori: false } })
    await carte.get('button').trigger('click')
    expect(carte.emitted('basculerFavori')).toHaveLength(1)
  })
})
