export type UserRole =
  | 'SUPER_ADMIN'
  | 'MAIRE'
  | 'CONSEIL'
  | 'CHEF_BUREAU'
  | 'OFFICIER'
  | 'SECRETAIRE'
  | 'PRO_SANTE'
  | 'AGENT_NUMERISATION'
  | 'AGENT_GUICHET'
  | 'DECLARANT';

export type ActeType = 'NAISSANCE' | 'MARIAGE' | 'DECES';

export type DeclarationStatus =
  | 'HORS_LIGNE'
  | 'SOUMISE'
  | 'EN_CONTROLE'
  | 'COMPLEMENT_REQUIS'
  | 'ACTE_PREPARE'
  | 'VALIDEE'
  | 'SIGNEE'
  | 'REJETEE';

export type ActeStatus = 'ACTIF' | 'RECONSTITUE' | 'REVOQUE';

export type MentionType =
  | 'MARIAGE'
  | 'DIVORCE'
  | 'DECES'
  | 'RECONNAISSANCE'
  | 'RECTIFICATION';

export type PaymentOperator = 'MTN_MOMO' | 'ORANGE_MONEY';

export type DeliveryMode = 'PDF_EN_LIGNE' | 'RETRAIT_GUICHET';

export type CopyRequestStatus =
  | 'EN_ATTENTE_PAIEMENT'
  | 'PAYEE'
  | 'PRETE_GUICHET'
  | 'DELIVREE';

export type VerificationVerdict = 'AUTHENTIQUE' | 'REVOQUE' | 'INCONNU';

export interface MonthlyMairieMetric {
  mois: string;
  naissances: number;
  mariages: number;
  deces: number;
  delaiMoyenJours: number;
  tauxTardifPct: number;
}

export interface MairieTenant {
  id: string;
  codeMairie: string;
  nom: string;
  communeNom: string;
  regionNom: string;
  typeCentre: 'PRINCIPAL' | 'SECONDAIRE';
  maireNom: string;
  maireEmail: string;
  maireTelephone: string;
  identifiantConnexion: string;
  codeAcces: string;
  maireInscrit?: boolean;
  dateEnregistrement: string;
  dernierRenvoiCode?: string;
  statut: 'ACTIVE' | 'SUSPENDUE';
  objectifNumerisation: number;
  actesNumerisesBase: number;
  historiqueMensuel: MonthlyMairieMetric[];
}

export interface UtilisateurSysteme {
  id: string;
  mairieId: string | null; // null uniquement pour SUPER_ADMIN
  mairieNom: string;
  nomComplet: string;
  matricule: string;
  identifiant: string;
  codeAcces: string;
  role: UserRole;
  espaceNom?: string;
  email: string;
  telephone: string;
  certificatX509?: string;
  avatarUrl?: string;
  actif: boolean;
  creePar: string;
  dateCreation: string;
}

export interface FormationSanitaire {
  id: string;
  mairieId: string;
  communeNom: string;
  nom: string;
  type: 'HOPITAL_CENTRAL' | 'HOPITAL_REGIONAL' | 'CMA' | 'CLINIQUE';
  actif: boolean;
}

export interface RegistreCommunal {
  id: string;
  codeRegistre: string;
  mairieId: string;
  mairieNom: string;
  regionNom: string;
  typeActe: ActeType;
  annee: string;
  plageFolios: string;
  actesInscrits: number;
  capaciteMax: number;
  statut: 'OUVERT' | 'CLOTURE' | 'VERIFIE_BUNEC';
  dateAffectation: string;
  dernierControleBunec?: string;
  observationsBunec?: string;
}

export type PermissionCode =
  | 'DECLARER_NAISSANCE'
  | 'DECLARER_MARIAGE_DECES'
  | 'INSTRUIRE_DOSSIER'
  | 'VALIDER_ACTE_PREPARE'
  | 'SIGNER_ACTE'
  | 'MENTION_REVOCATION'
  | 'NUMERISER_ARCHIVES'
  | 'DELIVRER_GUICHET'
  | 'GERER_REFERENTIEL'
  | 'CONSULTER_AUDIT';

export type RolePermissionsMap = Record<UserRole, PermissionCode[]>;

export interface Citoyen {
  id: string;
  niu?: string;
  nom: string;
  prenom: string;
  sexe: 'M' | 'F';
  dateNaissance: string;
  lieuNaissance: string;
  nomPere: string;
  nomMere: string;
  telephone?: string;
  email?: string;
}

export interface PieceJointe {
  id: string;
  nom: string;
  type: string;
  tailleKo: number;
}

export interface Declaration {
  id: string;
  mairieId: string;
  mairieNom: string;
  regionNom: string;
  reference: string;
  type: ActeType;
  source: 'FORMATION_SANITAIRE_MOBILE' | 'GUICHET_MAIRIE' | 'SAISIE_MAIRE' | 'PORTAIL_DECLARANT';
  formationSanitaireNom?: string;
  statut: DeclarationStatus;
  dateEvenement: string;
  dateDeclaration: string;
  delaiLegalJours: number;
  citoyenPrincipal: {
    nom: string;
    prenom: string;
    sexe: 'M' | 'F';
    lieuEvenement: string;
    nomPere: string;
    nomMere: string;
    professionPere?: string;
    professionMere?: string;
    conjointNom?: string;
    regimeMatrimonial?: string;
    causeDeces?: string;
  };
  declarantNom: string;
  declarantQualite: string;
  declarantTelephone: string;
  piecesJointes: PieceJointe[];
  notesSecretaire?: string;
  complementMotif?: string;
  valideChefBureauNom?: string;
  dateValidationChefBureau?: string;
  horsLigne?: boolean;
  motifRejet?: string;
  doublonDetecte?: {
    citoyenId: string;
    scoreSimilarite: number;
    resume: string;
  };
  acteIdGenere?: string;
}

export interface MentionMarginale {
  id: string;
  type: MentionType;
  dateMention: string;
  contenu: string;
  officierNom: string;
  referenceDocument: string;
}

export interface SignatureElectronique {
  officierId: string;
  officierNom: string;
  coSignataireSecretaire?: string;
  certificatId: string;
  empreinteSha256: string;
  horodatage: string;
  algorithme: 'RSA-SHA256-X509';
}

export interface ActeEtatCivil {
  id: string;
  mairieId: string;
  mairieNom: string;
  communeNom: string;
  regionNom: string;
  numeroNational: string;
  nipu?: string;
  registreCode?: string;
  transmisBunec?: boolean;
  dateTransmissionBunec?: string;
  type: ActeType;
  statut: ActeStatus;
  dateEvenement: string;
  dateEtablissement: string;
  titulaireNom: string;
  titulairePrenom: string;
  sexe: 'M' | 'F';
  lieuEvenement: string;
  nomPere: string;
  nomMere: string;
  conjointNom?: string;
  regimeMatrimonial?: string;
  tomeRegistre?: string;
  folioRegistre?: string;
  anneeRegistre?: string;
  imageArchiveUrl?: string;
  qrPayload: string;
  signature: SignatureElectronique;
  mentionsMarginal: MentionMarginale[];
  motifRevocation?: string;
  dateRevocation?: string;
}

export interface DemandeCopie {
  id: string;
  mairieId: string;
  reference: string;
  numeroActe: string;
  typeDocument: 'COPIE_INTEGRALE' | 'EXTRAIT';
  modeDelivrance: DeliveryMode;
  demandeurNom: string;
  demandeurTelephone: string;
  demandeurEmail: string;
  montantFcfa: number;
  operateur?: PaymentOperator;
  referencePaiement?: string;
  statut: CopyRequestStatus;
  dateDemande: string;
  centreRetraitNom: string;
}

export interface NotificationLog {
  id: string;
  mairieId?: string;
  canal: 'SMS' | 'EMAIL';
  destinataire: string;
  sujet: string;
  message: string;
  horodatage: string;
  statut: 'ENVOYEE' | 'EN_FILE_RABBITMQ';
}

export interface AuditEntry {
  id: string;
  mairieId: string | null;
  regionNom?: string;
  typeActe?: ActeType;
  horodatage: string;
  acteurNom: string;
  acteurRole: UserRole | 'PUBLIC_VERIFICATION' | 'CITOYEN';
  action:
    | 'ENREGISTREMENT_MAIRIE'
    | 'RENVOI_IDENTIFIANTS_MAIRIE'
    | 'CREATION_AGENT_MAIRIE'
    | 'CREATION_DECLARATION'
    | 'SYNC_HORS_LIGNE'
    | 'CONTROLE_SECRETAIRE'
    | 'DEMANDE_COMPLEMENT'
    | 'VALIDATION_CHEF_BUREAU'
    | 'SIGNATURE_ACTE_X509'
    | 'REJET_DECLARATION'
    | 'AJOUT_MENTION_MARGINALE'
    | 'RECONSTITUTION_ARCHIVE'
    | 'REVOCATION_ACTE'
    | 'PAIEMENT_MOBILE_MONEY'
    | 'DELIVRANCE_GUICHET'
    | 'VERIFICATION_QR'
    | 'CONSULTATION_ACTE'
    | 'DELIBERATION_CONSEIL'
    | 'ENVOI_MESSAGE_MAIRIE'
    | 'AFFECTATION_REGISTRE'
    | 'CONTROLE_BUNEC'
    | 'GESTION_DROITS_ROLES';
  ressource: string;
  details: string;
  serviceSource: string;
}

export interface MairieMessage {
  id: string;
  fromMairieId: string;
  fromMairieNom: string;
  fromAuteurNom: string;
  toMairieId: string;
  toMairieNom: string;
  contenu: string;
  horodatage: string;
}

export interface DeliberationConseil {
  id: string;
  mairieId: string;
  reference: string;
  objet: string;
  categorie: 'NUMERISATION' | 'BUDGET_ETAT_CIVIL' | 'ORGANISATION_GUICHET' | 'CONTROLE_REGISTRE';
  decision: string;
  rapporteurNom: string;
  dateSeance: string;
  statut: 'ADOPTEE' | 'EN_EXAMEN';
  voixPour: number;
  voixTotal: number;
}

export type AppViewMode =
  | 'AUTH_PORTAL'
  | 'PUBLIC_VERIFICATION'
  | 'PUBLIC_CITOYEN'
  | 'INTERFACES_MAP'
  | 'WORKSPACE';

export type NavSection =
  | 'super_mairies'
  | 'super_registres'
  | 'super_stats'
  | 'super_audit'
  | 'maire_espace'
  | 'maire_agents'
  | 'maire_evolution'
  | 'maire_messagerie'
  | 'conseil_espace'
  | 'conseil_deliberations'
  | 'conseil_registres'
  | 'declarations'
  | 'actes'
  | 'numerisation'
  | 'guichet'
  | 'verification'
  | 'interfaces_map';
