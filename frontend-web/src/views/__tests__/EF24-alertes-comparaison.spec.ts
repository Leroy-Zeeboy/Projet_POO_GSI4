import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { useFiltresCatalogue } from '@/stores/catalogue'
import { monter } from '@/tests/outils'
import { formaterFcfa } from '@/utils/argent'
import E01 from '../catalogue/E01Catalogue.vue'

afterEach(() => {
  document.body.innerHTML = ''
})

describe('E01 — comparaison de 2 à 3 logements (EF-24)', () => {
  it('compare les champs publics côte à côte et limite à 3', async () => {
    const vue = await monter(E01)
    const cases = vue.findAll('input[data-comparer]')
    expect(vue.find('button[data-action="comparer"]').exists()).toBe(false)
    await cases[0].setValue(true)
    await cases[1].setValue(true)
    await cases[2].setValue(true)
    expect((cases[3].element as HTMLInputElement).disabled).toBe(true)
    await vue.get('button[data-action="comparer"]').trigger('click')
    const tableau = vue.get('table[data-tableau="comparaison"]')
    expect(tableau.findAll('thead th').length).toBe(4)
    expect(tableau.text()).toContain('Loyer annuel')
    expect(tableau.text()).toContain(formaterFcfa(35000 * 12))
    // EF-01 : rien de verrouillé dans la comparaison publique.
    expect(tableau.text()).not.toContain('Adresse')
    expect(tableau.text()).not.toContain('Caution')
    await tableau.trigger('keydown', { key: 'Escape' })
    expect(vue.find('table[data-tableau="comparaison"]').exists()).toBe(false)
  })
})

describe('E01 — alertes sur les nouvelles annonces (EF-24)', () => {
  it('crée une alerte avec les filtres courants, budget annuel ramené au mois', async () => {
    const vue = await monter(E01, { roles: ['ETUDIANT'] })
    const filtres = useFiltresCatalogue()
    filtres.campus = 'SOA'
    filtres.periode = 'ANNEE'
    filtres.budgetMax = 360000
    await flushPromises()
    await vue.get('button[data-action="creer-alerte"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Alerte créée')
    expect(vue.text()).toContain(`Soa · jusqu’à ${formaterFcfa(30000)} / mois`)
    await vue.get('button[data-action="supprimer-alerte"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Alerte supprimée')
  })

  it('demande au moins un critère et reste masquée au visiteur', async () => {
    const visiteur = await monter(E01)
    expect(visiteur.find('button[data-action="creer-alerte"]').exists()).toBe(false)
    const vue = await monter(E01, { roles: ['ETUDIANT'] })
    const filtres = useFiltresCatalogue()
    Object.assign(filtres, { campus: '', type: '', budgetMax: null })
    await flushPromises()
    await vue.get('button[data-action="creer-alerte"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Choisissez au moins un campus, un type ou un budget')
  })
})
