import { useEffect, useMemo, useState } from 'react';
import { ArrowLeft, ShieldCheck } from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  AppViewMode,
  AuditEntry,
  Citoyen,
  Declaration,
  DeliberationConseil,
  DeliveryMode,
  DemandeCopie,
  FormationSanitaire,
  MairieMessage,
  MairieTenant,
  MentionType,
  NavSection,
  NotificationLog,
  PaymentOperator,
  PermissionCode,
  PieceJointe,
  RegistreCommunal,
  RolePermissionsMap,
  UserRole,
  UtilisateurSysteme,
} from './types/etatCivil';
import { INITIAL_ROLE_PERMISSIONS } from './data/mockRegistryData';
import {
  signActe,
} from './services/etatCivilApi';
import {
  generateNationalActNumber,
  generateNipu,
  generateSha256Signature,
  generateTemporaryCode,
} from './services/mockBackend';
import { AuthPortalView } from './components/AuthPortalView';
import { SidebarLayout } from './components/SidebarLayout';
import { SuperAdminMairiesView } from './components/SuperAdminMairiesView';
import { RegistresBunecView } from './components/RegistresBunecView';
import { SuperStatsView } from './components/SuperStatsView';
import { AdministrationView } from './components/AdministrationView';
import { MaireEspaceView } from './components/MaireEspaceView';
import { ConseilEspaceView } from './components/ConseilEspaceView';
import { DeclarationsView } from './components/DeclarationsView';
import { ActesView } from './components/ActesView';
import { NumerisationView } from './components/NumerisationView';
import { CitoyenGuichetView } from './components/CitoyenGuichetView';
import { VerificationPubliqueView } from './components/VerificationPubliqueView';
import { ActeOfficielModal } from './components/ActeOfficielModal';

const STORAGE_KEY = 'etatcivil_plus_prod_v1';

function nowFormatted(): string {
  return new Date().toISOString().replace('T', ' ').slice(0, 19);
}

function todayIso(): string {
  return new Date().toISOString().slice(0, 10);
}

function getDefaultSectionForRole(role: UserRole): NavSection {
  switch (role) {
    case 'SUPER_ADMIN':
      return 'super_mairies';
    case 'MAIRE':
      return 'maire_espace';
    case 'CONSEIL':
      return 'conseil_espace';
    case 'CHEF_BUREAU':
    case 'OFFICIER':
    case 'SECRETAIRE':
    case 'PRO_SANTE':
    case 'DECLARANT':
      return 'declarations';
    case 'AGENT_NUMERISATION':
      return 'numerisation';
    case 'AGENT_GUICHET':
      return 'guichet';
  }
}

export default function App() {
  const [viewMode, setViewMode] = useState<AppViewMode>('AUTH_PORTAL');
  const [authPortalScreen, setAuthPortalScreen] = useState<'LOGIN' | 'HOME'>('HOME');
  const [activeUserId, setActiveUserId] = useState<string | null>(null);
  const [activeSection, setActiveSection] = useState<NavSection>('super_mairies');

  const [mairies, setMairies] = useState<MairieTenant[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).mairies || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [users, setUsers] = useState<UtilisateurSysteme[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).users || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [formations, setFormations] = useState<FormationSanitaire[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).formations || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [citoyens, setCitoyens] = useState<Citoyen[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).citoyens || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [declarations, setDeclarations] = useState<Declaration[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).declarations || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [actes, setActes] = useState<ActeEtatCivil[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).actes || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [demandes, setDemandes] = useState<DemandeCopie[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).demandes || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [notifications, setNotifications] = useState<NotificationLog[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).notifications || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [auditLogs, setAuditLogs] = useState<AuditEntry[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).auditLogs || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [deliberations, setDeliberations] = useState<DeliberationConseil[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).deliberations || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [mairieMessages, setMairieMessages] = useState<MairieMessage[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).mairieMessages || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [registres, setRegistres] = useState<RegistreCommunal[]>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) return JSON.parse(saved).registres || [];
    } catch {
      // ignore
    }
    return [];
  });

  const [rolePermissions, setRolePermissions] = useState<RolePermissionsMap>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved && JSON.parse(saved).rolePermissions) {
        return { ...INITIAL_ROLE_PERMISSIONS, ...JSON.parse(saved).rolePermissions };
      }
    } catch {
      // ignore
    }
    return INITIAL_ROLE_PERMISSIONS;
  });

  const [openCreateDeclarationModal, setOpenCreateDeclarationModal] = useState(false);
  const [openMaireBirthSignal, setOpenMaireBirthSignal] = useState(0);
  const [openConseilDelibSignal, setOpenConseilDelibSignal] = useState(0);
  const [inspectedDeclarationId, setInspectedDeclarationId] = useState<string | null>(null);
  const [previewActe, setPreviewActe] = useState<ActeEtatCivil | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          mairies,
          users,
          formations,
          citoyens,
          declarations,
          actes,
          demandes,
          notifications,
          auditLogs,
          deliberations,
          mairieMessages,
          registres,
          rolePermissions,
        })
      );
    } catch {
      // ignore
    }
  }, [
    mairies,
    users,
    formations,
    citoyens,
    declarations,
    actes,
    demandes,
    notifications,
    auditLogs,
    deliberations,
    mairieMessages,
    registres,
    rolePermissions,
  ]);

  const activeUser = useMemo(
    () => users.find((u) => u.id === activeUserId) || null,
    [users, activeUserId]
  );

  // Cloisonnement strict par Mairie : si l'utilisateur a un mairieId, il ne voit QUE sa mairie.
  const scopedMairies = useMemo(() => {
    if (!activeUser || activeUser.role === 'SUPER_ADMIN') return mairies;
    return mairies.filter((m) => m.id === activeUser.mairieId);
  }, [mairies, activeUser]);

  const scopedDeclarations = useMemo(() => {
    if (!activeUser || activeUser.role === 'SUPER_ADMIN') return declarations;
    return declarations.filter((d) => d.mairieId === activeUser.mairieId);
  }, [declarations, activeUser]);

  const scopedActes = useMemo(() => {
    if (!activeUser || activeUser.role === 'SUPER_ADMIN') return actes;
    return actes.filter((a) => a.mairieId === activeUser.mairieId);
  }, [actes, activeUser]);

  const scopedDemandes = useMemo(() => {
    if (!activeUser || activeUser.role === 'SUPER_ADMIN') return demandes;
    return demandes.filter((d) => d.mairieId === activeUser.mairieId);
  }, [demandes, activeUser]);

  const scopedNotifications = useMemo(() => {
    if (!activeUser || activeUser.role === 'SUPER_ADMIN') return notifications;
    return notifications.filter((n) => !n.mairieId || n.mairieId === activeUser.mairieId);
  }, [notifications, activeUser]);

  const pendingCount = useMemo(
    () => scopedDeclarations.filter((d) => d.statut !== 'SIGNEE' && d.statut !== 'REJETEE').length,
    [scopedDeclarations]
  );

  const appendAudit = (
    action: AuditEntry['action'],
    ressource: string,
    details: string,
    serviceSource: string,
    override?: {
      nom: string;
      role: AuditEntry['acteurRole'];
      mairieId: string | null;
      regionNom?: string;
      typeActe?: ActeType;
    }
  ) => {
    const targetMairieId = override ? override.mairieId : activeUser?.mairieId || null;
    const resolvedRegion =
      override?.regionNom ||
      mairies.find((m) => m.id === targetMairieId)?.regionNom ||
      undefined;
    const entry: AuditEntry = {
      id: `aud-${Date.now()}-${Math.floor(Math.random() * 1000)}`,
      mairieId: targetMairieId,
      regionNom: resolvedRegion,
      typeActe: override?.typeActe,
      horodatage: nowFormatted(),
      acteurNom: override?.nom || activeUser?.nomComplet || 'Système',
      acteurRole: override?.role || activeUser?.role || 'SUPER_ADMIN',
      action,
      ressource,
      details,
      serviceSource,
    };
    setAuditLogs((prev) => [entry, ...prev]);
  };

  const handleLoginSuccess = (user: UtilisateurSysteme) => {
    setActiveUserId(user.id);
    setActiveSection(getDefaultSectionForRole(user.role));
    setViewMode('WORKSPACE');
  };

  const handleSetupSuperAdmin = (payload: {
    nomComplet: string;
    email: string;
    telephone: string;
    identifiant: string;
    motDePasse: string;
  }): { ok: true; user: UtilisateurSysteme } | { ok: false; error: string } => {
    const cleanId = payload.identifiant.trim().toUpperCase();
    const cleanEmail = payload.email.trim().toLowerCase();
    if (!payload.nomComplet.trim() || !cleanId || !cleanEmail || !payload.motDePasse.trim()) {
      return { ok: false, error: 'Tous les champs obligatoires doivent être renseignés.' };
    }
    if (
      users.some(
        (u) => u.identifiant.toUpperCase() === cleanId || u.email.toLowerCase() === cleanEmail
      )
    ) {
      return { ok: false, error: 'Cet identifiant ou e-mail est déjà utilisé.' };
    }

    const superAdmin: UtilisateurSysteme = {
      id: `usr-super-${Date.now()}`,
      mairieId: null,
      mairieNom: 'BUNEC · Supervision Nationale',
      nomComplet: payload.nomComplet.trim(),
      matricule: cleanId,
      identifiant: cleanId,
      codeAcces: payload.motDePasse.trim(),
      role: 'SUPER_ADMIN',
      email: cleanEmail,
      telephone: payload.telephone.trim(),
      certificatX509: `CM-X509-BUNEC-SA-${String(Date.now()).slice(-4)}`,
      actif: true,
      creePar: 'Initialisation Système',
      dateCreation: todayIso(),
    };

    setUsers((prev) => [...prev, superAdmin]);
    appendAudit(
      'GESTION_DROITS_ROLES',
      cleanId,
      `Compte initial Super Admin (${superAdmin.nomComplet}) créé.`,
      'keycloak-admin-service',
      {
        nom: superAdmin.nomComplet,
        role: 'SUPER_ADMIN',
        mairieId: null,
      }
    );
    return { ok: true, user: superAdmin };
  };

  // Actions SUPER ADMIN : enregistrement d'une mairie et génération du code d'activation Maire
  const handleRegisterMairie = (payload: {
    communeNom: string;
    regionNom: string;
    nom: string;
    typeCentre: 'PRINCIPAL' | 'SECONDAIRE';
    maireNom: string;
    maireEmail: string;
    maireTelephone: string;
  }) => {
    const shortCode =
      payload.communeNom
        .replace(/[^a-zA-Z0-9]/g, '')
        .slice(0, 4)
        .toUpperCase() || 'CTR';
    const regPrefix = payload.regionNom.slice(0, 2).toUpperCase();
    const existingSamePrefix = mairies.filter((m) =>
      m.codeMairie.startsWith(`CM-${regPrefix}-${shortCode}`)
    ).length;
    const codeSuffix = existingSamePrefix > 0 ? String(existingSamePrefix + 1) : '';
    const codeMairie = `CM-${regPrefix}-${shortCode}${codeSuffix}`;
    const identifiant = `MAIRE-${shortCode}${codeSuffix}`;
    const codeAcces = generateTemporaryCode(shortCode);
    const mairieId = `mairie-${Date.now()}`;

    const newMairie: MairieTenant = {
      id: mairieId,
      codeMairie,
      nom: payload.nom,
      communeNom: payload.communeNom,
      regionNom: payload.regionNom,
      typeCentre: payload.typeCentre,
      maireNom: payload.maireNom,
      maireEmail: payload.maireEmail,
      maireTelephone: payload.maireTelephone,
      identifiantConnexion: identifiant,
      codeAcces,
      maireInscrit: false,
      dateEnregistrement: todayIso(),
      statut: 'ACTIVE',
      objectifNumerisation: 600,
      actesNumerisesBase: 0,
      historiqueMensuel: [],
    };

    setMairies((prev) => [newMairie, ...prev]);
    appendAudit(
      'ENREGISTREMENT_MAIRIE',
      codeMairie,
      `Mairie ${newMairie.nom} enregistrée. Code d’activation Maire généré (${codeMairie}).`,
      'keycloak-admin-service'
    );

    return { mairie: newMairie, identifiant, codeAcces };
  };

  const handleRegisterMaireAccount = (payload: {
    codeMairieOuIdentifiant: string;
    codeActivation: string;
    nomComplet: string;
    email: string;
    telephone: string;
    identifiant: string;
    motDePasse: string;
  }): { ok: true; user: UtilisateurSysteme } | { ok: false; error: string } => {
    const lookup = payload.codeMairieOuIdentifiant.trim().toUpperCase();
    const activation = payload.codeActivation.trim();
    const targetMairie = mairies.find(
      (m) =>
        (m.codeMairie.toUpperCase() === lookup ||
          m.identifiantConnexion.toUpperCase() === lookup) &&
        m.codeAcces === activation
    );

    if (!targetMairie) {
      return {
        ok: false,
        error:
          'Code mairie ou code d’activation invalide. Vérifiez les codes remis par le Super Admin.',
      };
    }

    if (targetMairie.statut === 'SUSPENDUE') {
      return { ok: false, error: `La mairie ${targetMairie.nom} est actuellement suspendue.` };
    }

    const existingMaireUser = users.find(
      (u) => u.mairieId === targetMairie.id && u.role === 'MAIRE'
    );
    if (targetMairie.maireInscrit || existingMaireUser) {
      return {
        ok: false,
        error: 'Un compte existe déjà pour cette mairie. Utilisez la connexion.',
      };
    }

    const chosenId = payload.identifiant.trim().toUpperCase();
    const chosenEmail = payload.email.trim().toLowerCase();
    if (!chosenId || !chosenEmail || !payload.nomComplet.trim() || !payload.motDePasse.trim()) {
      return { ok: false, error: 'Veuillez renseigner tous les champs obligatoires.' };
    }

    if (
      users.some(
        (u) => u.identifiant.toUpperCase() === chosenId || u.email.toLowerCase() === chosenEmail
      )
    ) {
      return { ok: false, error: 'Cet identifiant ou cette adresse e-mail est déjà utilisé.' };
    }

    const shortCode =
      targetMairie.codeMairie.split('-').pop() ||
      targetMairie.communeNom.replace(/[^a-zA-Z0-9]/g, '').slice(0, 4).toUpperCase() ||
      'CTR';

    const newMaireUser: UtilisateurSysteme = {
      id: `usr-maire-${Date.now()}`,
      mairieId: targetMairie.id,
      mairieNom: targetMairie.nom,
      nomComplet: payload.nomComplet.trim(),
      matricule: chosenId,
      identifiant: chosenId,
      codeAcces: payload.motDePasse.trim(),
      role: 'MAIRE',
      email: chosenEmail,
      telephone: payload.telephone.trim(),
      certificatX509: `CM-X509-MAIRE-${shortCode}`,
      actif: true,
      creePar: 'Inscription',
      dateCreation: todayIso(),
    };

    setMairies((prev) =>
      prev.map((m) =>
        m.id === targetMairie.id
          ? {
              ...m,
              maireInscrit: true,
              maireNom: newMaireUser.nomComplet,
              maireEmail: newMaireUser.email,
              maireTelephone: newMaireUser.telephone,
              identifiantConnexion: chosenId,
            }
          : m
      )
    );
    setUsers((prev) => [...prev, newMaireUser]);

    appendAudit(
      'ENREGISTREMENT_MAIRIE',
      targetMairie.codeMairie,
      `Compte administrateur de mairie (${newMaireUser.nomComplet} · ${chosenId}) créé.`,
      'keycloak-admin-service',
      {
        nom: newMaireUser.nomComplet,
        role: 'MAIRE',
        mairieId: targetMairie.id,
        regionNom: targetMairie.regionNom,
      }
    );

    return { ok: true, user: newMaireUser };
  };

  const handleResendMairieCode = (mairieId: string) => {
    const target = mairies.find((m) => m.id === mairieId);
    if (!target) return null;

    const shortCode =
      target.codeMairie.split('-').pop() ||
      target.identifiantConnexion.replace('MAIRE-', '').slice(0, 4) ||
      'CTR';
    const nouveauCode = generateTemporaryCode(shortCode);
    const timestamp = nowFormatted().slice(0, 16);

    const updatedMairie: MairieTenant = {
      ...target,
      codeAcces: nouveauCode,
      dernierRenvoiCode: timestamp,
    };

    setMairies((prev) => prev.map((m) => (m.id === mairieId ? updatedMairie : m)));
    if (target.maireInscrit) {
      setUsers((prev) =>
        prev.map((u) =>
          u.mairieId === mairieId && u.role === 'MAIRE'
            ? { ...u, codeAcces: nouveauCode }
            : u
        )
      );
    }

    const notif: NotificationLog = {
      id: `notif-${Date.now()}`,
      mairieId,
      canal: 'EMAIL',
      destinataire: target.maireEmail,
      sujet: `Renvoi de vos codes EtatCivil+ (${target.communeNom})`,
      message: `Code mairie : ${target.codeMairie} · Nouveau code d'activation : ${nouveauCode}`,
      horodatage: timestamp,
      statut: 'ENVOYEE',
    };
    setNotifications((prev) => [notif, ...prev]);

    appendAudit(
      'RENVOI_IDENTIFIANTS_MAIRIE',
      target.codeMairie,
      `Nouveau code généré et renvoyé au Maire (${target.maireEmail} / ${target.maireTelephone}).`,
      'keycloak-admin-service'
    );

    return { mairie: updatedMairie, nouveauCode };
  };

  const handleToggleMairieStatus = (mairieId: string) => {
    const target = mairies.find((m) => m.id === mairieId);
    if (!target) return;
    const nextStatus = target.statut === 'ACTIVE' ? 'SUSPENDUE' : 'ACTIVE';
    setMairies((prev) =>
      prev.map((m) => (m.id === mairieId ? { ...m, statut: nextStatus } : m))
    );
    appendAudit(
      'ENREGISTREMENT_MAIRIE',
      target.codeMairie,
      `Statut de la mairie passé à ${nextStatus}.`,
      'referentiel-service'
    );
  };

  // Actions MAIRE (création espaces/agents + prise d'acte de naissance + messagerie inter-mairies)
  const handleCreateAgentForMairie = (payload: {
    nomComplet: string;
    role: Exclude<UserRole, 'SUPER_ADMIN' | 'MAIRE' | 'DECLARANT'>;
    espaceNom?: string;
    email: string;
    telephone: string;
    identifiant?: string;
    codeAcces?: string;
  }): UtilisateurSysteme => {
    const mairie = scopedMairies[0] || mairies[0];
    const rolePrefix =
      payload.role === 'OFFICIER'
        ? 'OEC'
        : payload.role === 'CHEF_BUREAU'
        ? 'CHEF'
        : payload.role === 'SECRETAIRE'
        ? 'SEC'
        : payload.role === 'PRO_SANTE'
        ? 'SANTE'
        : payload.role === 'AGENT_NUMERISATION'
        ? 'ARC'
        : payload.role === 'CONSEIL'
        ? 'CONSEIL'
        : 'GUI';
    const shortMairie = mairie?.codeMairie.split('-').pop() || 'CTR';
    const seq = String(
      users.filter((u) => u.mairieId === (mairie?.id || null)).length + 1
    ).padStart(2, '0');
    const identifiant = payload.identifiant?.trim()
      ? payload.identifiant.trim().toUpperCase()
      : `${rolePrefix}-${shortMairie}-${seq}`;
    const codeAcces = payload.codeAcces?.trim()
      ? payload.codeAcces.trim()
      : generateTemporaryCode('AGT');

    const newAgent: UtilisateurSysteme = {
      id: `usr-agt-${Date.now()}`,
      mairieId: mairie?.id || activeUser?.mairieId || null,
      mairieNom: mairie?.nom || activeUser?.mairieNom || 'Mairie',
      nomComplet: payload.nomComplet,
      matricule: identifiant,
      identifiant,
      codeAcces,
      role: payload.role,
      espaceNom: payload.espaceNom,
      email: payload.email,
      telephone: payload.telephone,
      certificatX509:
        payload.role === 'OFFICIER' || payload.role === 'CHEF_BUREAU'
          ? `CM-X509-${shortMairie}-${Math.floor(1000 + Math.random() * 8999)}`
          : undefined,
      actif: true,
      creePar: activeUser?.nomComplet || mairie?.maireNom || 'Maire',
      dateCreation: todayIso(),
    };

    setUsers((prev) => [...prev, newAgent]);
    appendAudit(
      'CREATION_AGENT_MAIRIE',
      identifiant,
      `Espace ${payload.espaceNom || payload.role} (${payload.nomComplet}) créé dans ${newAgent.mairieNom}.`,
      'keycloak-admin-service'
    );
    return newAgent;
  };

  const handleSendMairieMessage = (toMairieId: string, contenu: string) => {
    const fromMairie = scopedMairies[0] || mairies[0];
    const toMairie = mairies.find((m) => m.id === toMairieId);
    if (!fromMairie || !toMairie || !contenu.trim()) return;

    const newMsg: MairieMessage = {
      id: `msg-${Date.now()}`,
      fromMairieId: fromMairie.id,
      fromMairieNom: fromMairie.nom,
      fromAuteurNom: activeUser?.nomComplet || fromMairie.maireNom,
      toMairieId: toMairie.id,
      toMairieNom: toMairie.nom,
      contenu: contenu.trim(),
      horodatage: nowFormatted().slice(0, 16),
    };

    setMairieMessages((prev) => [...prev, newMsg]);
    appendAudit(
      'ENVOI_MESSAGE_MAIRIE',
      toMairie.codeMairie,
      `Message inter-mairies envoyé de ${fromMairie.communeNom} à ${toMairie.communeNom}.`,
      'messagerie-service'
    );
  };

  const handleToggleAgentActive = (agentId: string) => {
    setUsers((prev) =>
      prev.map((u) => (u.id === agentId ? { ...u, actif: !u.actif } : u))
    );
  };

  const handleResetAgentCode = (agentId: string) => {
    const target = users.find((u) => u.id === agentId);
    if (!target) return null;
    const nouveauCode = generateTemporaryCode('AGT');
    const updated = { ...target, codeAcces: nouveauCode };
    setUsers((prev) => prev.map((u) => (u.id === agentId ? updated : u)));
    appendAudit(
      'CREATION_AGENT_MAIRIE',
      target.identifiant,
      `Code d'accès réinitialisé pour ${target.nomComplet}.`,
      'keycloak-admin-service'
    );
    return { agent: updated, nouveauCode };
  };

  const handleTakeBirthActByMaire = (payload: {
    nom: string;
    prenom: string;
    sexe: 'M' | 'F';
    dateNaissance: string;
    lieuNaissance: string;
    nomPere: string;
    nomMere: string;
    declarantNom: string;
    declarantTelephone: string;
    signerImmediatement: boolean;
  }) => {
    const mairie = scopedMairies[0] || mairies[0];
    if (!mairie) return {};
    const shortMairie = mairie.codeMairie.split('-').pop() || 'CTR';
    const ref = `DEC-2026-${shortMairie}-${String(100 + declarations.length + 1).padStart(4, '0')}`;

    if (payload.signerImmediatement) {
      const numeroNational = generateNationalActNumber(
        mairie.regionNom,
        mairie.codeMairie,
        'NAISSANCE',
        actes.length + 1
      );
      const certId = activeUser?.certificatX509 || `CM-X509-MAIRE-${shortMairie}`;
      const digest = generateSha256Signature(
        `${numeroNational}|${payload.nom}|${payload.dateNaissance}|${certId}`
      );
      const newActeId = `act-${Date.now()}`;

      const openRegistre = registres.find(
        (r) => r.mairieId === mairie.id && r.typeActe === 'NAISSANCE' && r.statut !== 'CLOTURE'
      );
      const newActe: ActeEtatCivil = {
        id: newActeId,
        mairieId: mairie.id,
        mairieNom: mairie.nom,
        communeNom: mairie.communeNom,
        regionNom: mairie.regionNom,
        numeroNational,
        nipu: generateNipu(payload.dateNaissance, payload.sexe, actes.length + 1),
        registreCode: openRegistre?.codeRegistre || `REG-${shortMairie}-2026-N01`,
        transmisBunec: true,
        dateTransmissionBunec: todayIso(),
        type: 'NAISSANCE',
        statut: 'ACTIF',
        dateEvenement: payload.dateNaissance,
        dateEtablissement: todayIso(),
        titulaireNom: payload.nom,
        titulairePrenom: payload.prenom,
        sexe: payload.sexe,
        lieuEvenement: payload.lieuNaissance,
        nomPere: payload.nomPere,
        nomMere: payload.nomMere,
        qrPayload: `ETATCIVIL+|${numeroNational}|NAISSANCE|${todayIso()}|${digest.slice(0, 12)}`,
        signature: {
          officierId: activeUser?.id || 'maire',
          officierNom: activeUser?.nomComplet || mairie.maireNom,
          coSignataireSecretaire: activeUser?.nomComplet || mairie.maireNom,
          certificatId: certId,
          empreinteSha256: digest,
          horodatage: new Date().toISOString(),
          algorithme: 'RSA-SHA256-X509',
        },
        mentionsMarginal: [],
      };

      const signedDecl: Declaration = {
        id: `dec-${Date.now()}`,
        mairieId: mairie.id,
        mairieNom: mairie.nom,
        regionNom: mairie.regionNom,
        reference: ref,
        type: 'NAISSANCE',
        source: 'SAISIE_MAIRE',
        statut: 'SIGNEE',
        dateEvenement: payload.dateNaissance,
        dateDeclaration: todayIso(),
        delaiLegalJours: 90,
        citoyenPrincipal: {
          nom: payload.nom,
          prenom: payload.prenom,
          sexe: payload.sexe,
          lieuEvenement: payload.lieuNaissance,
          nomPere: payload.nomPere,
          nomMere: payload.nomMere,
        },
        declarantNom: payload.declarantNom,
        declarantQualite: 'Déclarant au guichet du Maire',
        declarantTelephone: payload.declarantTelephone,
        piecesJointes: [],
        acteIdGenere: newActeId,
      };

      setActes((prev) => [newActe, ...prev]);
      setDeclarations((prev) => [signedDecl, ...prev]);
      setCitoyens((prev) => [
        ...prev,
        {
          id: `cit-${Date.now()}`,
          nom: payload.nom,
          prenom: payload.prenom,
          sexe: payload.sexe,
          dateNaissance: payload.dateNaissance,
          lieuNaissance: payload.lieuNaissance,
          nomPere: payload.nomPere,
          nomMere: payload.nomMere,
          telephone: payload.declarantTelephone,
        },
      ]);

      appendAudit(
        'SIGNATURE_ACTE_X509',
        numeroNational,
        `Acte de naissance établi et signé directement par le Maire (${mairie.communeNom}).`,
        'acte-service'
      );

      return { acte: newActe };
    }

    const pendingDecl: Declaration = {
      id: `dec-${Date.now()}`,
      mairieId: mairie.id,
      mairieNom: mairie.nom,
      regionNom: mairie.regionNom,
      reference: ref,
      type: 'NAISSANCE',
      source: 'SAISIE_MAIRE',
      statut: 'SOUMISE',
      dateEvenement: payload.dateNaissance,
      dateDeclaration: todayIso(),
      delaiLegalJours: 90,
      citoyenPrincipal: {
        nom: payload.nom,
        prenom: payload.prenom,
        sexe: payload.sexe,
        lieuEvenement: payload.lieuNaissance,
        nomPere: payload.nomPere,
        nomMere: payload.nomMere,
      },
      declarantNom: payload.declarantNom,
      declarantQualite: 'Déclarant enregistré par le Maire',
      declarantTelephone: payload.declarantTelephone,
      piecesJointes: [],
    };
    setDeclarations((prev) => [pendingDecl, ...prev]);
    appendAudit(
      'CREATION_DECLARATION',
      ref,
      `Déclaration de naissance saisie par le Maire et confiée aux agents.`,
      'declaration-service'
    );
    return { declaration: pendingDecl };
  };

  // Actions CONSEIL MUNICIPAL
  const handleCreateDeliberation = (payload: {
    objet: string;
    categorie: DeliberationConseil['categorie'];
    decision: string;
    statut: DeliberationConseil['statut'];
    voixPour: number;
    voixTotal: number;
  }) => {
    const mairie = scopedMairies[0] || mairies[0];
    if (!mairie) return;
    const shortMairie = mairie.codeMairie.split('-').pop() || 'CTR';
    const ref = `DEL-2026-${shortMairie}-${String(deliberations.length + 1).padStart(3, '0')}`;
    const newDelib: DeliberationConseil = {
      id: `delib-${Date.now()}`,
      mairieId: mairie.id,
      reference: ref,
      objet: payload.objet,
      categorie: payload.categorie,
      decision: payload.decision,
      rapporteurNom: activeUser?.nomComplet || 'Conseiller municipal',
      dateSeance: todayIso(),
      statut: payload.statut,
      voixPour: payload.voixPour,
      voixTotal: payload.voixTotal,
    };
    setDeliberations((prev) => [newDelib, ...prev]);
    appendAudit(
      'DELIBERATION_CONSEIL',
      ref,
      `Délibération « ${payload.objet} » (${payload.statut === 'ADOPTEE' ? 'adoptée' : 'en examen'}) pour ${mairie.communeNom}.`,
      'conseil-service'
    );
  };

  // Actions workflow déclarations / actes
  const handleCreateDeclaration = (
    payload: Omit<Declaration, 'id' | 'reference' | 'statut'>,
    saveOffline = false
  ) => {
    const mairie = mairies.find((m) => m.id === payload.mairieId) || mairies[0];
    if (!mairie) return;
    const shortCode = mairie.codeMairie.split('-').pop() || 'CTR';
    const ref = `DEC-2026-${shortCode}-${String(100 + declarations.length + 1).padStart(4, '0')}`;
    const newDec: Declaration = {
      ...payload,
      id: `dec-${Date.now()}`,
      reference: ref,
      statut: saveOffline ? 'HORS_LIGNE' : 'SOUMISE',
      horsLigne: saveOffline,
    };
    setDeclarations((prev) => [newDec, ...prev]);
    appendAudit(
      'CREATION_DECLARATION',
      ref,
      saveOffline
        ? `Déclaration de naissance enregistrée hors ligne pour ${payload.citoyenPrincipal.nom} ${payload.citoyenPrincipal.prenom}.`
        : `Nouvelle déclaration de ${payload.type.toLowerCase()} pour ${payload.citoyenPrincipal.nom} ${payload.citoyenPrincipal.prenom}.`,
      'declaration-service',
      {
        nom: activeUser?.nomComplet || payload.declarantNom,
        role: activeUser?.role || 'DECLARANT',
        mairieId: mairie.id,
        regionNom: mairie.regionNom,
        typeActe: payload.type,
      }
    );
  };

  const handleSyncOfflineDeclarations = () => {
    const toSync = scopedDeclarations.filter((d) => d.statut === 'HORS_LIGNE');
    if (toSync.length === 0) return;
    const syncIds = new Set(toSync.map((d) => d.id));
    setDeclarations((prev) =>
      prev.map((d) =>
        syncIds.has(d.id) ? { ...d, statut: 'SOUMISE', horsLigne: false } : d
      )
    );
    appendAudit(
      'SYNC_HORS_LIGNE',
      `${toSync.length} dossier(s)`,
      `Synchronisation de ${toSync.length} déclaration(s) de naissance hors ligne vers la mairie.`,
      'sync-service'
    );
  };

  const handleSecretaryApprove = (
    declarationId: string,
    notes: string,
    routeToChefBureau = true
  ) => {
    const target = declarations.find((d) => d.id === declarationId);
    if (!target) return;
    const nextStatut = routeToChefBureau ? 'ACTE_PREPARE' : 'VALIDEE';
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId ? { ...d, statut: nextStatut, notesSecretaire: notes } : d
      )
    );
    appendAudit(
      'CONTROLE_SECRETAIRE',
      target.reference,
      routeToChefBureau
        ? `Dossier instruit et préparé, transmis au Chef de bureau (${notes}).`
        : `Dossier validé pour signature électronique (${notes}).`,
      'declaration-service',
      {
        nom: activeUser?.nomComplet || 'Secrétaire',
        role: activeUser?.role || 'SECRETAIRE',
        mairieId: target.mairieId,
        regionNom: target.regionNom,
        typeActe: target.type,
      }
    );
  };

  const handleRequestComplement = (declarationId: string, motif: string) => {
    const target = declarations.find((d) => d.id === declarationId);
    if (!target) return;
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId
          ? { ...d, statut: 'COMPLEMENT_REQUIS', complementMotif: motif }
          : d
      )
    );
    const notif: NotificationLog = {
      id: `notif-${Date.now()}-comp`,
      mairieId: target.mairieId,
      canal: 'SMS',
      destinataire: `+237 ${target.declarantTelephone}`,
      sujet: `Complément requis (${target.reference})`,
      message: `EtatCivil+: Veuillez compléter le dossier ${target.reference} : ${motif}`,
      horodatage: nowFormatted().slice(0, 16),
      statut: 'ENVOYEE',
    };
    setNotifications((prev) => [notif, ...prev]);
    appendAudit(
      'DEMANDE_COMPLEMENT',
      target.reference,
      `Complément demandé au déclarant : ${motif}.`,
      'declaration-service',
      {
        nom: activeUser?.nomComplet || 'Secrétaire',
        role: activeUser?.role || 'SECRETAIRE',
        mairieId: target.mairieId,
        regionNom: target.regionNom,
        typeActe: target.type,
      }
    );
  };

  const handleResubmitWithFiles = (declarationId: string, newFiles: PieceJointe[]) => {
    const target = declarations.find((d) => d.id === declarationId);
    if (!target) return;
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId
          ? {
              ...d,
              statut: 'SOUMISE',
              piecesJointes: [...d.piecesJointes, ...newFiles],
            }
          : d
      )
    );
    appendAudit(
      'CREATION_DECLARATION',
      target.reference,
      `Complément déposé (${newFiles.length} pièce(s) numérisée(s)) et dossier re-soumis.`,
      'declaration-service'
    );
  };

  const handleChefValidatePrepared = (declarationId: string) => {
    const target = declarations.find((d) => d.id === declarationId);
    if (!target) return;
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId
          ? {
              ...d,
              statut: 'VALIDEE',
              valideChefBureauNom: activeUser?.nomComplet || 'Chef de bureau',
              dateValidationChefBureau: todayIso(),
            }
          : d
      )
    );
    appendAudit(
      'VALIDATION_CHEF_BUREAU',
      target.reference,
      `Acte préparé contrôlé et validé par le Chef de bureau pour signature.`,
      'declaration-service',
      {
        nom: activeUser?.nomComplet || 'Chef de bureau',
        role: activeUser?.role || 'CHEF_BUREAU',
        mairieId: target.mairieId,
        regionNom: target.regionNom,
        typeActe: target.type,
      }
    );
  };

  const handleRejectDeclaration = (declarationId: string, motif: string) => {
    const target = declarations.find((d) => d.id === declarationId);
    if (!target) return;
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId ? { ...d, statut: 'REJETEE', motifRejet: motif } : d
      )
    );
    appendAudit(
      'REJET_DECLARATION',
      target.reference,
      `Déclaration rejetée : ${motif}.`,
      'declaration-service'
    );
  };

  const handleOfficerSign = async (declarationId: string) => {
    const dec = declarations.find((d) => d.id === declarationId);
    if (!dec) return;
    const mairie = mairies.find((m) => m.id === dec.mairieId) || mairies[0];
    if (!mairie) return;

    const certId = activeUser?.certificatX509 || 'CM-X509-YDE1-2026-0891';

    const mairieOfficer = users.find(
      (u) => u.mairieId === mairie.id && (u.role === 'OFFICIER' || u.role === 'MAIRE') && u.actif
    );
    const mairieSecretary = users.find(
      (u) =>
        u.mairieId === mairie.id &&
        (u.role === 'SECRETAIRE' || u.role === 'CHEF_BUREAU') &&
        u.actif
    );

    const officierSignataire =
      activeUser?.role === 'OFFICIER' || activeUser?.role === 'MAIRE'
        ? activeUser.nomComplet
        : mairieOfficer?.nomComplet || 'Officier d’état civil';
    const secretaireCoSignataire =
      activeUser?.role === 'SECRETAIRE' || activeUser?.role === 'CHEF_BUREAU'
        ? activeUser.nomComplet
        : dec.valideChefBureauNom || mairieSecretary?.nomComplet || 'Secrétaire d’état civil';

    const openRegistre = registres.find(
      (r) => r.mairieId === mairie.id && r.typeActe === dec.type && r.statut !== 'CLOTURE'
    );
    const registreCode =
      openRegistre?.codeRegistre ||
      `REG-${mairie.codeMairie.split('-').pop() || 'CTR'}-2026-${dec.type.charAt(0)}01`;

    // La signature (numéro national, NIPU, empreinte) est faite par acte-service
    const newActe = await signActe({
      declaration: dec,
      mairie,
      rang: actes.length + 1,
      officierId: activeUser?.id || 'usr-off',
      officierNom: officierSignataire,
      secretaireCoSignataireNom: secretaireCoSignataire,
      certificatId: certId,
      registreCode,
    });
    const { numeroNational, nipu } = newActe;
    const newActeId = newActe.id;

    setActes((prev) => [newActe, ...prev]);
    setDeclarations((prev) =>
      prev.map((d) =>
        d.id === declarationId ? { ...d, statut: 'SIGNEE', acteIdGenere: newActeId } : d
      )
    );
    if (openRegistre) {
      setRegistres((prev) =>
        prev.map((r) =>
          r.id === openRegistre.id ? { ...r, actesInscrits: r.actesInscrits + 1 } : r
        )
      );
    }

    if (dec.type === 'NAISSANCE') {
      setCitoyens((prev) => [
        ...prev,
        {
          id: `cit-${Date.now()}`,
          niu: nipu,
          nom: dec.citoyenPrincipal.nom,
          prenom: dec.citoyenPrincipal.prenom,
          sexe: dec.citoyenPrincipal.sexe,
          dateNaissance: dec.dateEvenement,
          lieuNaissance: dec.citoyenPrincipal.lieuEvenement,
          nomPere: dec.citoyenPrincipal.nomPere,
          nomMere: dec.citoyenPrincipal.nomMere,
          telephone: dec.declarantTelephone,
        },
      ]);
    }

    appendAudit(
      'SIGNATURE_ACTE_X509',
      numeroNational,
      `Acte co-signé (${officierSignataire} + ${secretaireCoSignataire}), NIPU ${nipu} attribué et transmis au registre/BUNEC.`,
      'acte-service',
      {
        nom: activeUser?.nomComplet || officierSignataire,
        role: activeUser?.role || 'OFFICIER',
        mairieId: mairie.id,
        regionNom: mairie.regionNom,
        typeActe: dec.type,
      }
    );
    setPreviewActe(newActe);
  };

  const handleAddMention = (
    acteId: string,
    payload: { type: MentionType; contenu: string; referenceDocument: string }
  ) => {
    const target = actes.find((a) => a.id === acteId);
    if (!target) return;

    setActes((prev) =>
      prev.map((a) =>
        a.id === acteId
          ? {
              ...a,
              mentionsMarginal: [
                ...a.mentionsMarginal,
                {
                  id: `mnt-${Date.now()}`,
                  type: payload.type,
                  dateMention: todayIso(),
                  contenu: payload.contenu,
                  officierNom: activeUser?.nomComplet || 'Officier',
                  referenceDocument: payload.referenceDocument,
                },
              ],
            }
          : a
      )
    );
    appendAudit(
      'AJOUT_MENTION_MARGINALE',
      target.numeroNational,
      `Mention de ${payload.type.toLowerCase()} ajoutée (réf. ${payload.referenceDocument}).`,
      'acte-service'
    );
  };

  const handleRevokeActe = (acteId: string, motif: string) => {
    const target = actes.find((a) => a.id === acteId);
    if (!target) return;
    setActes((prev) =>
      prev.map((a) =>
        a.id === acteId
          ? { ...a, statut: 'REVOQUE', motifRevocation: motif, dateRevocation: todayIso() }
          : a
      )
    );
    appendAudit(
      'REVOCATION_ACTE',
      target.numeroNational,
      `Acte révoqué : ${motif}.`,
      'acte-service'
    );
  };

  const handleCreateReconstitutedActe = (payload: {
    type: ActeType;
    mairieId: string;
    dateEvenement: string;
    titulaireNom: string;
    titulairePrenom: string;
    sexe: 'M' | 'F';
    lieuEvenement: string;
    nomPere: string;
    nomMere: string;
    tomeRegistre: string;
    folioRegistre: string;
    anneeRegistre: string;
    imageArchiveUrl: string;
  }) => {
    const mairie = mairies.find((m) => m.id === payload.mairieId) || mairies[0];
    if (!mairie) return;
    const numeroNational = generateNationalActNumber(
      mairie.regionNom,
      mairie.codeMairie,
      payload.type,
      actes.length + 1
    );
    const certId = activeUser?.certificatX509 || 'CM-X509-ARCHIVES-2026';
    const digest = generateSha256Signature(
      `${numeroNational}|${payload.titulaireNom}|${payload.tomeRegistre}|${payload.folioRegistre}`
    );

    const reconstituted: ActeEtatCivil = {
      id: `act-${Date.now()}`,
      mairieId: mairie.id,
      mairieNom: mairie.nom,
      communeNom: mairie.communeNom,
      regionNom: mairie.regionNom,
      numeroNational,
      type: payload.type,
      statut: 'RECONSTITUE',
      dateEvenement: payload.dateEvenement,
      dateEtablissement: todayIso(),
      titulaireNom: payload.titulaireNom,
      titulairePrenom: payload.titulairePrenom,
      sexe: payload.sexe,
      lieuEvenement: payload.lieuEvenement,
      nomPere: payload.nomPere,
      nomMere: payload.nomMere,
      tomeRegistre: payload.tomeRegistre,
      folioRegistre: payload.folioRegistre,
      anneeRegistre: payload.anneeRegistre,
      imageArchiveUrl: payload.imageArchiveUrl,
      qrPayload: `ETATCIVIL+|${numeroNational}|${payload.type}|${todayIso()}|${digest.slice(0, 12)}`,
      signature: {
        officierId: activeUser?.id || 'usr-arc',
        officierNom: activeUser?.nomComplet || 'Officier / Archiviste',
        certificatId: certId,
        empreinteSha256: digest,
        horodatage: new Date().toISOString(),
        algorithme: 'RSA-SHA256-X509',
      },
      mentionsMarginal: [],
    };

    setActes((prev) => [reconstituted, ...prev]);
    setCitoyens((prev) => [
      ...prev,
      {
        id: `cit-${Date.now()}`,
        nom: payload.titulaireNom,
        prenom: payload.titulairePrenom,
        sexe: payload.sexe,
        dateNaissance: payload.dateEvenement,
        lieuNaissance: payload.lieuEvenement,
        nomPere: payload.nomPere,
        nomMere: payload.nomMere,
      },
    ]);
    appendAudit(
      'RECONSTITUTION_ARCHIVE',
      numeroNational,
      `Acte reconstitué depuis ${payload.tomeRegistre}, ${payload.folioRegistre} (${payload.anneeRegistre}).`,
      'document-service'
    );
  };

  const handleCreateDemandeCopie = (payload: {
    numeroActe: string;
    typeDocument: 'COPIE_INTEGRALE' | 'EXTRAIT';
    modeDelivrance: DeliveryMode;
    demandeurNom: string;
    demandeurTelephone: string;
    demandeurEmail: string;
    operateur?: PaymentOperator;
    numeroPaiement?: string;
    paiementSurPlace?: boolean;
  }): DemandeCopie => {
    const acte = actes.find((a) => a.numeroNational === payload.numeroActe);
    const montant = (payload.typeDocument === 'COPIE_INTEGRALE' ? 1000 : 500) + 500;
    const isSurPlace = Boolean(payload.paiementSurPlace);
    const operateur = payload.operateur || 'MTN_MOMO';
    const refPaiement = isSurPlace
      ? 'GUICHET-SUR-PLACE'
      : `${operateur === 'MTN_MOMO' ? 'MOMO' : 'OM'}-CM-${Math.floor(
          10000000 + Math.random() * 89999999
        )}`;
    const newDemande: DemandeCopie = {
      id: `dem-${Date.now()}`,
      mairieId: acte?.mairieId || mairies[0]?.id || '',
      reference: `COP-2026-${Math.floor(8900 + demandes.length)}`,
      numeroActe: payload.numeroActe,
      typeDocument: payload.typeDocument,
      modeDelivrance: payload.modeDelivrance,
      demandeurNom: payload.demandeurNom,
      demandeurTelephone: payload.demandeurTelephone,
      demandeurEmail: payload.demandeurEmail,
      montantFcfa: montant,
      operateur: isSurPlace ? undefined : operateur,
      referencePaiement: refPaiement,
      statut: isSurPlace
        ? 'PRETE_GUICHET'
        : payload.modeDelivrance === 'PDF_EN_LIGNE'
        ? 'DELIVREE'
        : 'PRETE_GUICHET',
      dateDemande: todayIso(),
      centreRetraitNom: acte?.mairieNom || mairies[0]?.nom || 'Mairie',
    };

    setDemandes((prev) => [newDemande, ...prev]);

    const smsNotif: NotificationLog = {
      id: `notif-${Date.now()}-sms`,
      mairieId: acte?.mairieId,
      canal: 'SMS',
      destinataire: `+237 ${payload.numeroPaiement || payload.demandeurTelephone}`,
      sujet: isSurPlace
        ? `Demande enregistrée (${newDemande.reference})`
        : `Paiement ${operateur === 'MTN_MOMO' ? 'MTN MoMo' : 'Orange Money'} confirmé`,
      message: isSurPlace
        ? `EtatCivil+: Demande ${newDemande.reference} enregistrée. Retrait et règlement (${montant} FCFA) au guichet de ${newDemande.centreRetraitNom}.`
        : `EtatCivil+: Paiement de ${montant} FCFA (${refPaiement}) reçu pour l’acte ${payload.numeroActe}.`,
      horodatage: nowFormatted().slice(0, 16),
      statut: 'ENVOYEE',
    };

    const emailNotif: NotificationLog = {
      id: `notif-${Date.now()}-mail`,
      mairieId: acte?.mairieId,
      canal: 'EMAIL',
      destinataire: payload.demandeurEmail || 'citoyen@etatcivil.cm',
      sujet:
        !isSurPlace && payload.modeDelivrance === 'PDF_EN_LIGNE'
          ? 'Votre copie signée est disponible'
          : 'Votre document est prêt au guichet',
      message: `Demande ${newDemande.reference} traitée pour l’acte ${payload.numeroActe}.`,
      horodatage: nowFormatted().slice(0, 16),
      statut: 'ENVOYEE',
    };

    setNotifications((prev) => [smsNotif, emailNotif, ...prev]);
    appendAudit(
      isSurPlace ? 'DELIVRANCE_GUICHET' : 'PAIEMENT_MOBILE_MONEY',
      newDemande.reference,
      isSurPlace
        ? `Demande au guichet enregistrée pour ${payload.numeroActe} (${montant} FCFA à régler sur place).`
        : `Paiement ${operateur} de ${montant} FCFA (${refPaiement}) pour ${payload.numeroActe}.`,
      'paiement-service',
      {
        nom: activeUser?.nomComplet || payload.demandeurNom,
        role: activeUser?.role || 'CITOYEN',
        mairieId: acte?.mairieId || null,
        regionNom: acte?.regionNom,
        typeActe: acte?.type,
      }
    );

    return newDemande;
  };

  const handleDeliverAtGuichet = (demandeId: string) => {
    const target = demandes.find((d) => d.id === demandeId);
    if (!target) return;
    setDemandes((prev) =>
      prev.map((d) => (d.id === demandeId ? { ...d, statut: 'DELIVREE' } : d))
    );
    const notif: NotificationLog = {
      id: `notif-${Date.now()}-guichet`,
      mairieId: target.mairieId,
      canal: 'SMS',
      destinataire: `+237 ${target.demandeurTelephone}`,
      sujet: `Copie délivrée au guichet (${target.reference})`,
      message: `EtatCivil+: Votre copie pour l’acte ${target.numeroActe} a été délivrée au guichet (${target.centreRetraitNom}).`,
      horodatage: nowFormatted().slice(0, 16),
      statut: 'ENVOYEE',
    };
    setNotifications((prev) => [notif, ...prev]);
    appendAudit(
      'DELIVRANCE_GUICHET',
      target.reference,
      `Copie délivrée au guichet pour ${target.demandeurNom} (acte ${target.numeroActe}).`,
      'guichet-service'
    );
  };

  const handleAssignRegistre = (payload: {
    mairieId: string;
    typeActe: ActeType;
    annee: string;
    plageFolios: string;
    capaciteMax: number;
  }) => {
    const mairie = mairies.find((m) => m.id === payload.mairieId) || mairies[0];
    if (!mairie) return;
    const shortCentre = mairie.codeMairie.split('-').pop() || 'CTR';
    const typeChar = payload.typeActe.charAt(0);
    const seq = String(
      registres.filter((r) => r.mairieId === mairie.id && r.typeActe === payload.typeActe).length +
        1
    ).padStart(2, '0');
    const codeRegistre = `REG-${mairie.regionNom.slice(0, 2).toUpperCase()}-${shortCentre}-${payload.annee}-${typeChar}${seq}`;
    const newReg: RegistreCommunal = {
      id: `reg-${Date.now()}`,
      codeRegistre,
      mairieId: mairie.id,
      mairieNom: mairie.nom,
      regionNom: mairie.regionNom,
      typeActe: payload.typeActe,
      annee: payload.annee,
      plageFolios: payload.plageFolios,
      actesInscrits: 0,
      capaciteMax: payload.capaciteMax,
      statut: 'OUVERT',
      dateAffectation: todayIso(),
    };
    setRegistres((prev) => [newReg, ...prev]);
    appendAudit(
      'AFFECTATION_REGISTRE',
      codeRegistre,
      `Registre ${codeRegistre} (${payload.plageFolios}) affecté à ${mairie.nom}.`,
      'bunec-registry-service',
      {
        nom: activeUser?.nomComplet || 'Superviseur BUNEC',
        role: activeUser?.role || 'SUPER_ADMIN',
        mairieId: mairie.id,
        regionNom: mairie.regionNom,
        typeActe: payload.typeActe,
      }
    );
  };

  const handleControlRegistreBunec = (
    registreId: string,
    statut: RegistreCommunal['statut'],
    observations: string
  ) => {
    const target = registres.find((r) => r.id === registreId);
    if (!target) return;
    setRegistres((prev) =>
      prev.map((r) =>
        r.id === registreId
          ? {
              ...r,
              statut,
              dernierControleBunec: todayIso(),
              observationsBunec: observations,
            }
          : r
      )
    );
    appendAudit(
      'CONTROLE_BUNEC',
      target.codeRegistre,
      `Contrôle BUNEC sur ${target.codeRegistre} : statut ${statut}.`,
      'bunec-registry-service',
      {
        nom: activeUser?.nomComplet || 'Superviseur BUNEC',
        role: activeUser?.role || 'SUPER_ADMIN',
        mairieId: target.mairieId,
        regionNom: target.regionNom,
        typeActe: target.typeActe,
      }
    );
  };

  const handleConfirmActeBunec = (acteId: string) => {
    const target = actes.find((a) => a.id === acteId);
    if (!target) return;
    setActes((prev) =>
      prev.map((a) =>
        a.id === acteId
          ? { ...a, transmisBunec: true, dateTransmissionBunec: todayIso() }
          : a
      )
    );
    appendAudit(
      'CONTROLE_BUNEC',
      target.numeroNational,
      `Réception et indexation nationale confirmée par le BUNEC pour ${target.numeroNational}.`,
      'bunec-registry-service',
      {
        nom: activeUser?.nomComplet || 'Superviseur BUNEC',
        role: activeUser?.role || 'SUPER_ADMIN',
        mairieId: target.mairieId,
        regionNom: target.regionNom,
        typeActe: target.type,
      }
    );
  };

  const handleToggleRolePermission = (role: UserRole, permission: PermissionCode) => {
    setRolePermissions((prev) => {
      const current = prev[role] || [];
      const exists = current.includes(permission);
      const next = exists
        ? current.filter((p) => p !== permission)
        : [...current, permission];
      return { ...prev, [role]: next };
    });
    appendAudit(
      'GESTION_DROITS_ROLES',
      role,
      `Permission ${permission} modifiée pour le rôle ${role}.`,
      'keycloak-admin-service'
    );
  };

  // Rendu Portail Public (Vérification QR ou Guichet Citoyen)
  if (viewMode === 'PUBLIC_VERIFICATION' || viewMode === 'PUBLIC_CITOYEN') {
    return (
      <div className="min-h-screen bg-slate-50 text-slate-900 flex flex-col">
        <header className="bg-white border-b border-slate-200 no-print">
          <div className="px-4 sm:px-6 lg:px-10 h-16 flex items-center justify-between gap-3 sm:gap-8">
            <div className="flex items-center gap-2.5 sm:gap-3 min-w-0">
              <button
                type="button"
                onClick={() => {
                  setAuthPortalScreen('LOGIN');
                  setViewMode('AUTH_PORTAL');
                }}
                className="inline-flex items-center gap-1.5 sm:gap-2 text-xs sm:text-sm font-medium text-slate-600 hover:text-slate-900 whitespace-nowrap shrink-0"
              >
                <ArrowLeft className="h-4 w-4 shrink-0" />
                <span>Connexion</span>
              </button>
              <span className="text-slate-300" aria-hidden="true">
                |
              </span>
              <span className="inline-flex items-center gap-1.5 sm:gap-2 text-sm sm:text-base font-bold text-slate-900 whitespace-nowrap truncate">
                <ShieldCheck className="h-4 w-4 text-blue-700 shrink-0" />
                <span>EtatCivil+</span>
              </span>
            </div>

            <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
              <button
                type="button"
                onClick={() => setViewMode('PUBLIC_VERIFICATION')}
                className={
                  viewMode === 'PUBLIC_VERIFICATION'
                    ? 'text-blue-700 font-semibold whitespace-nowrap'
                    : 'text-slate-600 hover:text-slate-900 whitespace-nowrap'
                }
              >
                Vérification QR
              </button>
              <button
                type="button"
                onClick={() => setViewMode('PUBLIC_CITOYEN')}
                className={
                  viewMode === 'PUBLIC_CITOYEN'
                    ? 'text-blue-700 font-semibold whitespace-nowrap'
                    : 'text-slate-600 hover:text-slate-900 whitespace-nowrap'
                }
              >
                Guichet Citoyen
              </button>
            </nav>

            <button
              type="button"
              onClick={() => {
                setAuthPortalScreen('HOME');
                setViewMode('AUTH_PORTAL');
              }}
              className="rounded-md bg-blue-700 px-3 sm:px-4 py-2 text-xs font-medium text-white hover:bg-blue-800 whitespace-nowrap shrink-0"
            >
              Accueil
            </button>
          </div>
        </header>

        <main className="flex-1 max-w-[1280px] w-full mx-auto px-4 sm:px-6 lg:px-10 py-8">
          {viewMode === 'PUBLIC_VERIFICATION' && (
            <VerificationPubliqueView
              actes={actes}
              onRecordVerificationAudit={(query, verdict) =>
                appendAudit(
                  'VERIFICATION_QR',
                  query,
                  `Vérification publique exécutée · Verdict : ${verdict}.`,
                  'verification-service',
                  { nom: 'Portail Public QR', role: 'PUBLIC_VERIFICATION', mairieId: null }
                )
              }
            />
          )}

          {viewMode === 'PUBLIC_CITOYEN' && (
            <CitoyenGuichetView
              actes={actes}
              demandes={demandes}
              notifications={notifications}
              activeUser={null}
              onCreateDemande={handleCreateDemandeCopie}
              onPreviewActeByNumber={(num) => {
                const found = actes.find((a) => a.numeroNational === num);
                if (found) setPreviewActe(found);
              }}
            />
          )}
        </main>

        {previewActe && (
          <ActeOfficielModal acte={previewActe} onClose={() => setPreviewActe(null)} />
        )}
      </div>
    );
  }

  // Rendu Écran d'Authentification (en premier) & Accueil
  if (viewMode === 'AUTH_PORTAL' || !activeUser) {
    return (
      <AuthPortalView
        users={users}
        mairies={mairies}
        activeUser={activeUser}
        screen={authPortalScreen}
        onScreenChange={setAuthPortalScreen}
        onReturnToWorkspace={() => setViewMode('WORKSPACE')}
        onLoginSuccess={handleLoginSuccess}
        onSetupSuperAdmin={handleSetupSuperAdmin}
        onRegisterMaire={handleRegisterMaireAccount}
      />
    );
  }

  // Espace connecté cloisonné par rôle & mairie
  const currentMairie = scopedMairies[0] || mairies[0];
  const espacesOfCurrentMairie = users.filter(
    (u) => u.mairieId === currentMairie?.id && u.role !== 'MAIRE'
  );
  const agentsForConseil = espacesOfCurrentMairie.filter((u) => u.role !== 'CONSEIL');
  const otherMairiesDirectory = mairies
    .filter((m) => m.id !== currentMairie?.id)
    .map((m) => ({
      id: m.id,
      nom: m.nom,
      communeNom: m.communeNom,
      regionNom: m.regionNom,
      typeCentre: m.typeCentre,
      espacesNoms: Array.from(
        new Set(
          users
            .filter((u) => u.mairieId === m.id && u.role !== 'MAIRE' && u.actif)
            .map((u) => u.espaceNom || u.role)
        )
      ),
    }));
  const messagesOfCurrentMairie = mairieMessages.filter(
    (msg) => msg.fromMairieId === currentMairie?.id || msg.toMairieId === currentMairie?.id
  );
  const scopedDeliberations = deliberations.filter((d) => d.mairieId === currentMairie?.id);

  return (
    <SidebarLayout
      activeSection={activeSection}
      onNavigate={setActiveSection}
      activeUser={activeUser}
      onGoHome={() => {
        setAuthPortalScreen('HOME');
        setViewMode('AUTH_PORTAL');
      }}
      onLogout={() => {
        setActiveUserId(null);
        setAuthPortalScreen('LOGIN');
        setViewMode('AUTH_PORTAL');
      }}
      onQuickAction={() => {
        if (activeUser.role === 'SUPER_ADMIN') {
          setActiveSection('super_mairies');
        } else if (activeUser.role === 'MAIRE') {
          setActiveSection('maire_espace');
          setOpenMaireBirthSignal((c) => c + 1);
        } else if (activeUser.role === 'CONSEIL') {
          setActiveSection('conseil_deliberations');
          setOpenConseilDelibSignal((c) => c + 1);
        } else if (activeUser.role === 'AGENT_NUMERISATION') {
          setActiveSection('numerisation');
        } else if (activeUser.role === 'AGENT_GUICHET') {
          setActiveSection('guichet');
        } else {
          setActiveSection('declarations');
          setOpenCreateDeclarationModal(true);
        }
      }}
      pendingCount={pendingCount}
    >
      {activeSection === 'super_mairies' && activeUser.role === 'SUPER_ADMIN' && (
        <SuperAdminMairiesView
          mairies={mairies}
          users={users}
          actes={actes}
          declarations={declarations}
          onRegisterMairie={handleRegisterMairie}
          onResendMairieCode={handleResendMairieCode}
          onToggleMairieStatus={handleToggleMairieStatus}
        />
      )}

      {activeSection === 'super_registres' && activeUser.role === 'SUPER_ADMIN' && (
        <RegistresBunecView
          mairies={mairies}
          registres={registres}
          actes={actes}
          onAssignRegistre={handleAssignRegistre}
          onControlRegistreBunec={handleControlRegistreBunec}
          onConfirmActeBunec={handleConfirmActeBunec}
          onPreviewActe={(acte) => setPreviewActe(acte)}
        />
      )}

      {activeSection === 'super_stats' && activeUser.role === 'SUPER_ADMIN' && (
        <SuperStatsView
          mairies={mairies}
          declarations={declarations}
          actes={actes}
          demandes={demandes}
          onNavigateMairies={() => setActiveSection('super_mairies')}
        />
      )}

      {activeSection === 'super_audit' &&
        (activeUser.role === 'SUPER_ADMIN' || activeUser.role === 'MAIRE') && (
          <AdministrationView
            mairies={scopedMairies}
            formations={formations}
            users={users}
            auditLogs={auditLogs}
            rolePermissions={rolePermissions}
            activeUser={activeUser}
            onAddFormation={(payload) => {
              const m = mairies.find((item) => item.id === payload.mairieId) || mairies[0];
              setFormations((prev) => [
                ...prev,
                {
                  id: `fs-${Date.now()}`,
                  mairieId: payload.mairieId,
                  communeNom: m?.communeNom || '',
                  nom: payload.nom,
                  type: payload.type,
                  actif: true,
                },
              ]);
            }}
            onToggleRolePermission={handleToggleRolePermission}
          />
        )}

      {(activeSection === 'maire_espace' ||
        activeSection === 'maire_agents' ||
        activeSection === 'maire_evolution' ||
        activeSection === 'maire_messagerie') &&
        activeUser.role === 'MAIRE' &&
        currentMairie && (
          <MaireEspaceView
            mairie={currentMairie}
            agentsOfMairie={espacesOfCurrentMairie}
            declarationsOfMairie={scopedDeclarations}
            actesOfMairie={scopedActes}
            allCitoyens={citoyens}
            allActesNational={actes}
            otherMairies={otherMairiesDirectory}
            messagesOfMairie={messagesOfCurrentMairie}
            initialTab={
              activeSection === 'maire_agents'
                ? 'agents'
                : activeSection === 'maire_evolution'
                ? 'evolution'
                : activeSection === 'maire_messagerie'
                ? 'messagerie'
                : 'overview'
            }
            openBirthModalSignal={openMaireBirthSignal}
            onCreateAgent={handleCreateAgentForMairie}
            onToggleAgentActive={handleToggleAgentActive}
            onResetAgentCode={handleResetAgentCode}
            onTakeBirthAct={handleTakeBirthActByMaire}
            onSendMessageToMairie={handleSendMairieMessage}
            onPreviewActe={(acte) => setPreviewActe(acte)}
            onOpenDeclarations={() => setActiveSection('declarations')}
          />
        )}

      {(activeSection === 'conseil_espace' ||
        activeSection === 'conseil_deliberations' ||
        activeSection === 'conseil_registres') &&
        activeUser.role === 'CONSEIL' &&
        currentMairie && (
          <ConseilEspaceView
            mairie={currentMairie}
            activeUser={activeUser}
            agentsOfMairie={agentsForConseil}
            declarationsOfMairie={scopedDeclarations}
            actesOfMairie={scopedActes}
            demandesOfMairie={scopedDemandes}
            deliberationsOfMairie={scopedDeliberations}
            initialTab={
              activeSection === 'conseil_deliberations'
                ? 'deliberations'
                : activeSection === 'conseil_registres'
                ? 'registres'
                : 'overview'
            }
            openDelibSignal={openConseilDelibSignal}
            onCreateDeliberation={handleCreateDeliberation}
            onPreviewActe={(acte) => setPreviewActe(acte)}
          />
        )}

      {activeSection === 'declarations' && (
        <DeclarationsView
          declarations={scopedDeclarations}
          mairies={scopedMairies}
          citoyens={citoyens}
          actes={actes}
          activeUser={activeUser}
          initialOpenCreateModal={openCreateDeclarationModal}
          initialInspectId={inspectedDeclarationId}
          onCloseExternalModals={() => {
            setOpenCreateDeclarationModal(false);
            setInspectedDeclarationId(null);
          }}
          onCreateDeclaration={handleCreateDeclaration}
          onSyncOfflineDeclarations={handleSyncOfflineDeclarations}
          onSecretaryApprove={handleSecretaryApprove}
          onRequestComplement={handleRequestComplement}
          onResubmitWithFiles={handleResubmitWithFiles}
          onChefValidatePrepared={handleChefValidatePrepared}
          onRejectDeclaration={handleRejectDeclaration}
          onOfficerSign={handleOfficerSign}
          onViewActeById={(acteId) => {
            const found = actes.find((a) => a.id === acteId);
            if (found) setPreviewActe(found);
          }}
        />
      )}

      {activeSection === 'actes' && (
        <ActesView
          actes={scopedActes}
          activeUser={activeUser}
          onPreviewActe={(acte) => setPreviewActe(acte)}
          onAddMention={handleAddMention}
          onRevokeActe={handleRevokeActe}
        />
      )}

      {activeSection === 'numerisation' && (
        <NumerisationView
          mairies={scopedMairies}
          citoyens={citoyens}
          actes={actes}
          onCreateReconstitutedActe={handleCreateReconstitutedActe}
        />
      )}

      {activeSection === 'guichet' && (
        <CitoyenGuichetView
          actes={scopedActes}
          demandes={scopedDemandes}
          notifications={scopedNotifications}
          activeUser={activeUser}
          onCreateDemande={handleCreateDemandeCopie}
          onDeliverAtGuichet={handleDeliverAtGuichet}
          onPreviewActeByNumber={(num) => {
            const found = actes.find((a) => a.numeroNational === num);
            if (found) setPreviewActe(found);
          }}
        />
      )}

      {activeSection === 'verification' && (
        <VerificationPubliqueView
          actes={actes}
          onRecordVerificationAudit={(query, verdict) =>
            appendAudit(
              'VERIFICATION_QR',
              query,
              `Vérification publique exécutée · Verdict : ${verdict}.`,
              'verification-service'
            )
          }
        />
      )}

      {previewActe && (
        <ActeOfficielModal acte={previewActe} onClose={() => setPreviewActe(null)} />
      )}
    </SidebarLayout>
  );
}
