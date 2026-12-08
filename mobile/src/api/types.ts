// Types des contrats OpenAPI (backend/<service>/src/main/resources/static/openapi.yaml).
// Montants : FCFA entiers (number entier). Dates : chaînes ISO 8601 en UTC.
// RG-02 : aucun type ne porte de coordonnée du bailleur.

// --- recherche-service ---
export type CodeCampus = string

/** C01 : création de compte en libre-service ; le numéro n'est jamais renvoyé (RG-02). */
export type ProfilInscription = 'ETUDIANT' | 'BAILLEUR'
export type DemandeInscription = { profil: ProfilInscription; nomComplet: string; email: string; telephoneInscription: string; motDePasse: string }
export type CompteCree = { utilisateurId: string; profil: ProfilInscription }

/** EF-08 : avis d'un locataire ; l'auteur n'est jamais exposé. */
export interface Avis {
  id: string
  note: number
  commentaire: string
  statut: 'VISIBLE' | 'SIGNALE' | 'MASQUE'
  creeLe: string
}

export interface SyntheseAvis {
  avis: Avis[]
  noteMoyenneLogement: number | null
  nombreAvisLogement: number
  noteMoyenneBailleur: number | null
  nombreAvisBailleur: number
}
export type TypeLogement = 'CHAMBRE' | 'STUDIO' | 'APPARTEMENT' | 'MINI_CITE'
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
export type Periode = 'MOIS' | 'ANNEE'
export type Conseil = 'AUGMENTER_BUDGET' | 'CHANGER_TYPE' | 'ELARGIR_DISTANCE' | 'RETIRER_EQUIPEMENTS'
export type Tri = 'PERTINENCE' | 'PRIX_CROISSANT' | 'PRIX_DECROISSANT' | 'DISTANCE'

export type CampusResume = { code: CodeCampus; libelle: string; nombreAnnonces: number }

export type CartePublique = {
  logementId: string
  titre: string
  type: TypeLogement
  campus: CodeCampus
  distanceMinutes: number
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  verifie: boolean
  visiteDisponible: boolean
  placesRestantes: number
}

export type Position = { latitude: number; longitude: number }
export type CarteInscrit = CartePublique & { equipements: Equipement[]; position?: Position | null }

export type FiltresCatalogue = {
  campus?: CodeCampus
  type?: TypeLogement
  budgetMax?: number
  periode?: Periode
  distanceMax?: number
  disponible?: boolean
  equipements?: Equipement[]
  tri?: Tri
  page?: number
  taille?: number
}

export type PageResultats<T> = { page: number; taille: number; total: number; conseils: Conseil[]; elements: T[] }

// --- logement-service ---
export type StatutAnnonce = 'PUBLIEE' | 'RESERVEE' | 'LOUEE' | 'ARCHIVEE' | 'SUSPENDUE'
export type Photo = { id: string; ordre: number; url: string; urlVignette?: string | null }
export type ResumeAnnonce = {
  id: string
  titre: string
  type: TypeLogement
  campus: CodeCampus
  distanceMinutes: number
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  statut: StatutAnnonce
  verifie: boolean
  visiteDisponible?: boolean
  placesRestantes: number
  vignette?: string | null
}
export type LogementDetail = ResumeAnnonce & {
  adresse: string
  nombrePieces: number
  cautionFcfa?: number | null
  reservationEnLigne: boolean
  equipements: Equipement[]
  photos: Photo[]
  latitude?: number | null
  longitude?: number | null
}

// --- utilisateur-service ---
export type Operateur = 'MTN' | 'ORANGE'
export type StatutInscription = 'VISITEUR' | 'PAIEMENT_EN_ATTENTE' | 'INSCRIT'
export type ProfilEtudiant = {
  id: string
  nomComplet: string
  campus?: CodeCampus | null
  typeLogementPrefere?: TypeLogement | null
  budgetMaxFcfa?: number | null
  statutInscription: StatutInscription
  recuNumero?: string | null
  inscritLe?: string | null
}
export type ModificationProfilEtudiant = {
  nomComplet: string
  campus?: CodeCampus
  typeLogementPrefere?: TypeLogement
  budgetMaxFcfa?: number
}
export type FinaliteOtp = 'INSCRIPTION' | 'CONNEXION' | 'SIGNATURE_BAIL'
export type OtpEnvoye = { otpId: string; expireLe: string; canaux: ('SMS' | 'EMAIL')[] }

// --- paiement-service ---
export type TypePaiement = 'INSCRIPTION' | 'CAUTION' | 'LOYER'
export type StatutPaiement = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC' | 'REMBOURSE'
/** Le client n'envoie jamais de montant : le serveur le calcule. */
export type DemandePaiement =
  | { type: 'INSCRIPTION'; operateur: Operateur; numeroPayeur: string; nomComplet: string }
  | { type: 'CAUTION'; operateur: Operateur; numeroPayeur: string; logementId: string; bailId?: string }
  | { type: 'LOYER'; operateur: Operateur; numeroPayeur: string; bailId: string; periode: Periode }
export type Paiement = {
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
export type Pagination<T> = { page: number; taille: number; total: number; elements: T[] }
export type StatutEcheance = 'A_PAYER' | 'PAYE' | 'EN_RETARD'
export type Echeance = {
  mois: string
  dateEcheance: string
  montantFcfa: number
  penaliteFcfa: number
  statut: StatutEcheance
  quittanceNumero?: string | null
}
export type Echeancier = {
  bailId: string
  loyerMensuelFcfa: number
  loyerAnnuelFcfa: number
  prochaineEcheance?: Echeance | null
  echeances: Echeance[]
}
export type Quittance = {
  numero: string
  paiementId: string
  type: TypePaiement
  montantFcfa: number
  referenceOperateur?: string
  logementId?: string | null
  bailId?: string | null
  moisCouverts?: string[]
  emiseLe: string
  pdfDisponible?: boolean
}

// --- bail-service ---
export type Creneau = 'H09_11' | 'H11_13' | 'H14_16' | 'H16_18'
export type StatutVisite = 'EN_ATTENTE' | 'CONFIRMEE' | 'REPORTEE' | 'REFUSEE'
export type DemandeVisite = { logementId: string; date: string; creneau: Creneau }
export type Visite = {
  id: string
  logementId: string
  titreLogement: string
  date: string
  creneau: Creneau
  statut: StatutVisite
  dateReportee?: string | null
  creneauReporte?: Creneau | null
}
export type StatutDossier = 'DEPOSE' | 'PIECES_DEMANDEES' | 'ACCEPTE' | 'REFUSE' | 'BAIL_PREPARE'
export type DemandeDossier = {
  logementId: string
  contactEtudiant: string
  dateEntreeSouhaitee: string
  message?: string
}
export type Dossier = {
  id: string
  logementId: string
  titreLogement: string
  statut: StatutDossier
  etape: number
  motifDecision?: string | null
  dateEntreeSouhaitee?: string
  deposeLe: string
}
export type StatutReservation = 'EN_ATTENTE_PAIEMENT' | 'CONFIRMEE' | 'ANNULEE' | 'EXPIREE' | 'CONVERTIE_EN_BAIL'
export type Reservation = {
  id: string
  logementId: string
  titreLogement: string
  cautionFcfa: number
  statut: StatutReservation
  paiementId?: string | null
  expireLe?: string | null
  creeLe: string
}
export type StatutBail = 'BROUILLON' | 'EN_ATTENTE_SIGNATURES' | 'SIGNE' | 'ACTIF' | 'EN_RETARD' | 'TERMINE' | 'RESILIE'
export type Bail = {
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
export type EtatDesLieux = {
  id: string
  bailId: string
  nature: 'ENTREE' | 'SORTIE'
  observations?: string | null
  degradationsFcfa: number
  realiseLe: string
  photos: string[]
}

// --- maintenance-service ---
export type TypeIncident = 'PLOMBERIE' | 'ELECTRICITE' | 'SECURITE' | 'AUTRE'
export type StatutIncident = 'RECU' | 'PLANIFIE' | 'RESOLU' | 'CONFIRME' | 'ROUVERT'
export type Incident = {
  id: string
  bailId: string
  logementId: string
  type: TypeIncident
  description: string
  statut: StatutIncident
  avecPhoto: boolean
  reponseBailleur?: string | null
  dateIntervention?: string | null
  dateSignalement: string
  dateResolution?: string | null
  dateConfirmation?: string | null
  delaiTraitementMinutes?: number | null
  historique: { statut: StatutIncident; date: string; commentaire?: string }[]
}
export type PhotoLocale = { uri: string; nom: string; typeMime: string }
/** Le bail et le bailleur sont lus par maintenance-service ; le client ne les envoie pas. */
export type DemandeIncident = { type: TypeIncident; description: string; photo?: PhotoLocale }

// --- cite-service ---
export type NiveauEtude = 'LICENCE_1' | 'LICENCE_2' | 'LICENCE_3' | 'MASTER' | 'DOCTORAT'
export type SituationSociale = 'AUCUNE_DIFFICULTE' | 'DIFFICULTE_MODEREE' | 'GRANDE_DIFFICULTE'
export type EtatSession = 'FERMEE' | 'OUVERTE' | 'CLOTUREE' | 'LISTE_VALIDEE'
export type EtatCandidature = 'A_COMPLETER' | 'DEPOSEE' | 'EN_ETUDE' | 'ATTRIBUEE' | 'REJETEE' | 'LISTE_ATTENTE' | 'DESISTEE'
export type Criteres = {
  poidsInscriptionActive?: number
  poidsEloignement?: number
  poidsSituationSociale?: number
  plafondEloignementKm?: number
  publiesLe?: string
}
export type SessionCite = {
  id: string
  residence: string
  anneeAcademique: string
  chambresDisponibles: number
  cautionFcfa?: number
  etat: EtatSession
  criteres?: Criteres
  ouverteLe?: string | null
  clotureeLe?: string | null
}
export type CreationCandidature = {
  matricule: string
  niveau: NiveauEtude
  inscriptionActive: boolean
  eloignementKm: number
  situationSociale: SituationSociale
}
export type Candidature = CreationCandidature & {
  id: string
  sessionId: string
  nombrePieces: number
  etat: EtatCandidature
  deposeeLe?: string | null
  rangIndicatif?: number | null
  nombreCandidats?: number | null
  chambre?: string | null
  dateLimiteAcceptation?: string | null
  accepteeLe?: string | null
  motifRejet?: string | null
}

// --- notification-service ---
export type TypeNotification =
  | 'COMPTE'
  | 'INSCRIPTION'
  | 'PAIEMENT'
  | 'VISITE'
  | 'DOSSIER'
  | 'RESERVATION'
  | 'BAIL'
  | 'LOYER'
  | 'RETRAIT'
  | 'INCIDENT'
  | 'CITE'
  | 'ALERTE'
export type Canal = 'SMS' | 'EMAIL' | 'PUSH'
/** EF-24 : alerte sur les nouvelles annonces ; au moins un critère ; loyer en FCFA par mois. */
export type DemandeAlerte = { campus?: string; type?: TypeLogement; loyerMaxFcfa?: number }
export type Alerte = { id: string; campus: string | null; type: TypeLogement | null; loyerMaxFcfa: number | null; creeLe: string }
export type Notification = { id: string; type: TypeNotification; titre: string; message: string; date: string; lue: boolean }
/** Un type absent garde tous ses canaux ; une liste vide les coupe. */
export type PreferencesNotifications = { preferences: { type: TypeNotification; canaux: Canal[] }[] }

/** Résultat du téléchargement d'un PDF (bail, quittance). */
export type ResultatPdf = { etat: 'pret'; uri: string } | { etat: 'en-cours'; reessayerDansS: number }
