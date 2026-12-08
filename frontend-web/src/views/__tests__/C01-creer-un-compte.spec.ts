import { afterEach, describe, expect, it, vi } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { definirTransportBouchons } from '@/api/client'
import router from '@/router'
import { useSession } from '@/stores/session'
import { monter } from '@/tests/outils'
import C01 from '../compte/C01CreerUnCompte.vue'
import Connexion from '../ConnexionRequise.vue'

afterEach(() => {
  document.body.innerHTML = ''
})

async function remplir(vue: Awaited<ReturnType<typeof monter>>, profil: 'ETUDIANT' | 'BAILLEUR', email = 'aicha@exemple.cm') {
  await vue.get(`input[name="profil"][value="${profil}"]`).setValue(true)
  await vue.get('#nomComplet').setValue('Aïcha Ndongo')
  await vue.get('#email').setValue(email)
  await vue.get('#telephoneInscription').setValue('677123456')
  await vue.get('#motDePasse').setValue('motdepasse-solide')
  await vue.get('#confirmation').setValue('motdepasse-solide')
}

describe('C01 — créer un compte sans administrateur (EF-04, EF-05)', () => {
  it('est accessible sans être connecté, depuis la page de connexion', async () => {
    const vue = await monter(Connexion, { chemin: '/connexion' })
    expect(vue.get('a[href="/inscription"]').text()).toContain('Créer un compte')
    await router.push('/inscription')
    expect(router.currentRoute.value.name).toBe('C01')
  })

  it('crée un compte étudiant et ouvre le catalogue', async () => {
    const vue = await monter(C01, { chemin: '/inscription' })
    await remplir(vue, 'ETUDIANT')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(useSession().roles).toEqual(['ETUDIANT'])
    await vi.waitUntil(() => router.currentRoute.value.name === 'E01')
  })

  it('crée un compte bailleur et ouvre le dépôt du dossier (B01)', async () => {
    const vue = await monter(C01, { chemin: '/inscription' })
    await remplir(vue, 'BAILLEUR', 'jean@exemple.cm')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(useSession().roles).toEqual(['BAILLEUR'])
    await vi.waitUntil(() => router.currentRoute.value.name === 'B01')
  })

  it('signale chaque champ invalide sans rien envoyer', async () => {
    const vue = await monter(C01, { chemin: '/inscription' })
    await vue.get('#email').setValue('pas-un-email')
    await vue.get('#telephoneInscription').setValue('12345')
    await vue.get('#motDePasse').setValue('court')
    await vue.get('#confirmation').setValue('autre')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Choisissez votre profil')
    expect(vue.text()).toContain('Le nom complet est obligatoire')
    expect(vue.text()).toContain('Adresse e-mail invalide')
    expect(vue.text()).toContain('Numéro camerounais attendu')
    expect(vue.text()).toContain('10 caractères au moins')
    expect(vue.text()).toContain('Les deux mots de passe diffèrent')
    expect(router.currentRoute.value.name).toBe('C01')
  })

  it('refuse un e-mail déjà utilisé', async () => {
    const vue = await monter(C01, { chemin: '/inscription' })
    await remplir(vue, 'ETUDIANT', 'deja@exemple.cm')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Un compte existe déjà avec cet e-mail')
    expect(router.currentRoute.value.name).toBe('C01')
  })


  it('n’évoque jamais une « session expirée » : la création de compte se fait sans session', async () => {
    const vue = await monter(C01, {
      chemin: '/inscription',
      preparer: () => definirTransportBouchons(async () => ({ statut: 401, corps: undefined })),
    })
    await remplir(vue, 'ETUDIANT')
    await vue.get('form').trigger('submit')
    await flushPromises()
    expect(vue.text()).not.toContain('session')
    expect(vue.text()).toContain('La création de compte est indisponible pour le moment')
  })
})
