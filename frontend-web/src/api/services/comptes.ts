/** utilisateur-service : comptes bailleurs, validation (A01), profil étudiant, OTP. */
import { api } from '../client'
import type { CompteBailleur, CompteCree, DecisionBailleur, DemandeInscription, DossierBailleur, OtpEnvoye, PageDossiersBailleur, ProfilEtudiant, StatutBailleur } from '../types'

/** C01 : création de compte publique, sans jeton ; le serveur crée le compte dans Keycloak. */
export const creerCompte = (demande: DemandeInscription) =>
  api<CompteCree>('/api/comptes/inscription', { methode: 'POST', corps: demande, public: true })

/** B01 : seul message où le téléphone de retrait circule ; il n'est jamais renvoyé (RG-02). */
export const creerCompteBailleur = (formulaire: FormData) =>
  api<CompteBailleur>('/api/comptes/bailleurs', { methode: 'POST', corps: formulaire })

export const lireMonCompteBailleur = () => api<CompteBailleur>('/api/comptes/bailleurs/moi')

export const soumettreANouveau = (formulaire: FormData) =>
  api<CompteBailleur>('/api/comptes/bailleurs/moi', { methode: 'PUT', corps: formulaire })

export const listerComptesBailleurs = (statut?: StatutBailleur, page = 0) =>
  api<PageDossiersBailleur>('/api/comptes/bailleurs', { requete: { statut, page } })

export const lireDossierBailleur = (id: string) => api<DossierBailleur>(`/api/comptes/bailleurs/${id}`)

export const obtenirUrlPiece = (bailleurId: string, pieceId: string) =>
  api<{ url: string; expireLe: string }>(`/api/comptes/bailleurs/${bailleurId}/pieces/${pieceId}/url`)

export const deciderCompteBailleur = (id: string, decision: DecisionBailleur) =>
  api<CompteBailleur>(`/api/comptes/bailleurs/${id}/decision`, { methode: 'POST', corps: decision })

export const suspendreBailleur = (id: string, motif: string) =>
  api<CompteBailleur>(`/api/comptes/bailleurs/${id}/suspension`, { methode: 'POST', corps: { motif } })

export const lireMonProfilEtudiant = () => api<ProfilEtudiant>('/api/comptes/etudiants/moi')

export const demanderOtpSignature = (bailId: string) =>
  api<OtpEnvoye>('/api/comptes/otp', { methode: 'POST', corps: { finalite: 'SIGNATURE_BAIL', referenceObjet: bailId } })
