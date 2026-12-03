// VoyageCam Type Definitions

export interface User {
  id: string
  email: string
  firstName: string
  lastName: string
  phone?: string
  roles: UserRole[]
  agenceId?: string
  avatar?: string
  createdAt: string
  updatedAt: string
}

export type UserRole =
  | 'VOYAGEUR'
  | 'GUICHETIER'
  | 'CONTROLEUR'
  | 'CHAUFFEUR'
  | 'ADMIN_AGENCE'
  | 'SUPER_ADMIN'

export interface AuthTokens {
  accessToken: string
  refreshToken: string
  idToken: string
  expiresIn: number
  tokenType: string
}

export interface KeycloakUserInfo {
  sub: string
  email: string
  email_verified: boolean
  preferred_username: string
  given_name: string
  family_name: string
  phone_number?: string
  realm_access: {
    roles: string[]
  }
  resource_access: {
    [clientId: string]: {
      roles: string[]
    }
  }
}

// API Types
export interface Gare {
  id: string
  nom: string
  ville: string
  adresse: string
  coordonnees: {
    lat: number
    lng: number
  }
  active: boolean
}

export interface Ligne {
  id: string
  code: string
  nom: string
  gareDepartId: string
  gareArriveeId: string
  distance: number
  duree: number
  tarifVip: number
  tarifClassique: number
  active: boolean
  gareDepart?: Gare
  gareArrivee?: Gare
}

export interface Bus {
  id: string
  immatriculation: string
  nombreSieges: number
  classe: 'VIP' | 'CLASSIQUE'
  agenceId: string
  actif: boolean
  dateAchat: string
}

export interface Depart {
  id: string
  ligneId: string
  busId: string
  dateDepart: string
  heureDepart: string
  statut: DepartStatut
  siegesDisponibles: number
  siegesTotal: number
  ligne?: Ligne
  bus?: Bus
  horaireId?: string
  createdAt?: string
}

export type DepartStatut = 'PLANIFIE' | 'EN_COURS' | 'TERMINE' | 'ANNULE' | 'RETARDE'

export interface Siege {
  id: string
  departId: string
  numero: number
  classe: 'VIP' | 'CLASSIQUE'
  statut: SiegeStatut
  prix: number
  bloqueJusqua?: string // ISO date string for when the block expires
}

export type SiegeStatut = 'LIBRE' | 'BLOQUE' | 'OCCUPE'

export interface Reservation {
  id: string
  reference: string
  departId: string
  siegeIds: string[]
  passager: Passager
  montant: number
  statut: ReservationStatut
  dateCreation: string
  dateConfirmation?: string
  paiement?: Paiement
  depart?: Depart
  sieges?: Siege[]
}

export type ReservationStatut = 'EN_ATTENTE' | 'CONFIRMEE' | 'ANNULEE' | 'EXPIREE' | 'REMBOURSEE'

export interface Passager {
  nom: string
  prenom: string
  cni: string
  email?: string
  telephone?: string
}

export interface Paiement {
  id: string
  reservationId: string
  montant: number
  methode: PaiementMethode
  reference: string
  statut: PaiementStatut
  datePaiement: string
  details?: Record<string, unknown>
}

export type PaiementMethode = 'MTN_MOMO' | 'ORANGE_MONEY' | 'ESPECES' | 'CARTE'
export type PaiementStatut = 'EN_ATTENTE' | 'REUSSI' | 'ECHOUE' | 'REMBOURSE' | 'EN_COURS'

export interface Billet {
  id: string
  reservationId: string
  qrCode: string
  codeBarre: string
  statut: BilletStatut
  dateGeneration: string
  dateValidation?: string
  validePar?: string
}

export type BilletStatut = 'VALIDE' | 'UTILISE' | 'ANNULE' | 'EXPIRE' | 'EMIS'

export interface Colis {
  id: string
  reference: string
  expediteur: Passager
  destinataire: Passager
  departId: string
  poids: number
  dimensions: { longueur: number; largeur: number; hauteur: number }
  type: ColisType
  statut: ColisStatut
  montant: number
  dateCreation: string
  dateLivraison?: string
}

export type ColisType = 'STANDARD' | 'EXPRESS' | 'FRAGILE' | 'VOLUMINEUX'
export type ColisStatut = 'EN_ATTENTE' | 'EN_COURS' | 'LIVRE' | 'ANNULE' | 'PERDU'

export interface ScanControle {
  id: string
  billetId: string
  controleurId: string
  departId: string
  resultat: ScanResultat
  dateScan: string
  gps?: { lat: number; lng: number }
  horsLigne: boolean
  synchronise: boolean
}

export type ScanResultat = 'VALIDE' | 'INVALIDE' | 'DEJA_UTILISE' | 'EXPIRE' | 'NON_TROUVE'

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

export interface SiegeManifeste {
  numero: number
  classe: 'VIP' | 'CLASSIQUE'
  passager?: { nom: string; prenom: string; cni: string }
  statut: 'LIBRE' | 'OCCUPE'
}

// Store Types
export interface AuthState {
  user: User | null
  tokens: AuthTokens | null
  isAuthenticated: boolean
  isLoading: boolean
  error: string | null
}

export interface ReservationState {
  currentDepart: Depart | null
  selectedSieges: Siege[]
  currentReservation: Reservation | null
  currentPaiement: Paiement | null
  currentBillet: Billet | null
  mesBillets: Billet[]
  isLoading: boolean
  error: string | null
}

export interface TrajetState {
  gares: Gare[]
  lignes: Ligne[]
  departs: Depart[]
  sieges: Siege[]
  searchParams: SearchParams | null
  isLoading: boolean
  error: string | null
}

export interface SearchParams {
  gareDepartId: string
  gareArriveeId: string
  dateDepart: string
  nombrePassagers: number
  classe?: 'VIP' | 'CLASSIQUE'
}

export interface PaiementState {
  currentPaiement: Paiement | null
  paiementMethods: PaiementMethod[]
  isLoading: boolean
  error: string | null
}

export interface PaiementMethod {
  id: string
  type: PaiementMethode
  label: string
  icone: string
  actif: boolean
  frais: number
}

export interface ControleurState {
  scans: ScanControle[]
  pendingSync: ScanControle[]
  manifeste: Manifeste | null
  isScanning: boolean
  isSyncing: boolean
  error: string | null
}

// API Response Types
export interface ApiResponse<T> {
  data: T
  meta?: {
    page: number
    limit: number
    total: number
    totalPages: number
  }
  links?: {
    first: string
    last: string
    prev: string | null
    next: string | null
  }
}

export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
  numberOfElements: number
}

export interface ApiError {
  statusCode: number
  message: string
  error: string
  timestamp: string
  path: string
  code: string
}

// UI Component Types
export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger'
export type ButtonSize = 'sm' | 'md' | 'lg'
export type BadgeVariant = 'default' | 'success' | 'info' | 'warning' | 'danger' | 'gray'
export type InputType = 'text' | 'email' | 'password' | 'number' | 'tel' | 'date' | 'search'
export type SelectOption = { value: string; label: string }
export type ModalSize = 'sm' | 'md' | 'lg' | 'xl' | 'full'

// Toast Types
export interface Toast {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  message?: string
  duration?: number
  dismissible?: boolean
}

// Form Validation
export interface ValidationError {
  field: string
  message: string
}

export interface FormState<T> {
  values: T
  errors: ValidationError[]
  touched: Record<keyof T, boolean>
  isSubmitting: boolean
  isValid: boolean
}