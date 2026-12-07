/**
 * Session : jeton Keycloak et rôles (ETUDIANT, ETUDIANT_INSCRIT, BAILLEUR, GESTIONNAIRE_CITE, ADMIN).
 * En mode bouchons, un profil de démonstration remplace Keycloak (jeton « bouchon:ROLE »).
 */
import { defineStore } from 'pinia'
import { definirFournisseurJeton } from '@/api/client'
import { echangerCode, lireJeton, urlAutorisation, urlDeconnexion } from '@/api/auth'
import { configuration } from '@/config'

export type Role = 'ETUDIANT' | 'ETUDIANT_INSCRIT' | 'BAILLEUR' | 'GESTIONNAIRE_CITE' | 'ADMIN'

const CLE_JETON = 'logecampus.jeton'

export const PROFILS_DEMO: { libelle: string; roles: Role[] }[] = [
  { libelle: 'Visiteur', roles: [] },
  { libelle: 'Étudiant', roles: ['ETUDIANT'] },
  { libelle: 'Étudiant inscrit', roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'] },
  { libelle: 'Bailleur', roles: ['BAILLEUR'] },
  { libelle: 'Gestionnaire de cité', roles: ['GESTIONNAIRE_CITE'] },
  { libelle: 'Administrateur', roles: ['ADMIN'] },
]

function etatDepuisJeton(jeton: string | null) {
  if (!jeton) return { jeton: null, roles: [] as Role[], nom: null as string | null }
  if (jeton.startsWith('bouchon:')) {
    const roles = jeton.slice('bouchon:'.length).split(',').filter(Boolean) as Role[]
    return { jeton, roles, nom: 'Démonstration' }
  }
  const contenu = lireJeton(jeton)
  if (contenu.expireA < Date.now()) return { jeton: null, roles: [] as Role[], nom: null }
  return { jeton, roles: contenu.roles as Role[], nom: contenu.nom ?? null }
}

export const useSession = defineStore('session', {
  state: () => etatDepuisJeton(globalThis.sessionStorage?.getItem(CLE_JETON) ?? null),
  getters: {
    connecte: (s) => s.jeton !== null,
    a: (s) => (role: Role) => s.roles.includes(role),
    /** Statut affiché dans la barre supérieure (EF-03). */
    statutProfil(s): string {
      if (s.roles.includes('ADMIN')) return 'Administrateur'
      if (s.roles.includes('GESTIONNAIRE_CITE')) return 'Gestionnaire de cité'
      if (s.roles.includes('BAILLEUR')) return 'Bailleur'
      if (s.roles.includes('ETUDIANT_INSCRIT')) return 'Étudiant inscrit'
      if (s.roles.includes('ETUDIANT')) return 'Étudiant'
      return 'Visiteur'
    },
  },
  actions: {
    utiliserJeton(jeton: string | null) {
      Object.assign(this, etatDepuisJeton(jeton))
      if (this.jeton) sessionStorage.setItem(CLE_JETON, this.jeton)
      else sessionStorage.removeItem(CLE_JETON)
    },
    /** Profil de démonstration (bouchons seulement). */
    choisirProfilDemo(roles: Role[]) {
      this.utiliserJeton(roles.length ? `bouchon:${roles.join(',')}` : null)
    },
    async connecter(suite?: string) {
      if (configuration.bouchons) return
      window.location.assign(await urlAutorisation(suite))
    },
    /**
     * EF-05 : après le dépôt du dossier, Keycloak a remplacé ETUDIANT par BAILLEUR.
     * Une reconnexion (silencieuse grâce à la session Keycloak) apporte un jeton avec le nouveau rôle.
     * Renvoie false si la page va être rechargée.
     */
    async devenirBailleur(suite: string): Promise<boolean> {
      if (this.jeton?.startsWith('bouchon:')) {
        this.choisirProfilDemo(['BAILLEUR'])
        return true
      }
      await this.connecter(suite)
      return false
    },
    async terminerConnexion(code: string, etat: string) {
      this.utiliserJeton(await echangerCode(code, etat))
    },
    /** Après le paiement confirmé de l'inscription, le rôle ETUDIANT_INSCRIT arrive avec un nouveau jeton. */
    marquerInscrit() {
      if (configuration.bouchons && this.roles.includes('ETUDIANT') && !this.roles.includes('ETUDIANT_INSCRIT')) {
        this.choisirProfilDemo([...this.roles, 'ETUDIANT_INSCRIT'])
      }
    },
    deconnecter() {
      const reel = this.jeton !== null && !this.jeton.startsWith('bouchon:')
      this.utiliserJeton(null)
      if (reel) window.location.assign(urlDeconnexion())
    },
  },
})

/** Branche le jeton de la session sur le client HTTP. */
export function brancherSessionSurClient(session: ReturnType<typeof useSession>) {
  definirFournisseurJeton(() => session.jeton)
}
