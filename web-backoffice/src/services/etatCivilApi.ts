import type {
  ActeEtatCivil,
  ActeType,
  Citoyen,
  Declaration,
  MairieTenant,
  UserRole,
  VerificationVerdict,
} from '../types/etatCivil';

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

export function normalizeText(value: string): string {
  return value
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .trim();
}

export function computeDeadlineInfo(dateEvenement: string, delaiLegalJours: number) {
  const eventDate = new Date(dateEvenement);
  const now = new Date('2026-11-30T12:00:00Z');
  const diffMs = now.getTime() - eventDate.getTime();
  const joursEcoules = Math.max(0, Math.floor(diffMs / (1000 * 60 * 60 * 24)));
  const joursRestants = delaiLegalJours - joursEcoules;

  if (joursRestants < 0) {
    return {
      joursEcoules,
      joursRestants,
      niveau: 'HORS_DELAI' as const,
      label: `Hors délai (+${Math.abs(joursRestants)} j)`,
    };
  }
  if (joursRestants <= 15) {
    return {
      joursEcoules,
      joursRestants,
      niveau: 'URGENT' as const,
      label: `Urgent (J-${joursRestants})`,
    };
  }
  return {
    joursEcoules,
    joursRestants,
    niveau: 'NOMINAL' as const,
    label: `${joursRestants} j restants`,
  };
}

export function detectDuplicateCitizen(
  nom: string,
  prenom: string,
  nomMere: string,
  citoyens: Citoyen[],
  actes: ActeEtatCivil[]
): { scoreSimilarite: number; resume: string; citoyenId: string } | null {
  const targetNom = normalizeText(nom);
  const targetPrenom = normalizeText(prenom);
  const targetMere = normalizeText(nomMere);

  if (!targetNom || targetNom.length < 2) return null;

  for (const c of citoyens) {
    const nomMatch = normalizeText(c.nom) === targetNom;
    const prenomMatch =
      targetPrenom.length > 1 &&
      (normalizeText(c.prenom).includes(targetPrenom) ||
        targetPrenom.includes(normalizeText(c.prenom)));
    const mereMatch =
      targetMere.length > 2 &&
      (normalizeText(c.nomMere).includes(targetMere) ||
        targetMere.includes(normalizeText(c.nomMere)));

    if (nomMatch && (prenomMatch || mereMatch)) {
      const score = nomMatch && prenomMatch && mereMatch ? 96 : nomMatch && prenomMatch ? 88 : 76;
      return {
        citoyenId: c.id,
        scoreSimilarite: score,
        resume: `Correspondance à ${score} % avec ${c.nom} ${c.prenom} (né(e) le ${c.dateNaissance}, mère : ${c.nomMere}).`,
      };
    }
  }

  for (const a of actes) {
    const nomMatch = normalizeText(a.titulaireNom) === targetNom;
    const prenomMatch =
      targetPrenom.length > 1 && normalizeText(a.titulairePrenom).includes(targetPrenom);
    if (nomMatch && prenomMatch) {
      return {
        citoyenId: a.id,
        scoreSimilarite: 91,
        resume: `Acte existant détecté (${a.numeroNational}) pour ${a.titulaireNom} ${a.titulairePrenom}.`,
      };
    }
  }

  return null;
}

export function generateNationalActNumber(
  regionNom: string,
  codeMairie: string,
  type: ActeType,
  existingCount: number
): string {
  const regionMap: Record<string, string> = {
    Centre: 'CE',
    Littoral: 'LT',
    Ouest: 'OU',
    Nord: 'NO',
    'Extrême-Nord': 'EN',
    'Sud-Ouest': 'SO',
    'Nord-Ouest': 'NW',
    Adamaoua: 'AD',
    Est: 'ES',
    Sud: 'SU',
  };
  const regCode = regionMap[regionNom] || 'CM';
  const shortCentre = codeMairie.split('-').pop() || 'CTR1';
  const year = 2026;
  const typeLetter = type === 'NAISSANCE' ? 'N' : type === 'MARIAGE' ? 'M' : 'D';
  const seq = String(4820 + existingCount).padStart(6, '0');
  return `CM-${regCode}-${shortCentre}-${year}-${typeLetter}-${seq}`;
}

export function generateNipu(
  dateEvenement: string,
  sexe: 'M' | 'F',
  existingCount: number
): string {
  const cleanYear = (dateEvenement || '2026-01-01').replace(/-/g, '').slice(0, 8);
  const sexeDigit = sexe === 'M' ? '1' : '2';
  const seq = String(310 + existingCount).padStart(5, '0');
  return `NIPU-${sexeDigit}-${cleanYear}-${seq}`;
}

export function generateSha256Signature(seed: string): string {
  let h1 = 0xdeadbeef;
  let h2 = 0x41c6ce57;
  for (let i = 0; i < seed.length; i++) {
    const ch = seed.charCodeAt(i);
    h1 = Math.imul(h1 ^ ch, 2654435761);
    h2 = Math.imul(h2 ^ ch, 1597334677);
  }
  const part = (n: number) => (n >>> 0).toString(16).padStart(8, '0');
  return (
    part(h1) +
    part(h2) +
    part(h1 ^ 0x9e3779b9) +
    part(h2 ^ 0x85ebca6b) +
    part(h1 + h2) +
    part(h1 * 3 + 7) +
    part(h2 * 5 + 11) +
    part((h1 ^ h2) >>> 0)
  );
}

export function generateTemporaryCode(prefix: string): string {
  const digits = Math.floor(1000 + Math.random() * 9000);
  return `${prefix}-${digits}`;
}

export function verifyPublicAct(
  query: string,
  actes: ActeEtatCivil[]
): {
  verdict: VerificationVerdict;
  actePublic?: {
    numeroNational: string;
    type: ActeType;
    centreNom: string;
    regionNom: string;
    dateEtablissement: string;
    statut: ActeEtatCivil['statut'];
    algorithme: string;
    empreintePartielle: string;
    motifRevocation?: string;
    dateRevocation?: string;
  };
} {
  const cleaned = query.trim();
  const extractedNumero = cleaned.startsWith('ETATCIVIL+|')
    ? cleaned.split('|')[1]?.trim() || ''
    : cleaned;

  const found = actes.find(
    (a) => a.numeroNational.toUpperCase() === extractedNumero.toUpperCase()
  );

  if (!found) {
    return { verdict: 'INCONNU' };
  }

  return {
    verdict: found.statut === 'REVOQUE' ? 'REVOQUE' : 'AUTHENTIQUE',
    actePublic: {
      numeroNational: found.numeroNational,
      type: found.type,
      centreNom: found.mairieNom,
      regionNom: found.regionNom,
      dateEtablissement: found.dateEtablissement,
      statut: found.statut,
      algorithme: found.signature.algorithme,
      empreintePartielle: `${found.signature.empreinteSha256.slice(0, 16)}…${found.signature.empreinteSha256.slice(-8)}`,
      motifRevocation: found.motifRevocation,
      dateRevocation: found.dateRevocation,
    },
  };
}

export function computeMairieEvolution(mairie: MairieTenant, liveActesCount: number) {
  const hist = mairie.historiqueMensuel;
  const last = hist[hist.length - 1] || {
    naissances: 0,
    mariages: 0,
    deces: 0,
    delaiMoyenJours: 4.0,
    tauxTardifPct: 8.0,
  };
  const prev = hist[hist.length - 2] || last;

  const lastTotal = last.naissances + liveActesCount;
  const prevTotal = Math.max(1, prev.naissances);
  const evolutionNaissancesPct = Number(
    (((lastTotal - prevTotal) / prevTotal) * 100).toFixed(1)
  );
  const evolutionDelaiJours = Number((last.delaiMoyenJours - prev.delaiMoyenJours).toFixed(1));
  const evolutionTardifPts = Number((last.tauxTardifPct - prev.tauxTardifPct).toFixed(1));
  const numerisationPct = Math.min(
    100,
    Math.round(((mairie.actesNumerisesBase + liveActesCount) / mairie.objectifNumerisation) * 100)
  );

  return {
    evolutionNaissancesPct,
    evolutionDelaiJours,
    evolutionTardifPts,
    numerisationPct,
    delaiMoyenActuel: last.delaiMoyenJours,
    tauxTardifActuel: last.tauxTardifPct,
    totalMoisCourant: lastTotal + last.mariages + last.deces,
  };
}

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
