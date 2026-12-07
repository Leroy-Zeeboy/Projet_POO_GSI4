import type {
  ActeEtatCivil,
  ActeType,
  Declaration,
  MairieTenant,
  UserRole,
} from '../types/etatCivil';
import {
  generateNationalActNumber,
  generateNipu,
  generateSha256Signature,
} from './mockBackend';


export const GATEWAY_CONFIG = {
  baseUrl: import.meta.env.VITE_API_GATEWAY_URL || 'http://localhost:8080/api/v1',
  keycloakUrl: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8180/realms/etatcivil-plus',
};

export const AUTH_ENDPOINTS = {
  setupSuperAdmin: `${GATEWAY_CONFIG.baseUrl}/auth/super-admin/setup`,
  registerMaire: `${GATEWAY_CONFIG.baseUrl}/auth/maire/register`,
  login: `${GATEWAY_CONFIG.baseUrl}/auth/login`,
  forgotPassword: `${GATEWAY_CONFIG.baseUrl}/auth/forgot-password`,
  createMairie: `${GATEWAY_CONFIG.baseUrl}/admin/mairies`,
  createMairieAgent: `${GATEWAY_CONFIG.baseUrl}/maire/agents`,
};

export function formatFcfa(amount: number): string {
  return `${new Intl.NumberFormat('fr-FR').format(amount)} FCFA`;
}

export function getDeclarationStatutLabel(statut: Declaration['statut']): string {
  const map: Record<Declaration['statut'], string> = {
    HORS_LIGNE: 'Brouillon hors ligne',
    SOUMISE: 'Soumise',
    EN_CONTROLE: 'En contrôle',
    COMPLEMENT_REQUIS: 'Complément demandé',
    ACTE_PREPARE: 'Acte préparé (Chef de bureau)',
    VALIDEE: 'Prête pour signature',
    SIGNEE: 'Signée & transmise BUNEC',
    REJETEE: 'Rejetée',
  };
  return map[statut];
}

export function getActeTypeLabel(type: ActeType): string {
  const map: Record<ActeType, string> = {
    NAISSANCE: 'Naissance',
    MARIAGE: 'Mariage',
    DECES: 'Décès',
  };
  return map[type];
}

export function getRoleLabel(role: UserRole): string {
  const map: Record<UserRole, string> = {
    SUPER_ADMIN: 'Superviseur national (BUNEC)',
    MAIRE: 'Administrateur · Maire',
    CONSEIL: 'Conseil municipal',
    CHEF_BUREAU: 'Chef de bureau d’état civil',
    OFFICIER: 'Officier d’état civil',
    SECRETAIRE: 'Secrétaire d’état civil',
    PRO_SANTE: 'Professionnel de santé',
    AGENT_NUMERISATION: 'Agent de numérisation',
    AGENT_GUICHET: 'Agent de guichet',
    DECLARANT: 'Déclarant / Citoyen',
  };
  return map[role];
}

// --- Couche d'accès API : signature d'un acte (acte-service) ---
// Tant que acte-service n'est pas déployé, on simule le calcul ici.
// Pour brancher le vrai backend : VITE_USE_MOCK_BACKEND=false dans .env
export const USE_MOCK_BACKEND = import.meta.env.VITE_USE_MOCK_BACKEND !== 'false';

export interface SignActeInput {
  declaration: Declaration;
  mairie: MairieTenant;
  rang: number;
  officierId: string;
  officierNom: string;
  secretaireCoSignataireNom: string;
  certificatId: string;
  registreCode: string;
}

export async function signActe(input: SignActeInput): Promise<ActeEtatCivil> {
  if (!USE_MOCK_BACKEND) {
    const response = await fetch(
      `${GATEWAY_CONFIG.baseUrl}/actes/${input.declaration.id}/signer`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(input),
      }
    );
    if (!response.ok) throw new Error(`Échec de la signature (${response.status})`);
    return response.json();
  }

  const { declaration: dec, mairie, rang, certificatId } = input;
  const today = new Date().toISOString().slice(0, 10);

  const numeroNational = generateNationalActNumber(dec.regionNom, mairie.codeMairie, dec.type, rang);
  const nipu = generateNipu(dec.dateEvenement, dec.citoyenPrincipal.sexe, rang);
  const digest = generateSha256Signature(
    `${numeroNational}|${nipu}|${dec.citoyenPrincipal.nom}|${dec.dateEvenement}|${certificatId}`
  );

  return {
    id: `act-${Date.now()}`,
    mairieId: mairie.id,
    mairieNom: mairie.nom,
    communeNom: mairie.communeNom,
    regionNom: mairie.regionNom,
    numeroNational,
    nipu,
    registreCode: input.registreCode,
    transmisBunec: true,
    dateTransmissionBunec: today,
    type: dec.type,
    statut: 'ACTIF',
    dateEvenement: dec.dateEvenement,
    dateEtablissement: today,
    titulaireNom: dec.citoyenPrincipal.nom,
    titulairePrenom: dec.citoyenPrincipal.prenom,
    sexe: dec.citoyenPrincipal.sexe,
    lieuEvenement: dec.citoyenPrincipal.lieuEvenement,
    nomPere: dec.citoyenPrincipal.nomPere,
    nomMere: dec.citoyenPrincipal.nomMere,
    conjointNom: dec.citoyenPrincipal.conjointNom,
    regimeMatrimonial: dec.citoyenPrincipal.regimeMatrimonial,
    qrPayload: `ETATCIVIL+|${numeroNational}|${dec.type}|${today}|${digest.slice(0, 12)}`,
    signature: {
      officierId: input.officierId,
      officierNom: input.officierNom,
      coSignataireSecretaire: input.secretaireCoSignataireNom,
      certificatId,
      empreinteSha256: digest,
      horodatage: new Date().toISOString(),
      algorithme: 'RSA-SHA256-X509',
    },
    mentionsMarginal: [],
  };
}
