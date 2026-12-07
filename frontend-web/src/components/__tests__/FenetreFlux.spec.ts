import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import FenetreFlux from '../FenetreFlux.vue'

describe('FenetreFlux', () => {
  it('se ferme avec Échap', async () => {
    const fenetre = mount(FenetreFlux, { props: { titre: 'Paiement', ouverte: true }, attachTo: document.body })
    window.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }))
    expect(fenetre.emitted('fermer')).toHaveLength(1)
    fenetre.unmount()
  })

  it('propose « Réessayer » après un échec', async () => {
    const fenetre = mount(FenetreFlux, { props: { titre: 'Paiement', ouverte: true, etat: 'ECHEC' } })
    await fenetre.get('button.bouton').trigger('click')
    expect(fenetre.text()).toContain('Réessayer')
    expect(fenetre.emitted('reessayer')).toHaveLength(1)
    fenetre.unmount()
  })

  it('rappelle l’absence de contact direct (RG-02)', () => {
    const fenetre = mount(FenetreFlux, { props: { titre: 'Visite', ouverte: true } })
    expect(fenetre.text()).toContain('Aucun appel ni échange direct')
    fenetre.unmount()
  })
})
