/**
 * Session : jetons Keycloak et rôles (ETUDIANT, ETUDIANT_INSCRIT, BAILLEUR, GESTIONNAIRE_CITE, ADMIN).
 * Les jetons sont conservés dans le stockage local : la session survit à la fermeture de l'onglet ou du navigateur.
 * Le jeton d'accès (15 min) est renouvelé seul grâce au jeton de rafraîchissement, tant que la session Keycloak vit.
 * En mode bouchons, un profil de démonstration remplace Keycloak (jeton « bouchon:ROLE »).
 */
import { defineStore } from 'pinia'
import { bouchonsActifs, definirFournisseurJeton, definirGestionnaireRefus } from '@/api/client'
import { echangerCode, lireJeton, renouvelerJetons, urlAutorisation, urlDeconnexion, type Jetons } from '@/api/auth'
import { configuration } from '@/config'

export type Role = 'ETUDIANT' | 'ETUDIANT_INSCRIT' | 'BAILLEUR' | 'GESTIONNAIRE_CITE' | 'ADMIN'

const CLE_JETON = 'logecampus.jeton'
const CLE_RAFRAICHISSEMENT = 'logecampus.rafraichissement'
/** Le jeton d'accès est renouvelé quand il lui reste moins d'une minute. */
const MARGE_MS = 60_000

let renouvellementEnCours: Promise<void> | null = null
let minuterie: ReturnType<typeof setTimeout> | null = null

function stockage(): Storage | undefined {
  try {
    return globalThis.localStorage
  } catch {
    // Stockage interdit (navigation privée stricte) : session limitée à la page.
    return undefined
  }
}

function lireStockage(cle: string): string | null {
  try {
    return stockage()?.getItem(cle) ?? null
  } catch {
    return null
  }
}

function ecrireStockage(cle: string, valeur: string | null) {
  try {
    if (valeur) stockage()?.setItem(cle, valeur)
    else stockage()?.removeItem(cle)
  } catch {
    // Sans stockage, la session reste valable jusqu'au rechargement de la page.
  }
}

const expireBientot = (jeton: string) => !jeton.startsWith('bouchon:') && lireJeton(jeton).expireA - Date.now() < MARGE_MS

export const PROFILS_DEMO: { libelle: string; roles: Role[] }[] = [
  { libelle: 'Visiteur', roles: [] },
  { libelle: 'Étudiant', roles: ['ETUDIANT'] },
  { libelle: 'Étudiant inscrit', roles: ['ETUDIANT', 'ETUDIANT_INSCRIT'] },
  { libelle: 'Bailleur', roles: ['BAILLEUR'] },
  { libelle: 'Gestionnaire de cité', roles: ['GESTIONNAIRE_CITE'] },
  { libelle: 'Administrateur', roles: ['ADMIN'] },
]

function etatDepuisJeton(jeton: string | null, rafraichissement: string | null = null) {
  const vide = { jeton: null as string | null, rafraichissement, roles: [] as Role[], nom: null as string | null }
  if (!jeton) return vide
  if (jeton.startsWith('bouchon:')) {
    const roles = jeton.slice('bouchon:'.length).split(',').filter(Boolean) as Role[]
    return { jeton, rafraichissement: null as string | null, roles, nom: 'Démonstration' as string | null }
  }
  const contenu = lireJeton(jeton)
  // Jeton expiré : on garde le jeton de rafraîchissement, reprendre() en obtiendra un nouveau.
  if (contenu.expireA < Date.now()) return vide
  return { jeton: jeton as string | null, rafraichissement, roles: contenu.roles as Role[], nom: contenu.nom ?? null }
}

export const useSession = defineStore('session', {
  state: () => etatDepuisJeton(lireStockage(CLE_JETON), lireStockage(CLE_RAFRAICHISSEMENT)),
  getters: {
    connecte: (s) => s.jeton !== null || s.rafraichissement !== null,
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
    utiliserJetons(jetons: Jetons | null) {
      Object.assign(this, etatDepuisJeton(jetons?.acces ?? null, jetons?.rafraichissement ?? null))
      ecrireStockage(CLE_JETON, this.jeton)
      ecrireStockage(CLE_RAFRAICHISSEMENT, this.rafraichissement)
      this.programmerRenouvellement()
    },
    /** Démarrage de l'application : renouvelle en silence une session restée ouverte. */
    async reprendre() {
      if (this.rafraichissement && (!this.jeton || expireBientot(this.jeton))) await this.renouveler()
      else this.programmerRenouvellement()
    },
    /** Jeton utilisable pour un appel ; renouvelé s'il expire dans moins d'une minute. */
    async jetonValide(): Promise<string | null> {
      if (this.jeton && expireBientot(this.jeton) && this.rafraichissement) await this.renouveler()
      return this.jeton
    },
    /** Le serveur a refusé le jeton : on tente un renouvellement, sinon la session est effacée (retour visiteur). */
    async jetonRefuse(): Promise<boolean> {
      if (this.jeton?.startsWith('bouchon:')) return false
      if (this.rafraichissement) {
        const avant = this.jeton
        await this.renouveler()
        if (this.jeton && this.jeton !== avant) return true
      }
      this.utiliserJetons(null)
      return false
    },
    /** Un seul renouvellement à la fois, même si plusieurs appels partent ensemble. */
    renouveler(): Promise<void> {
      const rafraichissement = this.rafraichissement
      if (!rafraichissement) return Promise.resolve()
      renouvellementEnCours ??= renouvelerJetons(rafraichissement)
        .then((jetons) => this.utiliserJetons({ acces: jetons.acces, rafraichissement: jetons.rafraichissement ?? rafraichissement }))
        .catch(() => this.utiliserJetons(null))
        .finally(() => {
          renouvellementEnCours = null
        })
      return renouvellementEnCours
    },
    /** Renouvelle le jeton une minute avant son expiration, tant que la page est ouverte. */
    programmerRenouvellement() {
      if (minuterie) clearTimeout(minuterie)
      minuterie = null
      if (!this.jeton || !this.rafraichissement || this.jeton.startsWith('bouchon:')) return
      const delai = Math.max(lireJeton(this.jeton).expireA - Date.now() - MARGE_MS, 0)
      minuterie = setTimeout(() => void this.renouveler(), delai)
    },
    /** Profil de démonstration (bouchons seulement). */
    choisirProfilDemo(roles: Role[]) {
      this.utiliserJetons(roles.length ? { acces: `bouchon:${roles.join(',')}`, rafraichissement: null } : null)
    },
    async connecter(suite?: string) {
      if (configuration.bouchons) return
      window.location.assign(await urlAutorisation(suite))
    },
    /**
     * C01 : après la création du compte, l'utilisateur se connecte par Keycloak (sa session y est déjà ouverte
     * s'il vient de s'inscrire là-bas). Avec les données simulées, le profil de démonstration est choisi directement.
     * Renvoie false si la page va être rechargée.
     */
    async ouvrirApresInscription(roles: Role[], suite: string): Promise<boolean> {
      if (bouchonsActifs()) {
        this.choisirProfilDemo(roles)
        return true
      }
      await this.connecter(suite)
      return false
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
      this.utiliserJetons(await echangerCode(code, etat))
    },
    /** Après le paiement confirmé de l'inscription, le rôle ETUDIANT_INSCRIT arrive avec un nouveau jeton. */
    marquerInscrit() {
      if (configuration.bouchons && this.roles.includes('ETUDIANT') && !this.roles.includes('ETUDIANT_INSCRIT')) {
        this.choisirProfilDemo([...this.roles, 'ETUDIANT_INSCRIT'])
      }
    },
    deconnecter() {
      const reel = (this.jeton !== null && !this.jeton.startsWith('bouchon:')) || this.rafraichissement !== null
      this.utiliserJetons(null)
      if (reel) window.location.assign(urlDeconnexion())
    },
  },
})

/** Branche le jeton de la session sur le client HTTP. */
export function brancherSessionSurClient(session: ReturnType<typeof useSession>) {
  definirFournisseurJeton(() => session.jetonValide())
  definirGestionnaireRefus(() => session.jetonRefuse())
}
