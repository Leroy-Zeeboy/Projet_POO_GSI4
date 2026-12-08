import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { monter } from '@/tests/outils'
import G01 from '../G01SessionDeCandidatures.vue'
import G02 from '../G02ClassementEtAttribution.vue'
import G03 from '../G03EtatsDesLieux.vue'
import { reinitialiserBouchonsCite, repondreCite, score } from '../bouchonsCite'
import { anneeAcademiqueValide, type Candidature, type Session } from '../cite'

const GESTIONNAIRE = { roles: ['GESTIONNAIRE_CITE' as const] }

beforeEach(() => {
  reinitialiserBouchonsCite()
  vi.spyOn(window, 'confirm').mockReturnValue(true)
})

afterEach(() => {
  vi.restoreAllMocks()
  document.body.innerHTML = ''
})

describe('outils de la cité', () => {
  it('valide une année académique de deux années consécutives', () => {
    expect(anneeAcademiqueValide('2026-2027')).toBe(true)
    expect(anneeAcademiqueValide('2026-2028')).toBe(false)
    expect(anneeAcademiqueValide('2026')).toBe(false)
  })

  it('calcule le même score entier que cite-service (EF-52)', () => {
    const session = { chambresDisponibles: 1, criteres: { poidsInscriptionActive: 40, poidsEloignement: 35, poidsSituationSociale: 25, plafondEloignementKm: 300 } } as Session
    const candidat = { inscriptionActive: true, eloignementKm: 150, situationSociale: 'GRANDE_DIFFICULTE' } as Candidature
    expect(score(candidat, session)).toBe(8250)
  })

  it('n’expose aucun téléphone dans les réponses (RG-02)', () => {
    const reponses = ['/api/cite/sessions', '/api/cite/sessions/session-ngoa/classement', '/api/cite/sessions/session-dschang/etats-des-lieux']
      .map((chemin) => JSON.stringify(repondreCite('GET', chemin, undefined).corps).toLowerCase())
    reponses.forEach((r) => expect(r).not.toContain('telephone'))
  })
})

describe('G01 — session de candidatures (EF-49, RG-14)', () => {
  it('signale les champs invalides', async () => {
    const vue = await monter(G01, { ...GESTIONNAIRE, chemin: '/cite/g01' })
    await vue.get('form').trigger('submit')
    expect(vue.text()).toContain('La résidence est obligatoire.')
    expect(vue.text()).toContain('Format attendu : 2026-2027.')
    expect(vue.text()).toContain('Indiquez au moins une chambre.')
  })

  it('crée une session fermée avec ses critères publiés, puis l’ouvre', async () => {
    const vue = await monter(G01, { ...GESTIONNAIRE, chemin: '/cite/g01' })
    await vue.get('#residence').setValue('Cité de Buéa')
    await vue.get('#anneeAcademique').setValue('2026-2027')
    await vue.get('#chambresDisponibles').setValue('12')
    await vue.get('#cautionFcfa').setValue('10000')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Les critères sont publiés.')
    expect(vue.text()).toContain('Cité de Buéa — 2026-2027')
    expect(vue.text()).toContain('Inscription active 40')
    const ouvrir = vue.findAll('button').find((b) => b.text() === 'Ouvrir')!
    await ouvrir.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Session ouverte.')
  })
})

describe('G02 — classement et attribution (EF-52, 53, 55)', () => {
  it('classe par score, valide la liste et met le reste en liste d’attente', async () => {
    const vue = await monter(G02, { ...GESTIONNAIRE, chemin: '/cite/g02?session=session-ngoa' })
    await flushPromises()
    const rangs = vue.findAll('tbody tr').map((l) => l.text())
    expect(rangs[0]).toContain('21Y1001')
    expect(rangs[1]).toContain('21Y1003')
    expect(vue.text()).toContain('En étude')
    await vue.findAll('button').find((b) => b.text() === 'Valider la liste')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Liste validée.')
    expect(vue.text()).toContain('Rang 3 — 21Y1004')
  })

  it('attribue une chambre avec un délai pour accepter', async () => {
    const vue = await monter(G02, { ...GESTIONNAIRE, chemin: '/cite/g02?session=session-ngoa' })
    await flushPromises()
    await vue.findAll('button').find((b) => b.text() === 'Valider la liste')!.trigger('click')
    await flushPromises()
    const champ = vue.find('input[id^="chambre-cand-1"]')
    await champ.setValue('A-101')
    await vue.findAll('button').find((b) => b.text() === 'Attribuer')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Chambre A-101 attribuée à 21Y1001')
    expect(vue.text()).toContain('À accepter avant le')
  })

  it('exige un motif pour rejeter', async () => {
    const vue = await monter(G02, { ...GESTIONNAIRE, chemin: '/cite/g02?session=session-ngoa' })
    await flushPromises()
    await vue.findAll('button').find((b) => b.text() === 'Rejeter')!.trigger('click')
    await vue.findAll('button').find((b) => b.text() === 'Confirmer le rejet')!.trigger('click')
    expect(vue.text()).toContain('Le motif du rejet est obligatoire.')
  })
})

describe('G03 — états des lieux (EF-54)', () => {
  it('fait l’entrée puis la sortie et affiche la caution restituée', async () => {
    const vue = await monter(G03, { ...GESTIONNAIRE, chemin: '/cite/g03' })
    await flushPromises()
    expect(vue.text()).toContain('Chambre D-12 — 22D2001')

    await vue.findAll('button').find((b) => b.text() === 'Faire l’entrée')!.trigger('click')
    await flushPromises()
    await vue.findAll('button').find((b) => b.text() === 'Signer')!.trigger('click')
    expect(vue.text()).toContain('Renseignez tous les éléments')
    for (const select of vue.findAll('select[id^="etat-"]')) await select.setValue('BON')
    await vue.findAll('button').find((b) => b.text() === 'Signer')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('État des lieux d’entrée signé.')

    await vue.findAll('button').find((b) => b.text() === 'Faire la sortie')!.trigger('click')
    await flushPromises()
    for (const select of vue.findAll('select[id^="etat-"]')) await select.setValue('BON')
    await vue.get('#etat-PORTE').setValue('DEGRADE')
    await vue.get('#retenue-PORTE').setValue('4000')
    await vue.findAll('button').find((b) => b.text() === 'Signer')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toMatch(/Caution restituée : 8\s000 FCFA/)
  })
})
