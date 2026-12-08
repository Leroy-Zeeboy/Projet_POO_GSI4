import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { bouchonCompteBailleur } from '@/api/bouchons'
import router from '@/router'
import { useSession } from '@/stores/session'
import { choisirFichiers, image, monter, pdf } from '@/tests/outils'
import B01 from '../bailleur/B01CreationDuCompte.vue'
import B02 from '../bailleur/B02StatutDeVerification.vue'
import B03 from '../bailleur/B03PublierUnLogement.vue'
import A01 from '../admin/A01ValidationDesBailleurs.vue'

afterEach(() => {
  document.body.innerHTML = ''
})

describe('B01 — création du compte (EF-05)', () => {
  it('signale chaque champ obligatoire manquant', async () => {
    const vue = await monter(B01, { roles: ['BAILLEUR'], chemin: '/bailleur/b01' })
    await vue.get('form').trigger('submit')
    expect(vue.text()).toContain('Le nom complet est obligatoire.')
    expect(vue.text()).toContain('numéro Mobile Money')
    expect(vue.text()).toContain('Ce document est obligatoire.')
  })

  it('crée le compte et passe au statut de vérification', async () => {
    const vue = await monter(B01, { roles: ['BAILLEUR'], chemin: '/bailleur/b01' })
    await vue.get('#nomComplet').setValue('Jean Ndjock')
    await vue.get('#telephoneRetrait').setValue('677123456')
    await vue.get('#numeroPiece').setValue('123456789')
    await vue.get('#adresse').setValue('Mvog-Mbi, Yaoundé')
    await choisirFichiers(vue, '#pieceIdentite', [pdf()])
    await choisirFichiers(vue, '#preuvePropriete', [image()])
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(router.currentRoute.value.name).toBe('B02')
  })
})

describe('B01 — un nouvel utilisateur devient bailleur (EF-05)', () => {
  it('ouvre B01 à un compte ETUDIANT puis bascule la session en BAILLEUR', async () => {
    const vue = await monter(B01, { roles: ['ETUDIANT'], chemin: '/bailleur/b01' })
    expect(router.currentRoute.value.name).toBe('B01')
    await vue.get('#nomComplet').setValue('Jean Ndjock')
    await vue.get('#telephoneRetrait').setValue('677123456')
    await vue.get('#numeroPiece').setValue('123456789')
    await vue.get('#adresse').setValue('Mvog-Mbi, Yaoundé')
    await choisirFichiers(vue, '#pieceIdentite', [pdf()])
    await choisirFichiers(vue, '#preuvePropriete', [image()])
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(useSession().roles).toEqual(['BAILLEUR'])
    expect(router.currentRoute.value.name).toBe('B02')
  })

  it('refuse un étudiant déjà inscrit', async () => {
    const vue = await monter(B01, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], chemin: '/bailleur/b01' })
    expect(vue.text()).toContain('Un étudiant inscrit ne peut pas ouvrir de compte bailleur')
    expect(vue.find('form').exists()).toBe(false)
  })
})

describe('B02 — statut de vérification (EF-06)', () => {
  it('montre le message de l’administrateur, le numéro masqué seulement, et permet de corriger', async () => {
    const vue = await monter(B02, { roles: ['BAILLEUR'], chemin: '/bailleur/b02', preparer: () => bouchonCompteBailleur('CORRECTION_DEMANDEE') })
    expect(vue.text()).toContain('Correction demandée')
    expect(vue.text()).toContain('La preuve de propriété est illisible.')
    expect(vue.text()).toContain('67•••••56')
    await vue.get('button.bouton').trigger('click')
    expect(vue.text()).toContain('Nouvelle soumission')
  })

  it('invite à créer le compte s’il n’existe pas', async () => {
    const vue = await monter(B02, { roles: ['BAILLEUR'], chemin: '/bailleur/b02' })
    expect(vue.text()).toContain('pas encore de compte bailleur')
  })
})

describe('B03 — publier un logement (EF-09, RG-03)', () => {
  it('bloque la publication d’un compte non validé', async () => {
    const vue = await monter(B03, { roles: ['BAILLEUR'], chemin: '/bailleur/b03', preparer: () => bouchonCompteBailleur('EN_ATTENTE') })
    expect(vue.text()).toContain('Compte non validé')
    expect(vue.find('form').exists()).toBe(false)
  })

  it('exige au moins une photo et un loyer d’au moins 1 000 FCFA', async () => {
    const vue = await monter(B03, { roles: ['BAILLEUR'], chemin: '/bailleur/b03', preparer: () => bouchonCompteBailleur('VALIDE') })
    await vue.get('#loyerMensuelFcfa').setValue('500')
    await vue.get('form').trigger('submit')
    expect(vue.text()).toContain('au moins 1 000 FCFA')
    expect(vue.text()).toContain('Ajoutez au moins une photo.')
  })

  it('publie une annonce avec sa photo quand le compte est validé', async () => {
    const vue = await monter(B03, { roles: ['BAILLEUR'], chemin: '/bailleur/b03', preparer: () => bouchonCompteBailleur('VALIDE') })
    await vue.get('#titre').setValue('Studio lumineux')
    await vue.get('#adresse').setValue('Rue 12, Ngoa-Ekellé')
    await vue.get('#distanceMinutes').setValue('8')
    await vue.get('#loyerMensuelFcfa').setValue('25000')
    expect(vue.text()).toMatch(/300\s000 FCFA par an/)
    await choisirFichiers(vue, '#photos', [image()])
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Annonce publiée')
    expect(vue.text()).not.toContain('Photos refusées')
  })
})

describe('A01 — validation des bailleurs (EF-56)', () => {
  it('exige un motif pour refuser puis valide un dossier', async () => {
    const vue = await monter(A01, { roles: ['ADMIN'], chemin: '/admin/a01' })
    expect(vue.text()).toContain('Samuel Tchoua')
    await vue.get('button.bouton').trigger('click')
    expect(vue.text()).toContain('Contrôlez que le nom figure à l’identique')
    await vue.get('button.bouton-danger').trigger('click')
    expect(vue.text()).toContain('Le motif est obligatoire')
    await vue.get('button.bouton').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Compte validé.')
    expect(vue.text()).toContain('Aucun dossier à vérifier.')
  })
})
