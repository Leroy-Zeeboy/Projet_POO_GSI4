import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { monter } from '@/tests/outils'
import E02 from '../catalogue/E02Inscription500Fcfa.vue'
import E04 from '../catalogue/E04Paiement.vue'
import B05 from '../bailleur/B05DossiersRecus.vue'
import B07 from '../bailleur/B07Baux.vue'

const STUDIO = '3f0b8a52-6a8e-4f7a-9d61-000000000001'

afterEach(() => {
  document.body.innerHTML = ''
})

async function payer(vue: Awaited<ReturnType<typeof monter>>, numero: string) {
  await vue.get('#numeroPayeur').setValue(numero)
  await vue.get('form').trigger('submit')
  await vue.findAll('[role="dialog"] button').find((b) => b.text() === 'Confirmer le paiement')!.trigger('click')
  await flushPromises()
}

describe('E02 — inscription 500 FCFA (EF-02, EF-03, RG-09)', () => {
  it('confirme l’inscription avec un reçu numéroté', async () => {
    const vue = await monter(E02, { roles: ['ETUDIANT'], chemin: '/catalogue/e02' })
    await payer(vue, '677123456')
    expect(vue.text()).toContain('Inscription confirmée.')
    expect(vue.text()).toMatch(/Reçu n° Q-2026-/)
  })

  it('n’accorde rien en cas d’échec et propose « Réessayer »', async () => {
    const vue = await monter(E02, { roles: ['ETUDIANT'], chemin: '/catalogue/e02' })
    await payer(vue, '677123499')
    expect(vue.text()).toContain('Aucun montant n’a été encaissé')
    expect(vue.text()).toContain('Réessayer')
    expect(vue.text()).not.toContain('Reçu n°')
  })
})

describe('E04 — paiement de la caution (EF-30, EF-35)', () => {
  it('montre moyen, numéro masqué et montant avant de confirmer, puis la quittance', async () => {
    const vue = await monter(E04, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], chemin: `/catalogue/e04?type=CAUTION&logementId=${STUDIO}` })
    expect(vue.text()).toMatch(/70\s000 FCFA/)
    await vue.get('#numeroPayeur').setValue('691234567')
    await vue.get('form').trigger('submit')
    expect(vue.get('[role="dialog"]').text()).toContain('69•••••67')
    await vue.findAll('[role="dialog"] button').find((b) => b.text() === 'Confirmer le paiement')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Réservation confirmée.')
  })

  it('calcule le loyer annuel à 12 mois (RG-11)', async () => {
    const vue = await monter(E04, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], chemin: '/catalogue/e04?type=LOYER&bailId=bail-1' })
    await vue.get('input[value="ANNEE"]').setValue(true)
    expect(vue.text()).toMatch(/Payer 720\s000 FCFA/)
  })
})

describe('B05 — dossiers reçus (EF-29)', () => {
  it('exige un motif pour refuser, puis accepte un dossier', async () => {
    const vue = await monter(B05, { roles: ['BAILLEUR'], chemin: '/bailleur/b05' })
    expect(vue.text()).toContain('Téléphone de l’étudiant : 677000111')
    await vue.findAll('button').find((b) => b.text() === 'Refuser')!.trigger('click')
    await vue.get('[role="dialog"] form').trigger('submit')
    expect(vue.text()).toContain('Indiquez un motif')
    await vue.get('[role="dialog"] .bouton-discret').trigger('click')
    await vue.findAll('button').find((b) => b.text() === 'Accepter')!.trigger('click')
    await vue.get('[role="dialog"] form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Décision enregistrée')
  })
})

describe('B07 — baux (EF-33, EF-34)', () => {
  it('prépare un brouillon, l’envoie puis le signe avec le code OTP', async () => {
    const vue = await monter(B07, { roles: ['BAILLEUR'], chemin: '/bailleur/b07?dossierId=d-2' })
    await vue.get('#dateDebut').setValue('2027-01-01')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Bail préparé en brouillon.')
    await vue.findAll('button').find((b) => b.text() === 'Envoyer en signature')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('À signer')
    await vue.findAll('button').find((b) => b.text() === 'Signer')!.trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('par SMS et e-mail')
    await vue.get('#codeOtp').setValue('000000')
    await vue.get('[role="dialog"] form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Essais restants : 2')
    await vue.get('#codeOtp').setValue('123456')
    await vue.get('[role="dialog"] form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Signature enregistrée et horodatée.')
  })
})
