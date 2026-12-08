import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { monter } from '@/tests/outils'
import E01 from '../catalogue/E01Catalogue.vue'
import E03 from '../catalogue/E03FicheDetaillee.vue'
import B04 from '../bailleur/B04MesAnnonces.vue'
import B06 from '../bailleur/B06Visites.vue'

const STUDIO = '3f0b8a52-6a8e-4f7a-9d61-000000000001'
const SANS_CAUTION = '3f0b8a52-6a8e-4f7a-9d61-000000000003'

afterEach(() => {
  document.body.innerHTML = ''
})

describe('E01 — catalogue (EF-01, EF-17 à 19)', () => {
  it('montre le compteur, le bandeau de verrouillage et aucun cœur au visiteur', async () => {
    const vue = await monter(E01)
    expect(vue.text()).toContain('6 logements trouvés')
    expect(vue.text()).toContain('S’inscrire pour 500 FCFA')
    expect(vue.find('[aria-label="Ajouter aux favoris"]').exists()).toBe(false)
    expect(vue.text()).not.toContain('Rue 1')
  })

  it('bascule en prix annuel (× 12) et adapte le libellé du budget (EF-18)', async () => {
    const vue = await monter(E01)
    await vue.get('[role="switch"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Budget annuel maximum')
    expect(vue.text()).toMatch(/420\s000 FCFA/)
  })

  it('donne un conseil quand aucun logement ne correspond', async () => {
    const vue = await monter(E01)
    const budget = vue.get('input[type="number"]')
    await budget.setValue('1000')
    await budget.trigger('change')
    await flushPromises()
    expect(vue.text()).toContain('Aucun logement ne correspond.')
    expect(vue.text()).toContain('Augmentez votre budget.')
  })

  it('montre le cœur des favoris à l’étudiant inscrit (EF-20)', async () => {
    const vue = await monter(E01, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'] })
    const coeur = vue.get('[aria-label="Ajouter aux favoris"]')
    await coeur.trigger('click')
    await flushPromises()
    expect(vue.find('[aria-label="Retirer des favoris"]').exists()).toBe(true)
  })
})

describe('E03 — fiche détaillée (EF-21)', () => {
  it('reste verrouillée pour le visiteur', async () => {
    const vue = await monter(E03, { props: { logementId: STUDIO }, chemin: `/catalogue/e03/${STUDIO}` })
    expect(vue.text()).toContain('Adresse : verrouillée')
    expect(vue.text()).not.toContain('Rue 1')
    expect(vue.text()).not.toContain('Réserver')
  })

  it('est complète pour l’inscrit, avec caution et actions', async () => {
    const vue = await monter(E03, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], props: { logementId: STUDIO }, chemin: `/catalogue/e03/${STUDIO}` })
    expect(vue.text()).toContain('Rue 1')
    expect(vue.text()).toMatch(/Caution :\s*70\s000 FCFA/)
    expect(vue.text()).toContain('Réserver')
    expect(vue.text()).toContain('Aucun appel ni échange direct')
  })

  it('ne propose pas de réservation sans caution configurée (RG-05)', async () => {
    const vue = await monter(E03, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], props: { logementId: SANS_CAUTION }, chemin: `/catalogue/e03/${SANS_CAUTION}` })
    expect(vue.text()).toContain('la réservation en ligne n’est pas proposée')
    expect(vue.text()).not.toContain('Réserver')
  })

  it('refuse une demande de visite dans le passé (EF-25)', async () => {
    const vue = await monter(E03, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], props: { logementId: STUDIO }, chemin: `/catalogue/e03/${STUDIO}` })
    const bouton = vue.findAll('button').find((b) => b.text() === 'Demander une visite')!
    await bouton.trigger('click')
    await vue.get('#dateVisite').setValue('2020-01-01')
    await vue.get('[role="dialog"] form').trigger('submit')
    expect(vue.text()).toContain('à partir d’aujourd’hui')
  })
})

describe('B04 — mes annonces (EF-12)', () => {
  it('liste les annonces avec campus, loyer et statut', async () => {
    const vue = await monter(B04, { roles: ['BAILLEUR'], chemin: '/bailleur/b04' })
    expect(vue.text()).toContain('Studio meublé Ngoa-Ekellé')
    expect(vue.text()).toContain('Yaoundé I')
    expect(vue.text()).toContain('Publiée')
    expect(vue.text()).toContain('Louée')
  })
})

describe('B06 — visites (EF-26)', () => {
  it('confirme une visite en attente', async () => {
    const vue = await monter(B06, { roles: ['BAILLEUR'], chemin: '/bailleur/b06' })
    await vue.findAll('button').find((b) => b.text() === 'Confirmer')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Visite confirmée.')
  })

  it('exige une nouvelle date pour reporter', async () => {
    const vue = await monter(B06, { roles: ['BAILLEUR'], chemin: '/bailleur/b06' })
    await vue.findAll('button').find((b) => b.text() === 'Reporter')!.trigger('click')
    await vue.get('[role="dialog"] form').trigger('submit')
    expect(vue.text()).toContain('Choisissez une nouvelle date')
  })
})
