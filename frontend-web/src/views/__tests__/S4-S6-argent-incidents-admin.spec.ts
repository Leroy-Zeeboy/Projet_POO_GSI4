import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { bouchonCompteBailleur, bouchonSolde } from '@/api/bouchons'
import { monter } from '@/tests/outils'
import B08 from '../bailleur/B08SoldeEtRetraits.vue'
import B09 from '../bailleur/B09Incidents.vue'
import A02 from '../admin/A02CompteDeCollecte.vue'
import A03 from '../admin/A03Moderation.vue'
import A04 from '../admin/A04TableauDeBord.vue'

afterEach(() => {
  document.body.innerHTML = ''
})

describe('B08 — solde et retraits (EF-41, RG-10)', () => {
  it('affiche le solde et le numéro de retrait masqué seulement', async () => {
    const vue = await monter(B08, { roles: ['BAILLEUR'], chemin: '/bailleur/b08', preparer: () => bouchonCompteBailleur('VALIDE') })
    expect(vue.text()).toMatch(/185\s000 FCFA/)
    expect(vue.text()).toContain('67•••••56')
    expect(vue.text()).toContain('Caution')
  })

  it('refuse un montant supérieur au solde avant tout envoi', async () => {
    const vue = await monter(B08, { roles: ['BAILLEUR'], chemin: '/bailleur/b08', preparer: () => bouchonCompteBailleur('VALIDE') })
    await vue.get('#montantRetrait').setValue('200000')
    await vue.get('form').trigger('submit')
    expect(vue.text()).toContain('Solde insuffisant')
  })

  it('signale les liquidités insuffisantes du compte de collecte', async () => {
    const vue = await monter(B08, {
      roles: ['BAILLEUR'],
      chemin: '/bailleur/b08',
      preparer: () => {
        bouchonCompteBailleur('VALIDE')
        bouchonSolde(50000, 1000)
      },
    })
    await vue.get('#montantRetrait').setValue('20000')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Retrait momentanément impossible')
  })

  it('verse un retrait accepté vers le numéro enregistré', async () => {
    const vue = await monter(B08, { roles: ['BAILLEUR'], chemin: '/bailleur/b08', preparer: () => bouchonCompteBailleur('VALIDE') })
    await vue.get('#montantRetrait').setValue('85000')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toMatch(/Retrait de 85\s000 FCFA versé sur le 67•••••56/)
    expect(vue.text()).toMatch(/100\s000 FCFA/)
  })

  it('indique un solde nul', async () => {
    const vue = await monter(B08, { roles: ['BAILLEUR'], chemin: '/bailleur/b08', preparer: () => bouchonSolde(0) })
    expect(vue.text()).toContain('Solde nul')
  })
})

describe('A02 — compte de collecte (EF-57)', () => {
  it('affiche les montants et les transactions avec leur statut', async () => {
    const vue = await monter(A02, { roles: ['ADMIN'], chemin: '/admin/a02' })
    expect(vue.text()).toContain('Soldes dus aux bailleurs')
    expect(vue.text()).toContain('Encaissements nets')
    expect(vue.text()).toContain('Échec')
    expect(vue.text()).toContain('MTN-0001')
  })
})

describe('B09 — incidents (EF-45, RG-13)', () => {
  it('exige une réponse pour planifier, puis planifie', async () => {
    const vue = await monter(B09, { roles: ['BAILLEUR'], chemin: '/bailleur/b09' })
    await vue.findAll('button').find((b) => b.text() === 'Répondre et planifier')!.trigger('click')
    await vue.get('[role="dialog"] form').trigger('submit')
    expect(vue.text()).toContain('Écrivez une réponse')
    await vue.get('#reponseIncident').setValue('Plombier prévu demain.')
    await vue.get('[role="dialog"] form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Le locataire est notifié.')
  })

  it('ne propose « Marquer résolu » qu’après la planification', async () => {
    const vue = await monter(B09, { roles: ['BAILLEUR'], chemin: '/bailleur/b09' })
    expect(vue.findAll('button').filter((b) => b.text() === 'Marquer résolu')).toHaveLength(1)
  })
})

describe('A03 — modération (EF-58, RG-16)', () => {
  it('suspend un bailleur signalé avec un motif', async () => {
    const vue = await monter(A03, { roles: ['ADMIN'], chemin: '/admin/a03' })
    await vue.findAll('button').find((b) => b.text() === 'Suspendre le bailleur')!.trigger('click')
    await vue.get('[role="dialog"] form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('les baux en cours restent honorés')
  })
})

describe('A04 — tableau de bord (EF-59)', () => {
  it('affiche occupation, loyers moyens par campus, incidents ouverts et délai', async () => {
    const vue = await monter(A04, { roles: ['ADMIN'], chemin: '/admin/a04' })
    expect(vue.text()).toContain('Taux d’occupation')
    expect(vue.text()).toContain('Douala')
    expect(vue.text()).toContain('Incidents ouverts')
    expect(vue.text()).toContain('30 h')
  })
})
