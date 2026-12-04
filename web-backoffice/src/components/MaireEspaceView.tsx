import React, { useMemo, useState } from 'react';
import {
  AlertTriangle,
  ArrowUpRight,
  Baby,
  Building2,
  CheckCircle2,
  Lock,
  MessageSquare,
  Plus,
  RefreshCw,
  Search,
  Send,
  TrendingUp,
  UserPlus,
  Users,
  X,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  Citoyen,
  Declaration,
  MairieMessage,
  MairieTenant,
  UserRole,
  UtilisateurSysteme,
} from '../types/etatCivil';
import {
  getRoleLabel,
} from '../services/etatCivilApi';
import {
  computeDeadlineInfo,
  computeMairieEvolution,
  detectDuplicateCitizen,
} from '../services/mockBackend';

export interface OtherMairieSummary {
  id: string;
  nom: string;
  communeNom: string;
  regionNom: string;
  typeCentre: 'PRINCIPAL' | 'SECONDAIRE';
  espacesNoms: string[];
}

interface MaireEspaceViewProps {
  mairie: MairieTenant;
  agentsOfMairie: UtilisateurSysteme[];
  declarationsOfMairie: Declaration[];
  actesOfMairie: ActeEtatCivil[];
  allCitoyens: Citoyen[];
  allActesNational: ActeEtatCivil[];
  otherMairies: OtherMairieSummary[];
  messagesOfMairie: MairieMessage[];
  initialTab?: 'overview' | 'agents' | 'evolution' | 'messagerie';
  openBirthModalSignal?: number;
  onCreateAgent: (payload: {
    nomComplet: string;
    role: Exclude<UserRole, 'SUPER_ADMIN' | 'MAIRE' | 'DECLARANT'>;
    espaceNom?: string;
    email: string;
    telephone: string;
    identifiant?: string;
    codeAcces?: string;
  }) => UtilisateurSysteme;
  onToggleAgentActive: (agentId: string) => void;
  onResetAgentCode: (agentId: string) => { agent: UtilisateurSysteme; nouveauCode: string } | null;
  onTakeBirthAct: (payload: {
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
  }) => { acte?: ActeEtatCivil; declaration?: Declaration };
  onSendMessageToMairie: (toMairieId: string, contenu: string) => void;
  onPreviewActe: (acte: ActeEtatCivil) => void;
  onOpenDeclarations: () => void;
}

export const MaireEspaceView: React.FC<MaireEspaceViewProps> = ({
  mairie,
  agentsOfMairie,
  declarationsOfMairie,
  actesOfMairie,
  allCitoyens,
  allActesNational,
  otherMairies,
  messagesOfMairie,
  initialTab = 'overview',
  openBirthModalSignal = 0,
  onCreateAgent,
  onToggleAgentActive,
  onResetAgentCode,
  onTakeBirthAct,
  onSendMessageToMairie,
  onPreviewActe,
  onOpenDeclarations,
}) => {
  const activeTab = initialTab;

  const [showBirthModal, setShowBirthModal] = useState(false);
  const [showAgentModal, setShowAgentModal] = useState(false);

  React.useEffect(() => {
    if (openBirthModalSignal > 0) {
      setShowBirthModal(true);
    }
  }, [openBirthModalSignal]);

  // Formulaire prise directe d'acte de naissance par le Maire
  const [birthNom, setBirthNom] = useState('');
  const [birthPrenom, setBirthPrenom] = useState('');
  const [birthSexe, setBirthSexe] = useState<'M' | 'F'>('M');
  const [birthDate, setBirthDate] = useState('2026-11-24');
  const [birthLieu, setBirthLieu] = useState(`Hôpital de ${mairie.communeNom}`);
  const [birthPere, setBirthPere] = useState('');
  const [birthMere, setBirthMere] = useState('');
  const [birthDeclarant, setBirthDeclarant] = useState('');
  const [birthTel, setBirthTel] = useState('');
  const [signImmediately, setSignImmediately] = useState(true);
  const [ignoreDuplicate, setIgnoreDuplicate] = useState(false);
  const [birthSuccess, setBirthSuccess] = useState<string | null>(null);

  // Formulaire création d'espace / compte dans sa mairie
  const [agentNom, setAgentNom] = useState('');
  const [agentRole, setAgentRole] = useState<
    Exclude<UserRole, 'SUPER_ADMIN' | 'MAIRE' | 'DECLARANT'>
  >('SECRETAIRE');
  const [agentEspaceNom, setAgentEspaceNom] = useState('Espace Secrétaire d’état civil');
  const [agentEmail, setAgentEmail] = useState('');
  const [agentTel, setAgentTel] = useState('');
  const [agentIdentifiant, setAgentIdentifiant] = useState('');
  const [agentPassword, setAgentPassword] = useState('');
  const [agentBanner, setAgentBanner] = useState<{
    nom: string;
    espaceNom: string;
    role: string;
    identifiant: string;
    codeAcces: string;
  } | null>(null);

  // Messagerie inter-mairies (noms uniquement + discussion)
  const [mairieSearch, setMairieSearch] = useState('');
  const [selectedOtherMairieId, setSelectedOtherMairieId] = useState<string>(
    otherMairies[0]?.id || ''
  );
  const [draftMessage, setDraftMessage] = useState('');

  const evolution = useMemo(
    () => computeMairieEvolution(mairie, actesOfMairie.length),
    [mairie, actesOfMairie.length]
  );

  const duplicateCheck = useMemo(
    () => detectDuplicateCitizen(birthNom, birthPrenom, birthMere, allCitoyens, allActesNational),
    [birthNom, birthPrenom, birthMere, allCitoyens, allActesNational]
  );

  const birthDeadline = useMemo(() => computeDeadlineInfo(birthDate, 90), [birthDate]);

  const birthActes = actesOfMairie.filter((a) => a.type === 'NAISSANCE');
  const maxMonthNaiss = Math.max(1, ...mairie.historiqueMensuel.map((h) => h.naissances));

  const handleBirthSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (duplicateCheck && !ignoreDuplicate) return;

    const result = onTakeBirthAct({
      nom: birthNom.trim(),
      prenom: birthPrenom.trim(),
      sexe: birthSexe,
      dateNaissance: birthDate,
      lieuNaissance: birthLieu.trim(),
      nomPere: birthPere.trim(),
      nomMere: birthMere.trim(),
      declarantNom: birthDeclarant.trim() || birthPere.trim(),
      declarantTelephone: birthTel.trim() || '677000000',
      signerImmediatement: signImmediately,
    });

    if (result.acte) {
      setBirthSuccess(
        `Acte de naissance ${result.acte.numeroNational} signé et publié avec QR code.`
      );
    } else if (result.declaration) {
      setBirthSuccess(
        `Déclaration ${result.declaration.reference} enregistrée et transmise à vos agents.`
      );
    }

    setBirthNom('');
    setBirthPrenom('');
    setBirthPere('');
    setBirthMere('');
    setBirthDeclarant('');
    setBirthTel('');
    setIgnoreDuplicate(false);
    setShowBirthModal(false);
  };

  const DEFAULT_SPACE_NAMES: Record<
    Exclude<UserRole, 'SUPER_ADMIN' | 'MAIRE' | 'DECLARANT'>,
    string
  > = {
    CONSEIL: 'Espace Conseil municipal',
    CHEF_BUREAU: 'Bureau central d’état civil',
    SECRETAIRE: 'Espace Secrétaire d’état civil',
    OFFICIER: 'Espace Officier d’état civil',
    PRO_SANTE: 'Maternité / Formation sanitaire',
    AGENT_NUMERISATION: 'Espace Numérisation & Archives',
    AGENT_GUICHET: 'Espace Guichet communal',
  };

  const handleAgentSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!agentNom.trim()) return;
    const finalEspace = agentEspaceNom.trim() || DEFAULT_SPACE_NAMES[agentRole];
    const created = onCreateAgent({
      nomComplet: agentNom.trim(),
      role: agentRole,
      espaceNom: finalEspace,
      email:
        agentEmail.trim() ||
        `${agentNom.toLowerCase().replace(/\s+/g, '.')}@${mairie.communeNom
          .toLowerCase()
          .replace(/\s+/g, '')}.cm`,
      telephone: agentTel.trim() || '677112233',
      identifiant: agentIdentifiant.trim() || undefined,
      codeAcces: agentPassword.trim() || undefined,
    });

    setAgentBanner({
      nom: created.nomComplet,
      espaceNom: created.espaceNom || finalEspace,
      role: getRoleLabel(created.role),
      identifiant: created.identifiant,
      codeAcces: created.codeAcces,
    });

    setAgentNom('');
    setAgentEmail('');
    setAgentTel('');
    setAgentIdentifiant('');
    setAgentPassword('');
    setShowAgentModal(false);
  };

  const filteredOtherMairies = useMemo(() => {
    const q = mairieSearch.trim().toLowerCase();
    return otherMairies.filter((m) => {
      if (!q) return true;
      return (
        m.nom.toLowerCase().includes(q) ||
        m.communeNom.toLowerCase().includes(q) ||
        m.regionNom.toLowerCase().includes(q) ||
        m.espacesNoms.some((e) => e.toLowerCase().includes(q))
      );
    });
  }, [otherMairies, mairieSearch]);

  const activeTargetMairie =
    otherMairies.find((m) => m.id === selectedOtherMairieId) || otherMairies[0] || null;

  const activeConversation = useMemo(() => {
    if (!activeTargetMairie) return [];
    return messagesOfMairie.filter(
      (msg) =>
        (msg.fromMairieId === mairie.id && msg.toMairieId === activeTargetMairie.id) ||
        (msg.fromMairieId === activeTargetMairie.id && msg.toMairieId === mairie.id)
    );
  }, [messagesOfMairie, mairie.id, activeTargetMairie]);

  const handleSendChatSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!activeTargetMairie || !draftMessage.trim()) return;
    onSendMessageToMairie(activeTargetMairie.id, draftMessage.trim());
    setDraftMessage('');
  };

  return (
    <div className="space-y-8">
      {/* En-tête cloisonné sobre */}
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs font-medium text-blue-700">
            <Lock className="h-3.5 w-3.5" />
            <span>
              {mairie.codeMairie} · {mairie.regionNom}
            </span>
          </div>
          <h2 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">{mairie.nom}</h2>
        </div>

        {activeTab === 'overview' && (
          <button
            type="button"
            onClick={() => setShowBirthModal(true)}
            className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0 self-start sm:self-auto"
          >
            <Plus className="h-4 w-4" />
            <span>Prendre un acte de naissance</span>
          </button>
        )}

        {activeTab === 'agents' && (
          <button
            type="button"
            onClick={() => setShowAgentModal(true)}
            className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0 self-start sm:self-auto"
          >
            <UserPlus className="h-4 w-4" />
            <span>Créer un espace</span>
          </button>
        )}
      </div>

      {/* 3 KPI essentiels bien aérés (uniquement sur mon propre espace) */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Taux d’évolution (naissances)</span>
            <TrendingUp className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-emerald-700 font-mono tabular-nums">
            {evolution.evolutionNaissancesPct >= 0 ? '+' : ''}
            {evolution.evolutionNaissancesPct} %
          </p>
          <p className="mt-1 text-xs text-slate-500">sur le mois courant</p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Actes de naissance</span>
            <Baby className="h-4 w-4 text-slate-600" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {birthActes.length}
          </p>
          <p className="mt-1 text-xs text-slate-500">
            {declarationsOfMairie.filter((d) => d.statut !== 'SIGNEE' && d.statut !== 'REJETEE').length}{' '}
            en attente d’instruction
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Espaces & comptes créés</span>
            <Users className="h-4 w-4 text-slate-600" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {agentsOfMairie.filter((a) => a.actif).length}
          </p>
          <p className="mt-1 text-xs text-slate-500">
            sur {agentsOfMairie.length} espace(s) dans {mairie.communeNom}
          </p>
        </div>
      </div>

      {/* ONGLET 1 : ACTES DE NAISSANCE DE LA MAIRIE */}
      {activeTab === 'overview' && (
        <div className="space-y-4">
          {birthSuccess && (
            <div className="p-4 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-900 flex items-center justify-between gap-3">
              <span className="inline-flex items-center gap-2 font-medium">
                <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0" />
                <span>{birthSuccess}</span>
              </span>
              <button
                type="button"
                onClick={() => setBirthSuccess(null)}
                className="font-medium underline shrink-0"
              >
                Fermer
              </button>
            </div>
          )}

          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-4 sm:px-6 py-4 border-b border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-2 sm:gap-3">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Registre communal ({actesOfMairie.length} acte(s))
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Actes établis uniquement au sein de {mairie.communeNom}
                </p>
              </div>
              <button
                type="button"
                onClick={onOpenDeclarations}
                className="text-xs font-medium text-blue-700 hover:text-blue-900 inline-flex items-center gap-1 whitespace-nowrap self-start sm:self-auto"
              >
                <span>Voir les déclarations ({declarationsOfMairie.length})</span>
                <ArrowUpRight className="h-3.5 w-3.5" />
              </button>
            </div>

            {actesOfMairie.length === 0 ? (
              <div className="p-10 text-center space-y-3">
                <p className="text-sm text-slate-500">
                  Aucun acte enregistré dans cette mairie pour le moment.
                </p>
                <button
                  type="button"
                  onClick={() => setShowBirthModal(true)}
                  className="inline-flex items-center gap-1.5 rounded-md bg-blue-700 px-4 py-2 text-xs font-medium text-white hover:bg-blue-800"
                >
                  <Plus className="h-3.5 w-3.5" />
                  <span>Prendre le premier acte de naissance</span>
                </button>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                      <th className="py-3 px-5">N° National</th>
                      <th className="py-3 px-5">Titulaire</th>
                      <th className="py-3 px-5">Date</th>
                      <th className="py-3 px-5">Statut</th>
                      <th className="py-3 px-5 text-right">Document</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-sm">
                    {actesOfMairie.map((a) => (
                      <tr key={a.id} className="hover:bg-slate-50">
                        <td className="py-3.5 px-5 font-mono text-xs text-slate-800 whitespace-nowrap">
                          {a.numeroNational}
                        </td>
                        <td className="py-3.5 px-5">
                          <div className="font-medium text-slate-900">
                            {a.titulaireNom} {a.titulairePrenom}
                          </div>
                          <div className="text-xs text-slate-500">
                            {a.type} · Signé par {a.signature.officierNom}
                          </div>
                        </td>
                        <td className="py-3.5 px-5 font-mono text-xs text-slate-600 whitespace-nowrap">
                          {a.dateEtablissement}
                        </td>
                        <td className="py-3.5 px-5 text-xs font-medium whitespace-nowrap">
                          <span
                            className={
                              a.statut === 'REVOQUE' ? 'text-red-700' : 'text-emerald-700'
                            }
                          >
                            {a.statut === 'REVOQUE'
                              ? 'Révoqué'
                              : a.statut === 'RECONSTITUE'
                              ? 'Reconstitué'
                              : 'Actif'}
                          </span>
                        </td>
                        <td className="py-3.5 px-5 text-right whitespace-nowrap">
                          <button
                            type="button"
                            onClick={() => onPreviewActe(a)}
                            className="text-xs font-medium text-blue-700 hover:text-blue-900 px-3 py-1.5 rounded border border-blue-200"
                          >
                            Ouvrir A4 / QR
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {/* ONGLET 2 : ESPACES & COMPTES DE LA MAIRIE (Conseil, Secrétaire, Officier, Archives, Guichet) */}
      {activeTab === 'agents' && (
        <div className="space-y-4">
          {agentBanner && (
            <div className="p-4 rounded-lg bg-emerald-50 border border-emerald-200 flex flex-col sm:flex-row sm:items-center justify-between gap-3 text-xs text-emerald-900">
              <div>
                <p className="font-semibold text-sm">
                  {agentBanner.espaceNom} prêt · {agentBanner.nom} ({agentBanner.role})
                </p>
                <p className="font-mono mt-1">
                  Identifiant : <strong>{agentBanner.identifiant}</strong> · Code :{' '}
                  <strong>{agentBanner.codeAcces}</strong>
                </p>
              </div>
              <button
                type="button"
                onClick={() => setAgentBanner(null)}
                className="font-medium underline self-start sm:self-center"
              >
                Fermer
              </button>
            </div>
          )}

          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-6 py-4 border-b border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Espaces de {mairie.communeNom} ({agentsOfMairie.length})
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Créez les espaces de votre mairie (Conseil municipal, Secrétaire, Officier,
                  Archives, Guichet).
                </p>
              </div>
            </div>

            {agentsOfMairie.length === 0 ? (
              <div className="p-10 text-center space-y-3">
                <p className="text-sm text-slate-500">
                  Aucun espace créé dans cette mairie pour le moment.
                </p>
                <button
                  type="button"
                  onClick={() => setShowAgentModal(true)}
                  className="inline-flex items-center gap-1.5 rounded-md bg-blue-700 px-4 py-2 text-xs font-medium text-white hover:bg-blue-800"
                >
                  <UserPlus className="h-3.5 w-3.5" />
                  <span>Créer le premier espace</span>
                </button>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                      <th className="py-3 px-5">Espace & responsable</th>
                      <th className="py-3 px-5">Identifiant</th>
                      <th className="py-3 px-5">Code</th>
                      <th className="py-3 px-5">Statut</th>
                      <th className="py-3 px-5 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-sm">
                    {agentsOfMairie.map((agt) => (
                      <tr key={agt.id} className="hover:bg-slate-50">
                        <td className="py-3.5 px-5">
                          <div className="font-semibold text-slate-900">
                            {agt.espaceNom || getRoleLabel(agt.role)}
                          </div>
                          <div className="text-xs text-slate-500">
                            {agt.nomComplet} · {getRoleLabel(agt.role)}
                          </div>
                        </td>
                        <td className="py-3.5 px-5 font-mono text-xs text-slate-800">
                          {agt.identifiant}
                        </td>
                        <td className="py-3.5 px-5 font-mono text-xs text-slate-500">
                          {agt.codeAcces}
                        </td>
                        <td className="py-3.5 px-5 text-xs font-medium whitespace-nowrap">
                          <span className={agt.actif ? 'text-emerald-700' : 'text-red-700'}>
                            {agt.actif ? 'Actif' : 'Désactivé'}
                          </span>
                        </td>
                        <td className="py-3.5 px-5 text-right whitespace-nowrap">
                          <div className="inline-flex items-center gap-2">
                            <button
                              type="button"
                              onClick={() => {
                                const res = onResetAgentCode(agt.id);
                                if (res) {
                                  setAgentBanner({
                                    nom: res.agent.nomComplet,
                                    espaceNom:
                                      res.agent.espaceNom || getRoleLabel(res.agent.role),
                                    role: getRoleLabel(res.agent.role),
                                    identifiant: res.agent.identifiant,
                                    codeAcces: res.nouveauCode,
                                  });
                                }
                              }}
                              className="inline-flex items-center gap-1 text-xs text-slate-700 hover:text-slate-900 px-2.5 py-1.5 rounded border border-slate-200"
                            >
                              <RefreshCw className="h-3 w-3" />
                              <span>Nouveau code</span>
                            </button>
                            <button
                              type="button"
                              onClick={() => onToggleAgentActive(agt.id)}
                              className="text-xs text-slate-700 hover:text-slate-900 px-2.5 py-1.5 rounded border border-slate-200"
                            >
                              {agt.actif ? 'Désactiver' : 'Activer'}
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {/* ONGLET 3 : TAUX D'ÉVOLUTION DE LA MAIRIE */}
      {activeTab === 'evolution' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          <div className="lg:col-span-7 bg-white border border-slate-200 rounded-lg p-6 space-y-5">
            <div className="flex items-center justify-between pb-4 border-b border-slate-100">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Évolution mensuelle ({mairie.communeNom})
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Progression des naissances enregistrées sur 6 mois
                </p>
              </div>
              <span className="font-mono text-xs font-semibold text-emerald-700 tabular-nums">
                {evolution.evolutionNaissancesPct >= 0 ? '+' : ''}
                {evolution.evolutionNaissancesPct} % ce mois
              </span>
            </div>

            <div className="grid grid-cols-6 gap-1.5 sm:gap-3 items-end h-52 pt-4">
              {mairie.historiqueMensuel.map((m, idx) => {
                const hNaiss = Math.round((m.naissances / maxMonthNaiss) * 100);
                const prevNaiss =
                  idx > 0 ? mairie.historiqueMensuel[idx - 1].naissances : m.naissances;
                const deltaPct =
                  idx > 0 ? Math.round(((m.naissances - prevNaiss) / prevNaiss) * 100) : 0;

                return (
                  <div
                    key={m.mois}
                    className="flex flex-col items-center justify-end gap-1.5 sm:gap-2 h-full min-w-0"
                  >
                    <span className="font-mono text-[10px] sm:text-[11px] text-emerald-700 tabular-nums">
                      {idx > 0 ? `+${deltaPct}%` : 'Base'}
                    </span>
                    <div className="w-full flex items-end justify-center h-32">
                      <div
                        className="w-5 sm:w-8 bg-blue-700 rounded-t-sm"
                        style={{ height: `${Math.max(12, hNaiss)}%` }}
                      />
                    </div>
                    <div className="text-center">
                      <p className="text-[11px] sm:text-xs font-medium text-slate-800">{m.mois}</p>
                      <p className="font-mono text-[10px] sm:text-[11px] text-slate-500 tabular-nums">
                        {m.naissances}
                      </p>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="lg:col-span-5 bg-white border border-slate-200 rounded-lg p-6 space-y-4">
            <div className="pb-3 border-b border-slate-100">
              <h3 className="text-base font-semibold text-slate-900">
                Performance communale
              </h3>
            </div>

            <div className="space-y-4 text-sm">
              <div className="flex items-center justify-between py-2 border-b border-slate-100">
                <div>
                  <p className="font-medium text-slate-800">Délai moyen de signature</p>
                  <p className="text-xs text-slate-500">De la déclaration à l’acte signé</p>
                </div>
                <div className="text-right font-mono tabular-nums">
                  <p className="font-semibold text-slate-900">{evolution.delaiMoyenActuel} j</p>
                  <p className="text-xs text-emerald-700">{evolution.evolutionDelaiJours} j</p>
                </div>
              </div>

              <div className="flex items-center justify-between py-2 border-b border-slate-100">
                <div>
                  <p className="font-medium text-slate-800">Déclarations tardives</p>
                  <p className="text-xs text-slate-500">Au-delà du délai légal de 90 j</p>
                </div>
                <div className="text-right font-mono tabular-nums">
                  <p className="font-semibold text-slate-900">{evolution.tauxTardifActuel} %</p>
                  <p className="text-xs text-emerald-700">{evolution.evolutionTardifPts} pts</p>
                </div>
              </div>

              <div className="flex items-center justify-between py-2">
                <div>
                  <p className="font-medium text-slate-800">Numérisation des archives</p>
                  <p className="text-xs text-slate-500">
                    {mairie.actesNumerisesBase + actesOfMairie.length} /{' '}
                    {mairie.objectifNumerisation} actes
                  </p>
                </div>
                <p className="font-mono font-semibold text-emerald-800 tabular-nums">
                  {evolution.numerisationPct} %
                </p>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ONGLET 4 : NOMS DES AUTRES MAIRIES & DISCUSSION INTER-MAIRIES */}
      {activeTab === 'messagerie' && (
        <div className="space-y-4">
          <div className="bg-blue-50 border border-blue-200 rounded-lg px-4 py-3 flex items-start gap-2.5 text-xs text-blue-900">
            <Lock className="h-4 w-4 text-blue-700 shrink-0 mt-0.5" />
            <span>
              Vous voyez uniquement les noms des autres mairies et de leurs espaces. Aucune donnée
              interne (actes, déclarations ou statistiques) n’est accessible, mais vous pouvez
              discuter directement avec elles.
            </span>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
            {/* Liste des noms des autres mairies */}
            <div className="lg:col-span-5 bg-white border border-slate-200 rounded-lg overflow-hidden flex flex-col">
              <div className="p-4 border-b border-slate-200 space-y-2.5">
                <div className="flex items-center justify-between">
                  <h3 className="text-sm font-semibold text-slate-900">
                    Autres mairies ({otherMairies.length})
                  </h3>
                  <Building2 className="h-4 w-4 text-slate-400" />
                </div>
                <div className="relative">
                  <Search className="h-3.5 w-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="search"
                    value={mairieSearch}
                    onChange={(e) => setMairieSearch(e.target.value)}
                    placeholder="Chercher une mairie ou un espace..."
                    className="w-full rounded-md border border-slate-200 pl-8 pr-3 py-1.5 text-xs text-slate-800 focus:border-blue-700 focus:outline-none"
                  />
                </div>
              </div>

              <div className="divide-y divide-slate-100 max-h-[420px] overflow-y-auto">
                {filteredOtherMairies.map((om) => {
                  const isSelected = activeTargetMairie?.id === om.id;
                  const threadCount = messagesOfMairie.filter(
                    (msg) =>
                      (msg.fromMairieId === mairie.id && msg.toMairieId === om.id) ||
                      (msg.fromMairieId === om.id && msg.toMairieId === mairie.id)
                  ).length;

                  return (
                    <button
                      key={om.id}
                      type="button"
                      onClick={() => setSelectedOtherMairieId(om.id)}
                      className={`w-full text-left px-4 py-3.5 transition-colors ${
                        isSelected ? 'bg-blue-50/70' : 'hover:bg-slate-50'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-2">
                        <div className="min-w-0">
                          <p
                            className={`text-sm font-semibold truncate ${
                              isSelected ? 'text-blue-800' : 'text-slate-900'
                            }`}
                          >
                            {om.nom}
                          </p>
                          <p className="text-xs text-slate-500 mt-0.5">
                            {om.communeNom} · {om.regionNom}
                          </p>
                        </div>
                        {threadCount > 0 && (
                          <span className="font-mono text-[11px] font-semibold text-blue-700 shrink-0">
                            {threadCount} msg
                          </span>
                        )}
                      </div>
                      {om.espacesNoms.length > 0 && (
                        <p className="mt-1.5 text-[11px] text-slate-500 truncate">
                          Espaces : {om.espacesNoms.join(' · ')}
                        </p>
                      )}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Fil de discussion avec la mairie sélectionnée */}
            <div className="lg:col-span-7 bg-white border border-slate-200 rounded-lg overflow-hidden flex flex-col min-h-[440px]">
              {activeTargetMairie ? (
                <>
                  <div className="px-5 py-4 border-b border-slate-200 flex items-center justify-between gap-3">
                    <div className="min-w-0">
                      <div className="flex items-center gap-2">
                        <MessageSquare className="h-4 w-4 text-blue-700 shrink-0" />
                        <h3 className="text-sm font-semibold text-slate-900 truncate">
                          {activeTargetMairie.nom}
                        </h3>
                      </div>
                      <p className="text-xs text-slate-500 mt-0.5 truncate">
                        {activeTargetMairie.communeNom} · {activeTargetMairie.regionNom}
                      </p>
                    </div>
                    <span className="text-[11px] text-slate-500 whitespace-nowrap">
                      Noms uniquement
                    </span>
                  </div>

                  <div className="flex-1 p-5 space-y-3 overflow-y-auto max-h-[340px] bg-slate-50/50">
                    {activeConversation.length === 0 ? (
                      <div className="h-full flex flex-col items-center justify-center text-center py-10">
                        <p className="text-sm font-medium text-slate-700">
                          Aucun message échangé avec {activeTargetMairie.communeNom}
                        </p>
                        <p className="text-xs text-slate-500 mt-1">
                          Envoyez un message ci-dessous pour démarrer la discussion.
                        </p>
                      </div>
                    ) : (
                      activeConversation.map((msg) => {
                        const isMine = msg.fromMairieId === mairie.id;
                        return (
                          <div
                            key={msg.id}
                            className={`flex flex-col ${isMine ? 'items-end' : 'items-start'}`}
                          >
                            <div
                              className={`max-w-[85%] rounded-xl px-4 py-2.5 text-sm ${
                                isMine
                                  ? 'bg-blue-700 text-white'
                                  : 'bg-white border border-slate-200 text-slate-900'
                              }`}
                            >
                              <p
                                className={`text-[11px] font-medium mb-1 ${
                                  isMine ? 'text-blue-100' : 'text-slate-500'
                                }`}
                              >
                                {msg.fromAuteurNom} · {msg.fromMairieNom}
                              </p>
                              <p className="leading-relaxed">{msg.contenu}</p>
                            </div>
                            <span className="text-[10px] font-mono text-slate-400 mt-1 px-1">
                              {msg.horodatage}
                            </span>
                          </div>
                        );
                      })
                    )}
                  </div>

                  <form
                    onSubmit={handleSendChatSubmit}
                    className="p-4 border-t border-slate-200 bg-white flex items-center gap-2.5"
                  >
                    <input
                      type="text"
                      required
                      value={draftMessage}
                      onChange={(e) => setDraftMessage(e.target.value)}
                      placeholder={`Écrire un message à ${activeTargetMairie.communeNom}...`}
                      className="flex-1 rounded-md border border-slate-200 px-3.5 py-2.5 text-sm text-slate-900 focus:border-blue-700 focus:outline-none"
                    />
                    <button
                      type="submit"
                      className="inline-flex items-center gap-1.5 rounded-md bg-blue-700 hover:bg-blue-800 px-4 py-2.5 text-sm font-medium text-white transition-colors whitespace-nowrap shrink-0"
                    >
                      <Send className="h-4 w-4" />
                      <span>Envoyer</span>
                    </button>
                  </form>
                </>
              ) : (
                <div className="p-8 text-center text-sm text-slate-500">
                  Aucune autre mairie disponible.
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* MODAL PRENDRE UN ACTE DE NAISSANCE */}
      {showBirthModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-xl my-4 sm:my-8 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Prendre un acte de naissance
                </h3>
                <p className="text-xs text-slate-500">{mairie.nom}</p>
              </div>
              <button
                type="button"
                onClick={() => setShowBirthModal(false)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleBirthSubmit} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom de l’enfant
                  </label>
                  <input
                    type="text"
                    required
                    value={birthNom}
                    onChange={(e) => setBirthNom(e.target.value)}
                    placeholder="Ex : Ndongo"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Prénom(s)
                  </label>
                  <input
                    type="text"
                    required
                    value={birthPrenom}
                    onChange={(e) => setBirthPrenom(e.target.value)}
                    placeholder="Ex : Samuel"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Date de naissance
                  </label>
                  <input
                    type="date"
                    required
                    value={birthDate}
                    onChange={(e) => setBirthDate(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">Sexe</label>
                  <select
                    value={birthSexe}
                    onChange={(e) => setBirthSexe(e.target.value as 'M' | 'F')}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="M">Masculin</option>
                    <option value="F">Féminin</option>
                  </select>
                </div>
              </div>

              {birthDeadline.niveau !== 'NOMINAL' && (
                <div className="p-2.5 rounded border border-amber-200 bg-amber-50 text-xs text-amber-900 flex items-center gap-2">
                  <AlertTriangle className="h-4 w-4 text-amber-700 shrink-0" />
                  <span>Délai légal 90 j : {birthDeadline.label}</span>
                </div>
              )}

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Lieu de naissance
                </label>
                <input
                  type="text"
                  required
                  value={birthLieu}
                  onChange={(e) => setBirthLieu(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom du père
                  </label>
                  <input
                    type="text"
                    required
                    value={birthPere}
                    onChange={(e) => setBirthPere(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom de la mère
                  </label>
                  <input
                    type="text"
                    required
                    value={birthMere}
                    onChange={(e) => setBirthMere(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
              </div>

              {duplicateCheck && (
                <div className="p-3 rounded-md border border-amber-300 bg-amber-50 text-xs text-amber-900 space-y-1.5">
                  <p className="font-semibold">
                    Doublon potentiel ({duplicateCheck.scoreSimilarite} %)
                  </p>
                  <p>{duplicateCheck.resume}</p>
                  <label className="inline-flex items-center gap-2 font-medium cursor-pointer">
                    <input
                      type="checkbox"
                      checked={ignoreDuplicate}
                      onChange={(e) => setIgnoreDuplicate(e.target.checked)}
                    />
                    <span>Confirmer qu’il s’agit d’une personne distincte</span>
                  </label>
                </div>
              )}

              <label className="flex items-center gap-2 text-xs text-slate-700 pt-1 cursor-pointer">
                <input
                  type="checkbox"
                  checked={signImmediately}
                  onChange={(e) => setSignImmediately(e.target.checked)}
                  className="rounded border-slate-300 text-blue-700"
                />
                <span>Signer électroniquement tout de suite (certificat X.509)</span>
              </label>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowBirthModal(false)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  disabled={Boolean(duplicateCheck && !ignoreDuplicate)}
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md disabled:opacity-40"
                >
                  {signImmediately ? 'Établir et signer' : 'Transmettre aux agents'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL CRÉER UN ESPACE / COMPTE DANS SA MAIRIE */}
      {showAgentModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-md my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div className="flex items-center gap-2">
                <UserPlus className="h-4 w-4 text-blue-700" />
                <h3 className="text-base font-semibold text-slate-900">
                  Créer un espace ({mairie.communeNom})
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setShowAgentModal(false)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleAgentSubmit} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Type d’espace / Rôle
                </label>
                <select
                  value={agentRole}
                  onChange={(e) => {
                    const nextRole = e.target.value as Exclude<
                      UserRole,
                      'SUPER_ADMIN' | 'MAIRE' | 'DECLARANT'
                    >;
                    setAgentRole(nextRole);
                    setAgentEspaceNom(DEFAULT_SPACE_NAMES[nextRole]);
                  }}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  <option value="CONSEIL">Espace Conseil municipal</option>
                  <option value="CHEF_BUREAU">Espace Chef de bureau d’état civil</option>
                  <option value="SECRETAIRE">Espace Secrétaire d’état civil</option>
                  <option value="OFFICIER">Espace Officier d’état civil</option>
                  <option value="PRO_SANTE">Espace Professionnel de santé (Maternité)</option>
                  <option value="AGENT_NUMERISATION">Espace Numérisation & Archives</option>
                  <option value="AGENT_GUICHET">Espace Guichet communal</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom de l’espace dans la mairie
                </label>
                <input
                  type="text"
                  required
                  value={agentEspaceNom}
                  onChange={(e) => setAgentEspaceNom(e.target.value)}
                  placeholder="Ex : Espace Conseil municipal, Secrétariat central..."
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom complet du responsable
                </label>
                <input
                  type="text"
                  required
                  value={agentNom}
                  onChange={(e) => setAgentNom(e.target.value)}
                  placeholder="Ex : Sandrine Mballa"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  E-mail professionnel
                </label>
                <input
                  type="email"
                  value={agentEmail}
                  onChange={(e) => setAgentEmail(e.target.value)}
                  placeholder="espace@mairie.cm"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Téléphone
                </label>
                <input
                  type="tel"
                  value={agentTel}
                  onChange={(e) => setAgentTel(e.target.value)}
                  placeholder="6XXXXXXXX"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 border-t border-slate-100">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Identifiant (optionnel)
                  </label>
                  <input
                    type="text"
                    value={agentIdentifiant}
                    onChange={(e) => setAgentIdentifiant(e.target.value)}
                    placeholder="Auto-généré si vide"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Mot de passe initial
                  </label>
                  <input
                    type="text"
                    value={agentPassword}
                    onChange={(e) => setAgentPassword(e.target.value)}
                    placeholder="Auto-généré si vide"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowAgentModal(false)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                >
                  Créer le compte agent
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
