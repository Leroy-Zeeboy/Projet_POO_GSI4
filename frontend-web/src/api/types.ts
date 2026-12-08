/**
 * Types des contrats HTTP, recopiés des fichiers backend/<service>/src/main/resources/static/openapi.yaml.
 * Montants : FCFA entiers (number entier, jamais de décimales). Dates : chaînes ISO 8601 en UTC.
 * RG-02 : aucun type de réponse ne porte de téléphone de bailleur ; seuls des numéros masqués circulent.
 */

export type Campus = 'YAOUNDE_1' | 'DOUALA' | 'DSCHANG' | 'BUEA' | 'SOA'
export type TypeLogement = 'CHAMBRE' | 'STUDIO' | 'APPARTEMENT' | 'MINI_CITE'
export type Operateur = 'MTN' | 'ORANGE'
export type Equipement =
  | 'EAU_INCLUSE'
  | 'EAU_COURANTE'
  | 'FORAGE'
  | 'ELECTRICITE_PREPAYEE'
  | 'COMPTEUR_INDIVIDUEL'
  | 'DOUCHE_INTERNE'
  | 'ESPACE_CUISINE'
  | 'GARDIEN'
  | 'SECURITE_24H'
  | 'PARKING'

export interface Pagination {
  page: number
  taille: number
  total: number
}

/** Erreur ProblemDetail (RFC 9457). */
export interface Probleme {
  type?: string
  title?: string
  status?: number
  detail?: string
  champs?: Record<string, string>
  essaisRestants?: number
  paiementId?: string
}

// ---------- utilisateur-service ----------

export type StatutBailleur = 'EN_ATTENTE' | 'VALIDE' | 'CORRECTION_DEMANDEE' | 'REFUSE' | 'SUSPENDU'

export interface CompteBailleur {
  id: string
  nomComplet: string
  statut: StatutBailleur
  motifDecision?: string | null
  numeroRetraitMasque: string
  operateurRetrait: Operateur
  soumisLe: string
  decideLe?: string | null
}

export interface Piece {
  id: string
  nature: 'IDENTITE' | 'PROPRIETE_OU_MANDAT'
  typeMime: string
  deposeeLe: string
}

export interface DossierBailleur {
  id: string
  nomComplet: string
  typePiece: 'CNI' | 'PASSEPORT'
  numeroPiece: string
  adresse: string
  statut: StatutBailleur
  numeroRetraitMasque: string
  pieces: Piece[]
  soumisLe: string
}

export interface PageDossiersBailleur {
  contenu: DossierBailleur[]
  page: number
  taille: number
  total: number
}

export interface DecisionBailleur {
  decision: 'VALIDER' | 'DEMANDER_CORRECTION' | 'REFUSER'
  motif?: string
}

export type StatutInscription = 'VISITEUR' | 'PAIEMENT_EN_ATTENTE' | 'INSCRIT'

export interface ProfilEtudiant {
  id: string
  nomComplet: string
  campus?: Campus | null
  typeLogementPrefere?: TypeLogement | null
  budgetMaxFcfa?: number | null
  statutInscription: StatutInscription
  recuNumero?: string | null
  inscritLe?: string | null
}

export interface OtpEnvoye {
  otpId: string
  expireLe: string
  canaux: ('SMS' | 'EMAIL')[]
}

// ---------- logement-service ----------

export type StatutAnnonce = 'PUBLIEE' | 'RESERVEE' | 'LOUEE' | 'ARCHIVEE' | 'SUSPENDUE'

export interface DemandeLogement {
  titre: string
  type: TypeLogement
  campus: Campus
  adresse: string
  distanceMinutes: number
  nombrePieces?: number
  loyerMensuelFcfa: number
  cautionFcfa?: number
  placesTotal?: number
  visiteDisponible?: boolean
  equipements?: Equipement[]
  latitude?: number
  longitude?: number
}

export interface Photo {
  id: string
  ordre: number
  url: string
  urlVignette?: string | null
}

export interface ResumeAnnonce {
  id: string
  titre: string
  type: TypeLogement
  campus: Campus
  distanceMinutes: number
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  statut: StatutAnnonce
  verifie: boolean
  visiteDisponible?: boolean
  placesRestantes: number
  vignette?: string | null
}

export interface LogementDetail extends ResumeAnnonce {
  adresse: string
  nombrePieces: number
  cautionFcfa?: number | null
  reservationEnLigne: boolean
  equipements: Equipement[]
  photos: Photo[]
  latitude?: number | null
  longitude?: number | null
}

// ---------- recherche-service ----------

export type Periode = 'MOIS' | 'ANNEE'
export type Tri = 'PERTINENCE' | 'PRIX_CROISSANT' | 'PRIX_DECROISSANT' | 'DISTANCE'
export type Conseil = 'AUGMENTER_BUDGET' | 'CHANGER_TYPE' | 'ELARGIR_DISTANCE' | 'RETIRER_EQUIPEMENTS'

export interface CartePublique {
  logementId: string
  titre: string
  type: TypeLogement
  /** Code de campus ; un code inconnu doit être accepté (contrat recherche-service). */
  campus: string
  distanceMinutes: number
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  verifie: boolean
  visiteDisponible: boolean
  placesRestantes: number
}

export interface CampusResume {
  code: string
  libelle: string
  nombreAnnonces: number
}

export interface PageCartesPubliques extends Pagination {
  conseils: Conseil[]
  elements: CartePublique[]
}

export interface CarteInscrit extends CartePublique {
  equipements: Equipement[]
  position?: { latitude: number; longitude: number } | null
}

export interface PageCartesInscrits extends Pagination {
  conseils: Conseil[]
  elements: CarteInscrit[]
}

export interface FiltresCatalogue {
  campus?: string
  type?: TypeLogement
  budgetMax?: number
  periode?: Periode
  distanceMax?: number
  disponible?: boolean
  tri?: Tri
  page?: number
  taille?: number
}

// ---------- bail-service ----------

export type Creneau = 'H09_11' | 'H11_13' | 'H14_16' | 'H16_18'
export type StatutVisite = 'EN_ATTENTE' | 'CONFIRMEE' | 'REPORTEE' | 'REFUSEE'

export interface Visite {
  id: string
  logementId: string
  titreLogement: string
  date: string
  creneau: Creneau
  statut: StatutVisite
  dateReportee?: string | null
  creneauReporte?: Creneau | null
}

export interface DecisionVisite {
  decision: 'CONFIRMER' | 'REPORTER' | 'REFUSER'
  nouvelleDate?: string
  nouveauCreneau?: Creneau
}

export type StatutDossier = 'DEPOSE' | 'PIECES_DEMANDEES' | 'ACCEPTE' | 'REFUSE' | 'BAIL_PREPARE'

export interface Dossier {
  id: string
  logementId: string
  titreLogement: string
  statut: StatutDossier
  etape: 1 | 2 | 3
  motifDecision?: string | null
  dateEntreeSouhaitee?: string
  deposeLe: string
}

/** Vue du bailleur : le contact est celui de l'ÉTUDIANT (EF-28), jamais celui du bailleur (RG-02). */
export interface DossierRecu extends Dossier {
  nomEtudiant: string
  contactEtudiant: string
  message?: string | null
}

export interface DecisionDossier {
  decision: 'ACCEPTER' | 'REFUSER' | 'DEMANDER_PIECES'
  motif?: string
}

export type StatutReservation = 'EN_ATTENTE_PAIEMENT' | 'CONFIRMEE' | 'ANNULEE' | 'EXPIREE' | 'CONVERTIE_EN_BAIL'

export interface Reservation {
  id: string
  logementId: string
  titreLogement: string
  cautionFcfa: number
  statut: StatutReservation
  paiementId?: string | null
  expireLe?: string | null
  creeLe: string
}

export interface DemandeBail {
  dossierId: string
  dureeMois: number
  dateDebut: string
  penaliteRetardFcfa?: number
}

export type StatutBail = 'BROUILLON' | 'EN_ATTENTE_SIGNATURES' | 'SIGNE' | 'ACTIF' | 'EN_RETARD' | 'TERMINE' | 'RESILIE'

export interface Bail {
  id: string
  logementId: string
  titreLogement: string
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  cautionFcfa: number
  penaliteRetardFcfa?: number
  dureeMois: number
  dateDebut: string
  statut: StatutBail
  signeEtudiantLe?: string | null
  signeBailleurLe?: string | null
  dateSortie?: string | null
}

export interface EtatDesLieux {
  id: string
  bailId: string
  nature: 'ENTREE' | 'SORTIE'
  observations?: string | null
  degradationsFcfa: number
  realiseLe: string
  photos: string[]
}

// ---------- paiement-service ----------

export type TypePaiement = 'INSCRIPTION' | 'CAUTION' | 'LOYER'
export type StatutPaiement = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC' | 'REMBOURSE'

/** Le client n'envoie jamais de montant : le serveur le calcule (contrat paiement-service). */
export type DemandePaiement =
  | { type: 'INSCRIPTION'; operateur: Operateur; numeroPayeur: string; nomComplet: string }
  | { type: 'CAUTION'; operateur: Operateur; numeroPayeur: string; logementId: string; bailId?: string }
  | { type: 'LOYER'; operateur: Operateur; numeroPayeur: string; bailId: string; periode: Periode }

export interface Paiement {
  id: string
  type: TypePaiement
  statut: StatutPaiement
  montantFcfa: number
  operateur: Operateur
  numeroPayeurMasque: string
  referenceOperateur?: string | null
  logementId?: string | null
  bailId?: string | null
  periode?: Periode | null
  moisCouverts?: string[]
  penaliteFcfa?: number
  quittanceNumero?: string | null
  motifEchec?: string | null
  creeLe: string
  traiteLe?: string | null
}

export interface Echeance {
  mois: string
  dateEcheance: string
  montantFcfa: number
  penaliteFcfa: number
  statut: 'A_PAYER' | 'PAYE' | 'EN_RETARD'
  quittanceNumero?: string | null
}

export interface Echeancier {
  bailId: string
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  prochaineEcheance?: Echeance | null
  echeances: Echeance[]
}

export interface SoldeBailleur {
  soldeFcfa: number
  numeroRetraitMasque: string
  operateurRetrait: Operateur
  misAJourLe: string
}

export type NatureMouvement = 'CAUTION' | 'LOYER' | 'RETRAIT' | 'RETRAIT_ANNULE' | 'REMBOURSEMENT_CAUTION' | 'RESTITUTION_CAUTION'

export interface Mouvement {
  id: string
  sens: 'CREDIT' | 'DEBIT'
  nature: NatureMouvement
  montantFcfa: number
  logementId?: string | null
  reference?: string | null
  le: string
}

export interface PageMouvements extends Pagination {
  elements: Mouvement[]
}

export interface CompteCollecte {
  liquiditesFcfa: number
  soldesDusBailleursFcfa: number
  encaissementsNetsFcfa: number
  misAJourLe: string
}

export type NatureTransaction = 'INSCRIPTION' | 'CAUTION' | 'LOYER' | 'RETRAIT' | 'REMBOURSEMENT_CAUTION' | 'RESTITUTION_CAUTION'

export interface Transaction {
  id: string
  nature: NatureTransaction
  montantFcfa: number
  referenceOperateur?: string | null
  operateur: Operateur
  logementId?: string | null
  bailleurId?: string | null
  statut: StatutPaiement
  le: string
}

export interface PageTransactions extends Pagination {
  elements: Transaction[]
}

export type StatutRetrait = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC'

export interface Retrait {
  id: string
  montantFcfa: number
  statut: StatutRetrait
  numeroRetraitMasque: string
  operateur: Operateur
  referenceOperateur?: string | null
  motifEchec?: string | null
  demandeLe: string
  traiteLe?: string | null
}

export interface PageRetraits extends Pagination {
  elements: Retrait[]
}

// ---------- maintenance-service (backend/maintenance-service/.../openapi.yaml) ----------

export type StatutIncident = 'RECU' | 'PLANIFIE' | 'RESOLU' | 'CONFIRME' | 'ROUVERT'
export type TypeIncident = 'PLOMBERIE' | 'ELECTRICITE' | 'SECURITE' | 'AUTRE'

export interface Incident {
  id: string
  bailId: string
  logementId: string
  type: TypeIncident
  description: string
  statut: StatutIncident
  avecPhoto: boolean
  reponseBailleur?: string
  dateIntervention?: string
  dateSignalement: string
  dateResolution?: string
  dateConfirmation?: string
  delaiTraitementMinutes?: number
  historique: { statut: StatutIncident; date: string; commentaire?: string }[]
}

export interface IndicateursIncidents {
  incidentsOuverts: number
  delaiMoyenResolutionMinutes?: number
}

// ---------- modération et statistiques (contrats provisoires, voir rapport) ----------

/** C01 : création de compte en libre-service ; le numéro n'est jamais renvoyé (RG-02). */
export type ProfilInscription = 'ETUDIANT' | 'BAILLEUR'

export interface DemandeInscription {
  profil: ProfilInscription
  nomComplet: string
  email: string
  telephoneInscription: string
  motDePasse: string
}

export interface CompteCree {
  utilisateurId: string
  profil: ProfilInscription
}

/** EF-24 : alerte sur les nouvelles annonces ; au moins un critère. Loyer en FCFA par mois. */
export interface DemandeAlerte {
  campus?: string
  type?: TypeLogement
  loyerMaxFcfa?: number
}

export interface Alerte {
  id: string
  campus: string | null
  type: TypeLogement | null
  loyerMaxFcfa: number | null
  creeLe: string
}

/** EF-08 : l'auteur d'un avis n'est jamais exposé. */
export type StatutAvis = 'VISIBLE' | 'SIGNALE' | 'MASQUE'

export interface Avis {
  id: string
  note: number
  commentaire: string
  statut: StatutAvis
  creeLe: string
}

export interface SyntheseAvis {
  avis: Avis[]
  noteMoyenneLogement: number | null
  nombreAvisLogement: number
  noteMoyenneBailleur: number | null
  nombreAvisBailleur: number
}

export interface AvisSignale {
  id: string
  logementId: string
  titreLogement: string
  note: number
  commentaire: string
  motifSignalement: string
  signaleLe: string
}

export interface AnnonceSignalee {
  logementId: string
  titre: string
  bailleurId: string
  nomBailleur: string
  motif: string
  nombreSignalements: number
  signaleeLe: string
}

export interface Statistiques {
  tauxOccupationPourcent: number
  loyersMoyensParCampus: { campus: Campus; loyerMoyenFcfa: number }[]
  incidentsOuverts: number
  delaiMoyenResolutionMinutes?: number
}
