/** Outils de test des écrans : bouchons réinitialisés, session de démonstration, vrai routeur. */
import { flushPromises, mount, type VueWrapper } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import type { Component } from 'vue'
import { definirTransportBouchons } from '@/api/client'
import { definirDelaiBouchons, reinitialiserBouchons, transportBouchons } from '@/api/bouchons'
import router from '@/router'
import { brancherSessionSurClient, useSession, type Role } from '@/stores/session'

const montes: VueWrapper[] = []

/** Démonte les écrans du test précédent (minuteries de suivi, écouteurs clavier). */
export function demonterTout() {
  montes.splice(0).forEach((v) => v.unmount())
  document.body.innerHTML = ''
}

export async function monter(
  vue: Component,
  { roles = [], props = {}, chemin = '/catalogue/e01', preparer }: { roles?: Role[]; props?: Record<string, unknown>; chemin?: string; preparer?: () => void } = {},
): Promise<VueWrapper> {
  reinitialiserBouchons()
  definirDelaiBouchons(0)
  definirTransportBouchons(transportBouchons)
  preparer?.()
  sessionStorage.clear()
  localStorage.clear()
  const pinia = createPinia()
  setActivePinia(pinia)
  const session = useSession()
  session.choisirProfilDemo(roles)
  brancherSessionSurClient(session)
  await router.push(chemin)
  await router.isReady()
  const vue2 = mount(vue, { props, global: { plugins: [pinia, router] }, attachTo: document.body })
  montes.push(vue2)
  await flushPromises()
  return vue2
}

/** Simule le choix de fichiers dans un champ de type file. */
export async function choisirFichiers(vue: VueWrapper, selecteur: string, fichiers: File[]) {
  const champ = vue.get(selecteur)
  Object.defineProperty(champ.element, 'files', { value: fichiers, configurable: true })
  await champ.trigger('change')
}

export const image = (nom = 'photo.jpg') => new File([new Uint8Array(100)], nom, { type: 'image/jpeg' })
export const pdf = (nom = 'piece.pdf') => new File([new Uint8Array(100)], nom, { type: 'application/pdf' })
