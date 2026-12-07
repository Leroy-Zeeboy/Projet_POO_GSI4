/** paiement-service : paiements (E02, E04), échéancier, solde et retraits (B08), compte de collecte (A02). */
import { api, nouvelleCle } from '../client'
import type { CompteCollecte, DemandePaiement, Echeancier, NatureTransaction, PageMouvements, PageRetraits, PageTransactions, Paiement, Retrait, SoldeBailleur, StatutPaiement } from '../types'

/** Le montant n'est jamais envoyé : le serveur le calcule. Une nouvelle tentative = une nouvelle clé. */
export const creerPaiement = (demande: DemandePaiement, cle = nouvelleCle()) =>
  api<Paiement>('/api/paiements', { methode: 'POST', corps: demande, idempotence: cle })

export const lirePaiement = (id: string) => api<Paiement>(`/api/paiements/${id}`)

export const lireEcheancier = (bailId: string) => api<Echeancier>('/api/paiements/echeances', { requete: { bailId } })

export const lireMonSolde = () => api<SoldeBailleur>('/api/soldes/moi')
export const listerMesMouvements = (page = 0) => api<PageMouvements>('/api/soldes/moi/mouvements', { requete: { page } })

/** RG-10 : la demande ne contient aucun numéro ; le versement va au seul numéro enregistré. */
export const demanderRetrait = (montantFcfa: number, cle = nouvelleCle()) =>
  api<Retrait>('/api/retraits', { methode: 'POST', corps: { montantFcfa }, idempotence: cle })

export const listerMesRetraits = (page = 0) => api<PageRetraits>('/api/retraits', { requete: { page } })
export const lireRetrait = (id: string) => api<Retrait>(`/api/retraits/${id}`)

export const lireCompteCollecte = () => api<CompteCollecte>('/api/soldes/collecte')

export const listerTransactionsCollecte = (filtres: { nature?: NatureTransaction; statut?: StatutPaiement; page?: number } = {}) =>
  api<PageTransactions>('/api/soldes/collecte/transactions', { requete: { ...filtres } })
