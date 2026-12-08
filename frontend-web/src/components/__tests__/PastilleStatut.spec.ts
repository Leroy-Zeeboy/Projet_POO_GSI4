import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import PastilleStatut from '../PastilleStatut.vue'

describe('PastilleStatut', () => {
  it('affiche le libellé commun du statut', () => {
    const pastille = mount(PastilleStatut, { props: { statut: 'EN_ATTENTE' } })
    expect(pastille.text()).toBe('En attente')
  })
})
