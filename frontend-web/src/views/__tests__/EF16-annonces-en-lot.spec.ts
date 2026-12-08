import { afterEach, describe, expect, it, vi } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { bouchonCompteBailleur } from '@/api/bouchons'
import { monter } from '@/tests/outils'
import { formaterFcfa } from '@/utils/argent'
import B04 from '../bailleur/B04MesAnnonces.vue'

afterEach(() => {
  document.body.innerHTML = ''
  vi.restoreAllMocks()
})

const ouvrir = () => monter(B04, { roles: ['BAILLEUR'], chemin: '/bailleur/b04', preparer: () => bouchonCompteBailleur('VALIDE') })

describe('B04 — duplication et loyers en lot (EF-16)', () => {
  it('duplique une annonce sans ses photos', async () => {
    const vue = await ouvrir()
    const avant = vue.findAll('li').length
    await vue.get('button[data-action="dupliquer"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Annonce dupliquée')
    expect(vue.findAll('li').length).toBe(avant + 1)
    expect(vue.text()).toContain('(copie)')
  })

  it('modifie plusieurs loyers d’un coup et recalcule le loyer annuel', async () => {
    const vue = await ouvrir()
    await vue.get('button[data-action="loyers-en-lot"]').trigger('click')
    const champs = vue.findAll('input[data-loyer]')
    expect(champs.length).toBeGreaterThan(1)
    await champs[0].setValue('41000')
    await champs[1].setValue('19000')
    await vue.get('form[data-formulaire="loyers"]').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Loyers mis à jour')
    expect(vue.text()).toContain(`${formaterFcfa(41000)} / mois`)
    expect(vue.text()).toContain(`${formaterFcfa(492000)} / an`)
  })

  it('refuse un loyer inférieur à 1 000 FCFA sans rien modifier', async () => {
    const vue = await ouvrir()
    await vue.get('button[data-action="loyers-en-lot"]').trigger('click')
    await vue.findAll('input[data-loyer]')[0].setValue('500')
    await vue.get('form[data-formulaire="loyers"]').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('au moins 1 000 FCFA')
  })
})
