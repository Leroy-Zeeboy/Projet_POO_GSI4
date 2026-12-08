import { afterEach, describe, expect, it } from 'vitest'
import { flushPromises } from '@vue/test-utils'
import { monter } from '@/tests/outils'
import A03 from '../admin/A03Moderation.vue'
import E03 from '../catalogue/E03FicheDetaillee.vue'

const STUDIO = '3f0b8a52-6a8e-4f7a-9d61-000000000001'
const AUTRE = '3f0b8a52-6a8e-4f7a-9d61-000000000005'

afterEach(() => {
  document.body.innerHTML = ''
})

const fiche = (logementId: string) =>
  monter(E03, { roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'], props: { logementId }, chemin: `/catalogue/e03/${logementId}` })

describe('E03 — avis des locataires (EF-08, RG-17)', () => {
  it('affiche les moyennes du logement et du bailleur sans jamais nommer l’auteur', async () => {
    const vue = await fiche(STUDIO)
    expect(vue.text()).toContain('Avis des locataires')
    expect(vue.text()).toContain('Logement : 4,0 / 5 (1 avis)')
    expect(vue.text()).toContain('Bailleur : 4,0 / 5')
    expect(vue.text()).toContain('Locataire vérifié')
  })

  it('publie l’avis d’un locataire du bailleur', async () => {
    const vue = await fiche(STUDIO)
    await vue.get('select#note-avis').setValue('5')
    await vue.get('textarea#commentaire-avis').setValue('Très bon accueil.')
    await vue.get('form[data-formulaire="avis"]').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('Merci, votre avis est publié.')
    expect(vue.text()).toContain('Très bon accueil.')
    expect(vue.text()).toContain('(2 avis)')
  })

  it('refuse l’avis d’un étudiant sans bail avec ce bailleur (RG-17)', async () => {
    const vue = await fiche(AUTRE)
    await vue.get('select#note-avis').setValue('4')
    await vue.get('textarea#commentaire-avis').setValue('Bien.')
    await vue.get('form[data-formulaire="avis"]').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('locataire ayant un bail avec ce bailleur')
  })

  it('refuse un commentaire contenant un numéro de téléphone (RG-02)', async () => {
    const vue = await fiche(STUDIO)
    await vue.get('textarea#commentaire-avis').setValue('Appelez le 677 12 34 56')
    await vue.get('form[data-formulaire="avis"]').trigger('submit')
    await flushPromises()
    expect(vue.text()).toContain('numéro de téléphone')
  })
})

describe('A03 — avis signalés (EF-58)', () => {
  it('masque un avis signalé', async () => {
    const vue = await monter(A03, { roles: ['ADMIN'], chemin: '/admin/a03' })
    expect(vue.text()).toContain('Avis signalés')
    expect(vue.text()).toContain('Propos insultants')
    await vue.get('button[data-action="masquer-avis"]').trigger('click')
    await flushPromises()
    expect(vue.text()).toContain('Avis masqué.')
    expect(vue.text()).not.toContain('Propos insultants')
  })
})
