export type UserRole =
  | 'VOYAGEUR'
  | 'GUICHETIER'
  | 'CONTROLEUR'
  | 'CHAUFFEUR'
  | 'ADMIN_AGENCE'
  | 'SUPER_ADMIN'

export type StatutReservation =
  | 'EN_ATTENTE_PAIEMENT'
  | 'CONFIRMEE'
  | 'EXPIREE'
  | 'ANNULEE'

export type StatutBillet =
  | 'EMIS'
  | 'EMBARQUE'
  | 'ANNULE'
  | 'REPORTE'

export type StatutPaiement =
  | 'INITIE'
  | 'REUSSI'
  | 'ECHOUE'
  | 'REMBOURSE'

export type ModePaiement =
  | 'MTN_MOMO'
  | 'ORANGE_MONEY'
  | 'ESPECES'

export type StatutColis =
  | 'DEPOSE'
  | 'CHARGE'
  | 'ARRIVE'
  | 'REMIS'
  | 'EN_SOUFFRANCE'

export type ClasseBus = 'VIP' | 'CLASSIQUE'

export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export interface ApiError {
  timestamp: string
  status: number
  code: string
  message: string
  path: string
}

export interface Agence {
  id: string
  nom: string
  code: string
  adresse: string
  telephone: string
  email: string
  active: boolean
  createdAt: string
  updatedAt: string
}

export interface Gare {
  id: string
  nom: string
  ville: string
  adresse: string
  latitude: number
  longitude: number
  agenceId: string
  active: boolean
}

export interface Bus {
  id: string
  immatriculation: string
  nombreSieges: number
  classe: ClasseBus
  agenceId: string
  active: boolean
  createdAt: string
}

export interface Ligne {
  id: string
  code: string
  nom: string
  gareDepartId: string
  gareArriveeId: string
  distanceKm: number
  dureeEstimeeMinutes: number
  active: boolean
}

export interface Horaire {
  id: string
  ligneId: string
  heureDepart: string
  heureArriveeEstimee: string
  jours: number[]
  active: boolean
}

export interface Tarif {
  id: string
  ligneId: string
  classe: ClasseBus
  prixBase: number
  prixEnfant: number
  active: boolean
}

export interface Depart {
  id: string
  ligneId: string
  horaireId: string
  busId: string
  dateDepart: string
  statut: 'PLANIFIE' | 'EN_COURS' | 'TERMINE' | 'ANNULE'
  placesDisponibles: number
  placesTotal: number
  createdAt: string
}

export interface Siege {
  id: string
  departId: string
  numero: number
  statut: 'LIBRE' | 'BLOQUE' | 'OCCUPE'
  version: number
  bloqueJusqua: string | null
  reservationId: string | null
}

export interface Passager {
  id: string
  nom: string
  prenom: string
  email: string
  telephone: string
  cni: string
  dateNaissance: string
  contactUrgenceNom: string
  contactUrgenceTelephone: string
}

export interface Reservation {
  id: string
  departId: string
  siegeId: string
  passagerId: string
  statut: StatutReservation
  montantTotal: number
  dateCreation: string
  dateExpiration: string
  dateConfirmation: string | null
  idempotencyKey: string
}

export interface Billet {
  id: string
  reservationId: string
  departId: string
  siegeNumero: number
  passager: Passager
  qrCode: string
  qrSignature: string
  statut: StatutBillet
  dateEmission: string
  dateEmbarquement: string | null
}

export interface Paiement {
  id: string
  reservationId: string
  montant: number
  mode: ModePaiement
  statut: StatutPaiement
  referenceExterne: string | null
  dateCreation: string
  dateReussite: string | null
  idempotencyKey: string
}

export interface Colis {
  id: string
  expediteurId: string
  destinataireNom: string
  destinataireTelephone: string
  departId: string
  poidsKg: number
  dimensions: { longueur: number; largeur: number; hauteur: number }
  description: string
  tarif: number
  codeRetrait: string
  qrCode: string
  statut: StatutColis
  dateDepot: string
  dateChargement: string | null
  dateArrivee: string | null
  dateRemise: string | null
  agenceDepartId: string
  agenceArriveeId: string
}

export interface Embarquement {
  id: string
  billetId: string
  departId: string
  passagerId: string
  siegeNumero: number
  cni: string
  contactUrgence: string
  scanneAt: string
  horsLigne: boolean
}

export interface Manifeste {
  id: string
  departId: string
  passagers: Embarquement[]
  dateCloture: string | null
  clos: boolean
  hashPrecedent: string | null
  hashActuel: string
}

export interface PositionBus {
  id: string
  busId: string
  departId: string
  latitude: number
  longitude: number
  vitesse: number
  cap: number
  timestamp: string
}

export interface ETA {
  departId: string
  heureEstimeeArrivee: string
  confiance: number
  derniereMaj: string
}

export interface Notification {
  id: string
  telephone: string
  gabarit: string
  variables: Record<string, string>
  statut: 'EN_ATTENTE' | 'ENVOYE' | 'ECHOUE'
  dateCreation: string
  dateEnvoi: string | null
}

export interface SearchDepartsParams {
  gareDepartId: string
  gareArriveeId: string
  dateDepart: string
  page?: number
  size?: number
}

export interface SearchDepartsResult {
  depart: Depart
  ligne: Ligne
  gareDepart: Gare
  gareArrivee: Gare
  bus: Bus
  placesDisponibles: number
  tarifVip: number
  tarifClassique: number
  tarifEnfant: number
}