import React, { useMemo, useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  CloudOff,
  FileCheck2,
  FileText,
  HelpCircle,
  Paperclip,
  Plus,
  RefreshCw,
  Search,
  ShieldCheck,
  WifiOff,
  X,
  XCircle,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  Citoyen,
  Declaration,
  DeclarationStatus,
  MairieTenant,
  PieceJointe,
  UtilisateurSysteme,
} from '../types/etatCivil';
import {
  getActeTypeLabel,
  getDeclarationStatutLabel,
} from '../services/etatCivilApi';
import {
  computeDeadlineInfo,
  detectDuplicateCitizen,
} from '../services/mockBackend';

interface DeclarationsViewProps {
  declarations: Declaration[];
  mairies: MairieTenant[];
  citoyens: Citoyen[];
  actes: ActeEtatCivil[];
  activeUser: UtilisateurSysteme;
  initialOpenCreateModal?: boolean;
  initialInspectId?: string | null;
  onCloseExternalModals: () => void;
  onCreateDeclaration: (
    payload: Omit<Declaration, 'id' | 'reference' | 'statut'>,
    saveOffline?: boolean
  ) => void;
  onSyncOfflineDeclarations: () => void;
  onSecretaryApprove: (
    declarationId: string,
    notes: string,
    routeToChefBureau?: boolean
  ) => void;
  onRequestComplement: (declarationId: string, motif: string) => void;
  onResubmitWithFiles: (declarationId: string, newFiles: PieceJointe[]) => void;
  onChefValidatePrepared: (declarationId: string) => void;
  onRejectDeclaration: (declarationId: string, motif: string) => void;
  onOfficerSign: (declarationId: string) => void;
  onViewActeById: (acteId: string) => void;
}

const STATUS_TABS: Array<{ id: 'TOUS' | DeclarationStatus; label: string }> = [
  { id: 'TOUS', label: 'Toutes' },
  { id: 'HORS_LIGNE', label: 'Hors ligne' },
  { id: 'SOUMISE', label: 'Soumises' },
  { id: 'COMPLEMENT_REQUIS', label: 'Compléments' },
  { id: 'ACTE_PREPARE', label: 'Actes préparés' },
  { id: 'VALIDEE', label: 'À signer' },
  { id: 'SIGNEE', label: 'Signées' },
  { id: 'REJETEE', label: 'Rejetées' },
];

export const DeclarationsView: React.FC<DeclarationsViewProps> = ({
  declarations,
  mairies,
  citoyens,
  actes,
  activeUser,
  initialOpenCreateModal = false,
  initialInspectId = null,
  onCloseExternalModals,
  onCreateDeclaration,
  onSyncOfflineDeclarations,
  onSecretaryApprove,
  onRequestComplement,
  onResubmitWithFiles,
  onChefValidatePrepared,
  onRejectDeclaration,
  onOfficerSign,
  onViewActeById,
}) => {
  const [statusFilter, setStatusFilter] = useState<'TOUS' | DeclarationStatus>('TOUS');
  const [typeFilter, setTypeFilter] = useState<'TOUS' | ActeType>('TOUS');
  const [searchQuery, setSearchQuery] = useState('');

  const [showCreateModal, setShowCreateModal] = useState(initialOpenCreateModal);
  const [inspectedId, setInspectedId] = useState<string | null>(initialInspectId);

  React.useEffect(() => {
    if (initialOpenCreateModal) setShowCreateModal(true);
  }, [initialOpenCreateModal]);

  React.useEffect(() => {
    if (initialInspectId) setInspectedId(initialInspectId);
  }, [initialInspectId]);

  const defaultType: ActeType =
    activeUser.role === 'DECLARANT' ? 'MARIAGE' : 'NAISSANCE';

  const [formType, setFormType] = useState<ActeType>(defaultType);
  const [formMairieId, setFormMairieId] = useState(mairies[0]?.id || 'mairie-yde1');
  const [formDateEvt, setFormDateEvt] = useState('2026-11-22');
  const [formNom, setFormNom] = useState('');
  const [formPrenom, setFormPrenom] = useState('');
  const [formSexe, setFormSexe] = useState<'M' | 'F'>('M');
  const [formLieu, setFormLieu] = useState('');
  const [formPere, setFormPere] = useState('');
  const [formMere, setFormMere] = useState('');
  const [formConjoint, setFormConjoint] = useState('');
  const [formRegime, setFormRegime] = useState('Communauté de biens · Monogamie');
  const [formCauseDeces, setFormCauseDeces] = useState('');
  const [formDeclarantNom, setFormDeclarantNom] = useState(
    activeUser.role === 'PRO_SANTE' || activeUser.role === 'DECLARANT'
      ? activeUser.nomComplet
      : ''
  );
  const [formDeclarantQualite, setFormDeclarantQualite] = useState(
    activeUser.role === 'PRO_SANTE'
      ? 'Professionnel de santé'
      : activeUser.role === 'DECLARANT'
      ? 'Déclarant / Citoyen'
      : 'Parent / Déclarant légal'
  );
  const [formDeclarantTel, setFormDeclarantTel] = useState(activeUser.telephone || '');
  const [formFiles, setFormFiles] = useState<PieceJointe[]>([]);
  const [saveOffline, setSaveOffline] = useState(false);
  const [ignoreDuplicate, setIgnoreDuplicate] = useState(false);
  const [fileError, setFileError] = useState('');

  const [secretaryNotes, setSecretaryNotes] = useState('');
  const [complementMotif, setComplementMotif] = useState('');
  const [showComplementBox, setShowComplementBox] = useState(false);
  const [resubmitFiles, setResubmitFiles] = useState<PieceJointe[]>([]);
  const [rejectReason, setRejectReason] = useState('');
  const [showRejectBox, setShowRejectBox] = useState(false);
  const [signaturePin, setSignaturePin] = useState('');
  const [pinError, setPinError] = useState('');

  React.useEffect(() => {
    if (mairies[0] && !mairies.some((m) => m.id === formMairieId)) {
      setFormMairieId(mairies[0].id);
    }
  }, [mairies, formMairieId]);

  const inspectedDeclaration = useMemo(
    () => declarations.find((d) => d.id === inspectedId) || null,
    [declarations, inspectedId]
  );

  React.useEffect(() => {
    if (inspectedDeclaration) {
      setSecretaryNotes(inspectedDeclaration.notesSecretaire || '');
      setShowRejectBox(false);
      setRejectReason('');
      setShowComplementBox(false);
      setComplementMotif('');
      setResubmitFiles([]);
      setSignaturePin('');
      setPinError('');
    }
  }, [inspectedDeclaration]);

  const liveDuplicate = useMemo(
    () => detectDuplicateCitizen(formNom, formPrenom, formMere, citoyens, actes),
    [formNom, formPrenom, formMere, citoyens, actes]
  );

  const formDeadlineInfo = useMemo(() => {
    const legalDays = formType === 'NAISSANCE' ? 90 : 30;
    return computeDeadlineInfo(formDateEvt, legalDays);
  }, [formDateEvt, formType]);

  const offlineQueueCount = useMemo(
    () => declarations.filter((d) => d.statut === 'HORS_LIGNE').length,
    [declarations]
  );

  const filteredDeclarations = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return declarations.filter((d) => {
      if (statusFilter !== 'TOUS' && d.statut !== statusFilter) return false;
      if (typeFilter !== 'TOUS' && d.type !== typeFilter) return false;
      if (!q) return true;
      return (
        d.reference.toLowerCase().includes(q) ||
        d.citoyenPrincipal.nom.toLowerCase().includes(q) ||
        d.citoyenPrincipal.prenom.toLowerCase().includes(q) ||
        d.mairieNom.toLowerCase().includes(q)
      );
    });
  }, [declarations, statusFilter, typeFilter, searchQuery]);

  const handleFileAttach = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files) return;
    const added: PieceJointe[] = Array.from(files).map((f, idx) => ({
      id: `pj-${Date.now()}-${idx}`,
      nom: f.name,
      type: f.type || 'application/pdf',
      tailleKo: Math.max(12, Math.round(f.size / 1024)),
    }));
    setFormFiles((prev) => [...prev, ...added]);
    setFileError('');
  };

  const handleResubmitFileAttach = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files) return;
    const added: PieceJointe[] = Array.from(files).map((f, idx) => ({
      id: `pj-comp-${Date.now()}-${idx}`,
      nom: f.name,
      type: f.type || 'application/pdf',
      tailleKo: Math.max(12, Math.round(f.size / 1024)),
    }));
    setResubmitFiles((prev) => [...prev, ...added]);
  };

  const resetForm = () => {
    setFormNom('');
    setFormPrenom('');
    setFormLieu('');
    setFormPere('');
    setFormMere('');
    setFormConjoint('');
    setFormCauseDeces('');
    setFormFiles([]);
    setSaveOffline(false);
    setIgnoreDuplicate(false);
    setFileError('');
  };

  const handleSubmitNew = (e: React.FormEvent) => {
    e.preventDefault();
    const mairie = mairies.find((m) => m.id === formMairieId) || mairies[0];
    if (!mairie) return;

    if ((formType === 'MARIAGE' || formType === 'DECES') && formFiles.length === 0) {
      setFileError(
        'Conformément au workflow, les pièces numérisées sont obligatoires pour un mariage ou un décès.'
      );
      return;
    }

    const canSaveOffline =
      formType === 'NAISSANCE' &&
      (activeUser.role === 'PRO_SANTE' ||
        activeUser.role === 'SECRETAIRE' ||
        activeUser.role === 'CHEF_BUREAU') &&
      saveOffline;

    onCreateDeclaration(
      {
        mairieId: mairie.id,
        mairieNom: mairie.nom,
        regionNom: mairie.regionNom,
        type: formType,
        source:
          activeUser.role === 'PRO_SANTE'
            ? 'FORMATION_SANITAIRE_MOBILE'
            : activeUser.role === 'DECLARANT'
            ? 'PORTAIL_DECLARANT'
            : 'GUICHET_MAIRIE',
        formationSanitaireNom:
          activeUser.role === 'PRO_SANTE' ? activeUser.espaceNom || 'Formation sanitaire' : undefined,
        horsLigne: canSaveOffline,
        dateEvenement: formDateEvt,
        dateDeclaration: '2026-11-30',
        delaiLegalJours: formType === 'NAISSANCE' ? 90 : 30,
        citoyenPrincipal: {
          nom: formNom.trim(),
          prenom: formPrenom.trim(),
          sexe: formSexe,
          lieuEvenement: formLieu.trim() || mairie.communeNom,
          nomPere: formPere.trim(),
          nomMere: formMere.trim(),
          conjointNom: formType === 'MARIAGE' ? formConjoint.trim() : undefined,
          regimeMatrimonial: formType === 'MARIAGE' ? formRegime : undefined,
          causeDeces: formType === 'DECES' ? formCauseDeces.trim() : undefined,
        },
        declarantNom: formDeclarantNom.trim() || activeUser.nomComplet,
        declarantQualite: formDeclarantQualite.trim(),
        declarantTelephone: formDeclarantTel.trim() || '677000000',
        piecesJointes:
          formFiles.length > 0
            ? formFiles
            : [
                {
                  id: `pj-auto-${Date.now()}`,
                  nom: `justificatif_${formType.toLowerCase()}.pdf`,
                  type: 'application/pdf',
                  tailleKo: 245,
                },
              ],
        doublonDetecte: liveDuplicate && !ignoreDuplicate ? liveDuplicate : undefined,
      },
      canSaveOffline
    );

    resetForm();
    setShowCreateModal(false);
    onCloseExternalModals();
  };

  const handleSignSubmit = () => {
    if (!inspectedDeclaration) return;
    if (signaturePin.trim().length < 4) {
      setPinError('Saisissez votre code PIN de certificat X.509 (ex: 1234).');
      return;
    }
    setPinError('');
    onOfficerSign(inspectedDeclaration.id);
    setInspectedId(null);
    onCloseExternalModals();
  };

  const canInstruct =
    activeUser.role === 'SECRETAIRE' ||
    activeUser.role === 'CHEF_BUREAU' ||
    activeUser.role === 'MAIRE' ||
    activeUser.role === 'OFFICIER';

  const canChefValidate =
    activeUser.role === 'CHEF_BUREAU' || activeUser.role === 'MAIRE';

  const canSign =
    activeUser.role === 'OFFICIER' ||
    activeUser.role === 'SECRETAIRE' ||
    activeUser.role === 'CHEF_BUREAU' ||
    activeUser.role === 'MAIRE';

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Déclarations · {activeUser.mairieNom}
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            {activeUser.role === 'PRO_SANTE'
              ? 'Déclaration des naissances en maternité (mode hors ligne possible) et synchronisation.'
              : activeUser.role === 'CHEF_BUREAU'
              ? 'Instruction, contrôle des actes préparés et signature électronique.'
              : activeUser.role === 'DECLARANT'
              ? 'Déclaration de mariage ou décès avec pièces numérisées et suivi des compléments.'
              : 'Réception, instruction, contrôle du Chef de bureau et signature (officier + secrétaire).'}
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowCreateModal(true)}
          className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0 self-start sm:self-auto"
        >
          <Plus className="h-4 w-4" />
          <span>
            {activeUser.role === 'PRO_SANTE'
              ? 'Déclarer une naissance'
              : 'Nouvelle déclaration'}
          </span>
        </button>
      </div>

      {/* File hors ligne synchronisable (Professionnel de santé / Secrétaire / Chef de bureau) */}
      {offlineQueueCount > 0 && (
        <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="flex items-start gap-2.5 text-xs text-amber-900">
            <WifiOff className="h-4 w-4 text-amber-700 shrink-0 mt-0.5" />
            <div>
              <p className="font-semibold">
                {offlineQueueCount} déclaration(s) de naissance enregistrée(s) hors ligne
              </p>
              <p className="mt-0.5 text-amber-800">
                Synchronisez dès que la connexion est rétablie pour soumettre ces dossiers pour
                contrôle et signature.
              </p>
            </div>
          </div>
          {(activeUser.role === 'PRO_SANTE' ||
            activeUser.role === 'SECRETAIRE' ||
            activeUser.role === 'CHEF_BUREAU' ||
            activeUser.role === 'MAIRE') && (
            <button
              type="button"
              onClick={onSyncOfflineDeclarations}
              className="inline-flex items-center gap-1.5 rounded-md bg-amber-700 hover:bg-amber-800 px-3.5 py-2 text-xs font-medium text-white whitespace-nowrap shrink-0"
            >
              <RefreshCw className="h-3.5 w-3.5" />
              <span>Synchroniser les déclarations hors ligne</span>
            </button>
          )}
        </div>
      )}

      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 bg-white border border-slate-200 rounded-lg p-3">
        <div className="flex items-center gap-1 overflow-x-auto pb-1 lg:pb-0">
          {STATUS_TABS.map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setStatusFilter(tab.id)}
              className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 ${
                statusFilter === tab.id
                  ? 'bg-slate-900 text-white'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5">
          <select
            value={typeFilter}
            onChange={(e) => setTypeFilter(e.target.value as 'TOUS' | ActeType)}
            aria-label="Filtrer par type d’acte"
            className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-700 focus:border-blue-700 focus:outline-none"
          >
            <option value="TOUS">Tous les types</option>
            <option value="NAISSANCE">Naissance</option>
            <option value="MARIAGE">Mariage</option>
            <option value="DECES">Décès</option>
          </select>

          <div className="relative">
            <Search className="h-3.5 w-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="search"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Référence, nom ou mairie..."
              className="w-full sm:w-64 rounded-md border border-slate-200 bg-white pl-8 pr-3 py-1.5 text-xs text-slate-800 placeholder:text-slate-400 focus:border-blue-700 focus:outline-none"
            />
          </div>
        </div>
      </div>

      <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
        {filteredDeclarations.length === 0 ? (
          <div className="p-10 text-center space-y-2">
            <p className="text-sm font-medium text-slate-800">
              Aucune déclaration trouvée pour ce périmètre.
            </p>
            <p className="text-xs text-slate-500">
              Modifiez les filtres ou saisissez une nouvelle déclaration.
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                  <th className="py-3 px-4">Référence</th>
                  <th className="py-3 px-4">Titulaire & type</th>
                  <th className="py-3 px-4">Provenance</th>
                  <th className="py-3 px-4">Délai légal</th>
                  <th className="py-3 px-4">Alertes / Pièces</th>
                  <th className="py-3 px-4">Statut</th>
                  <th className="py-3 px-4 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {filteredDeclarations.map((dec) => {
                  const deadline = computeDeadlineInfo(dec.dateEvenement, dec.delaiLegalJours);
                  return (
                    <tr key={dec.id} className="hover:bg-slate-50 transition-colors">
                      <td className="py-3 px-4 font-mono text-xs text-slate-800 whitespace-nowrap">
                        {dec.reference}
                      </td>
                      <td className="py-3 px-4">
                        <div className="font-medium text-slate-900">
                          {dec.citoyenPrincipal.nom} {dec.citoyenPrincipal.prenom}
                        </div>
                        <div className="text-xs text-slate-500">
                          {getActeTypeLabel(dec.type)} · {dec.dateEvenement}
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs text-slate-600">
                        <div>{dec.mairieNom}</div>
                        <div className="text-slate-400">
                          {dec.source === 'FORMATION_SANITAIRE_MOBILE'
                            ? `Mobile santé · ${dec.formationSanitaireNom || 'Maternité'}`
                            : dec.source === 'PORTAIL_DECLARANT'
                            ? 'Portail déclarant / citoyen'
                            : dec.source === 'SAISIE_MAIRE'
                            ? 'Saisie directe du Maire'
                            : 'Guichet mairie'}
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs font-mono tabular-nums whitespace-nowrap">
                        {dec.statut === 'SIGNEE' ? (
                          <span className="text-slate-400">Clôturé</span>
                        ) : (
                          <span
                            className={
                              deadline.niveau === 'HORS_DELAI'
                                ? 'text-red-700 font-semibold'
                                : deadline.niveau === 'URGENT'
                                ? 'text-amber-700 font-semibold'
                                : 'text-slate-600'
                            }
                          >
                            {deadline.label}
                          </span>
                        )}
                      </td>
                      <td className="py-3 px-4 text-xs text-slate-600 whitespace-nowrap">
                        <div className="flex flex-col gap-0.5">
                          <span>{dec.piecesJointes.length} pièce(s)</span>
                          {dec.doublonDetecte && dec.statut !== 'SIGNEE' && (
                            <span className="text-amber-700 font-medium inline-flex items-center gap-1">
                              <AlertTriangle className="h-3 w-3" />
                              Doublon potentiel ({dec.doublonDetecte.scoreSimilarite} %)
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs font-medium whitespace-nowrap">
                        <span
                          className={
                            dec.statut === 'SIGNEE'
                              ? 'text-emerald-700'
                              : dec.statut === 'REJETEE'
                              ? 'text-red-700'
                              : dec.statut === 'COMPLEMENT_REQUIS' || dec.statut === 'HORS_LIGNE'
                              ? 'text-amber-700 font-semibold'
                              : dec.statut === 'ACTE_PREPARE' || dec.statut === 'VALIDEE'
                              ? 'text-blue-700 font-semibold'
                              : 'text-slate-700'
                          }
                        >
                          {getDeclarationStatutLabel(dec.statut)}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right whitespace-nowrap">
                        {dec.statut === 'SIGNEE' && dec.acteIdGenere ? (
                          <button
                            type="button"
                            onClick={() => onViewActeById(dec.acteIdGenere!)}
                            className="text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-blue-200 hover:border-blue-700 transition-colors"
                          >
                            Voir l’acte
                          </button>
                        ) : (
                          <button
                            type="button"
                            onClick={() => setInspectedId(dec.id)}
                            className="text-xs font-medium text-slate-800 hover:text-blue-800 px-2.5 py-1.5 rounded border border-slate-200 hover:border-blue-700 transition-colors"
                          >
                            {dec.statut === 'VALIDEE' && canSign
                              ? 'Signer'
                              : dec.statut === 'ACTE_PREPARE' && canChefValidate
                              ? 'Valider acte'
                              : dec.statut === 'COMPLEMENT_REQUIS'
                              ? 'Compléter'
                              : 'Instruire'}
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showCreateModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-2xl my-4 sm:my-8 overflow-hidden shadow-xl">
            <div className="flex items-center justify-between px-6 py-4 border-b border-slate-200">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Nouvelle déclaration d’état civil
                </h3>
                <p className="text-xs text-slate-500">
                  Pièces numérisées incluses et contrôle automatique du délai légal
                </p>
              </div>
              <button
                type="button"
                onClick={() => {
                  setShowCreateModal(false);
                  onCloseExternalModals();
                }}
                className="p-1.5 text-slate-500 hover:text-slate-900 rounded"
                aria-label="Fermer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleSubmitNew} className="p-6 space-y-5 max-h-[80vh] overflow-y-auto">
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Type d’acte
                  </label>
                  <select
                    value={formType}
                    onChange={(e) => {
                      setFormType(e.target.value as ActeType);
                      setFileError('');
                    }}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="NAISSANCE">Naissance</option>
                    {activeUser.role !== 'PRO_SANTE' && (
                      <>
                        <option value="MARIAGE">Mariage</option>
                        <option value="DECES">Décès</option>
                      </>
                    )}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">Mairie</label>
                  <select
                    value={formMairieId}
                    onChange={(e) => setFormMairieId(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    {mairies.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.communeNom}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Date de l’événement
                  </label>
                  <input
                    type="date"
                    required
                    value={formDateEvt}
                    onChange={(e) => setFormDateEvt(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
              </div>

              {formDeadlineInfo.niveau !== 'NOMINAL' && (
                <div
                  className={`flex items-start gap-2.5 p-3 rounded-md border text-xs ${
                    formDeadlineInfo.niveau === 'HORS_DELAI'
                      ? 'bg-red-50 border-red-200 text-red-800'
                      : 'bg-amber-50 border-amber-200 text-amber-800'
                  }`}
                >
                  <AlertTriangle className="h-4 w-4 shrink-0 mt-0.5" />
                  <div>
                    <p className="font-semibold">Alerte délai légal : {formDeadlineInfo.label}</p>
                    <p className="mt-0.5">
                      {formDeadlineInfo.niveau === 'HORS_DELAI'
                        ? 'Le délai légal est dépassé. Un jugement supplétif doit être joint.'
                        : 'Échéance proche : dossier marqué prioritaire.'}
                    </p>
                  </div>
                </div>
              )}

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom du titulaire
                  </label>
                  <input
                    type="text"
                    required
                    value={formNom}
                    onChange={(e) => setFormNom(e.target.value)}
                    placeholder="Ex: Kamga Fotso"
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
                    value={formPrenom}
                    onChange={(e) => setFormPrenom(e.target.value)}
                    placeholder="Ex: Brice"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">Sexe</label>
                  <select
                    value={formSexe}
                    onChange={(e) => setFormSexe(e.target.value as 'M' | 'F')}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="M">Masculin</option>
                    <option value="F">Féminin</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Lieu de l’événement
                  </label>
                  <input
                    type="text"
                    required
                    value={formLieu}
                    onChange={(e) => setFormLieu(e.target.value)}
                    placeholder="Ex: Hôpital Central de Yaoundé"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom du père
                  </label>
                  <input
                    type="text"
                    required
                    value={formPere}
                    onChange={(e) => setFormPere(e.target.value)}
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
                    value={formMere}
                    onChange={(e) => setFormMere(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
              </div>

              {liveDuplicate && (
                <div className="p-3.5 rounded-md border border-amber-300 bg-amber-50 text-xs text-amber-900 space-y-2">
                  <div className="flex items-start gap-2">
                    <AlertTriangle className="h-4 w-4 text-amber-700 shrink-0 mt-0.5" />
                    <div>
                      <p className="font-semibold">
                        Détection de doublon ({liveDuplicate.scoreSimilarite} %)
                      </p>
                      <p className="mt-0.5">{liveDuplicate.resume}</p>
                    </div>
                  </div>
                  <label className="inline-flex items-center gap-2 font-medium cursor-pointer">
                    <input
                      type="checkbox"
                      checked={ignoreDuplicate}
                      onChange={(e) => setIgnoreDuplicate(e.target.checked)}
                    />
                    <span>Confirmer qu’il ne s’agit pas d’un doublon</span>
                  </label>
                </div>
              )}

              {formType === 'MARIAGE' && (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-medium text-slate-700 mb-1">
                      Conjoint(e)
                    </label>
                    <input
                      type="text"
                      required
                      value={formConjoint}
                      onChange={(e) => setFormConjoint(e.target.value)}
                      className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-slate-700 mb-1">
                      Régime matrimonial
                    </label>
                    <select
                      value={formRegime}
                      onChange={(e) => setFormRegime(e.target.value)}
                      className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                    >
                      <option value="Communauté de biens · Monogamie">
                        Communauté de biens · Monogamie
                      </option>
                      <option value="Séparation de biens · Monogamie">
                        Séparation de biens · Monogamie
                      </option>
                      <option value="Polygamie · Séparation de biens">
                        Polygamie · Séparation de biens
                      </option>
                    </select>
                  </div>
                </div>
              )}

              {formType === 'DECES' && (
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Cause du décès
                  </label>
                  <input
                    type="text"
                    required
                    value={formCauseDeces}
                    onChange={(e) => setFormCauseDeces(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
              )}

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 pt-2 border-t border-slate-100">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Déclarant
                  </label>
                  <input
                    type="text"
                    required
                    value={formDeclarantNom}
                    onChange={(e) => setFormDeclarantNom(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">Qualité</label>
                  <input
                    type="text"
                    required
                    value={formDeclarantQualite}
                    onChange={(e) => setFormDeclarantQualite(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Téléphone
                  </label>
                  <input
                    type="tel"
                    required
                    value={formDeclarantTel}
                    onChange={(e) => setFormDeclarantTel(e.target.value)}
                    placeholder="6XXXXXXXX"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
              </div>

              <div className="pt-2 border-t border-slate-100 space-y-2">
                <label className="block text-xs font-medium text-slate-700">
                  Joindre les pièces numérisées{' '}
                  {(formType === 'MARIAGE' || formType === 'DECES') && (
                    <span className="text-red-700">(obligatoire)</span>
                  )}
                </label>
                <div className="flex flex-wrap items-center gap-2">
                  <label className="inline-flex items-center gap-2 rounded-md border border-slate-300 bg-slate-50 px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100 cursor-pointer">
                    <Paperclip className="h-3.5 w-3.5" />
                    <span>Joindre des fichiers</span>
                    <input
                      type="file"
                      multiple
                      accept=".pdf,image/*"
                      onChange={handleFileAttach}
                      className="sr-only"
                    />
                  </label>
                  <button
                    type="button"
                    onClick={() => {
                      setFormFiles((prev) => [
                        ...prev,
                        {
                          id: `pj-sim-${Date.now()}`,
                          nom: `piece_numerisee_${formType.toLowerCase()}.pdf`,
                          type: 'application/pdf',
                          tailleKo: 340,
                        },
                      ]);
                      setFileError('');
                    }}
                    className="rounded-md border border-slate-200 px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50"
                  >
                    + Ajouter scan de test (PDF)
                  </button>
                </div>
                {fileError && <p className="text-xs text-red-700">{fileError}</p>}
                {formFiles.length > 0 && (
                  <ul className="text-xs text-slate-600 space-y-1">
                    {formFiles.map((f) => (
                      <li key={f.id} className="font-mono">
                        {f.nom} ({f.tailleKo} Ko)
                      </li>
                    ))}
                  </ul>
                )}
              </div>

              {formType === 'NAISSANCE' &&
                (activeUser.role === 'PRO_SANTE' ||
                  activeUser.role === 'SECRETAIRE' ||
                  activeUser.role === 'CHEF_BUREAU') && (
                  <label className="flex items-center gap-2.5 p-3 rounded-md bg-slate-50 border border-slate-200 text-xs text-slate-800 cursor-pointer">
                    <input
                      type="checkbox"
                      checked={saveOffline}
                      onChange={(e) => setSaveOffline(e.target.checked)}
                    />
                    <CloudOff className="h-4 w-4 text-slate-500 shrink-0" />
                    <span>
                      Enregistrer en mode hors ligne (sauvegarde locale avant synchronisation)
                    </span>
                  </label>
                )}

              <div className="flex items-center justify-end gap-3 pt-4 border-t border-slate-200">
                <button
                  type="button"
                  onClick={() => {
                    setShowCreateModal(false);
                    onCloseExternalModals();
                  }}
                  className="px-4 py-2 text-sm font-medium text-slate-700 rounded-md border border-slate-200"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                >
                  {saveOffline
                    ? 'Enregistrer hors ligne'
                    : 'Soumettre pour contrôle et signature'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {inspectedDeclaration && (
        <div className="fixed inset-0 z-50 flex justify-end bg-slate-900/50">
          <div className="w-full max-w-xl bg-white h-full overflow-y-auto shadow-2xl border-l border-slate-200 flex flex-col">
            <div className="px-6 py-4 border-b border-slate-200 flex items-center justify-between sticky top-0 bg-white z-10">
              <div>
                <p className="font-mono text-xs text-slate-500">{inspectedDeclaration.reference}</p>
                <h3 className="text-base font-semibold text-slate-900">
                  Instruction · {inspectedDeclaration.citoyenPrincipal.nom}{' '}
                  {inspectedDeclaration.citoyenPrincipal.prenom}
                </h3>
              </div>
              <button
                type="button"
                onClick={() => {
                  setInspectedId(null);
                  onCloseExternalModals();
                }}
                className="p-1.5 text-slate-500 hover:text-slate-900 rounded"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="p-4 sm:p-6 space-y-6 flex-1">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm pb-5 border-b border-slate-200">
                <div>
                  <p className="text-xs text-slate-500">Type d’acte</p>
                  <p className="font-medium text-slate-900">
                    {getActeTypeLabel(inspectedDeclaration.type)}
                  </p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Statut actuel</p>
                  <p className="font-semibold text-blue-700">
                    {getDeclarationStatutLabel(inspectedDeclaration.statut)}
                  </p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Date & lieu</p>
                  <p className="text-slate-900">
                    <span className="font-mono">{inspectedDeclaration.dateEvenement}</span> ·{' '}
                    {inspectedDeclaration.citoyenPrincipal.lieuEvenement}
                  </p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Mairie compétente</p>
                  <p className="text-slate-900">{inspectedDeclaration.mairieNom}</p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Père</p>
                  <p className="text-slate-900">{inspectedDeclaration.citoyenPrincipal.nomPere}</p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Mère</p>
                  <p className="text-slate-900">{inspectedDeclaration.citoyenPrincipal.nomMere}</p>
                </div>
              </div>

              {inspectedDeclaration.doublonDetecte && (
                <div className="p-3.5 rounded-md border border-amber-300 bg-amber-50 text-xs text-amber-900 flex items-start gap-2.5">
                  <AlertTriangle className="h-4 w-4 text-amber-700 shrink-0 mt-0.5" />
                  <div>
                    <p className="font-semibold">
                      Alerte doublon ({inspectedDeclaration.doublonDetecte.scoreSimilarite} %)
                    </p>
                    <p className="mt-0.5">{inspectedDeclaration.doublonDetecte.resume}</p>
                  </div>
                </div>
              )}

              <div>
                <h4 className="text-xs font-semibold text-slate-700 mb-2">
                  Pièces numérisées jointes ({inspectedDeclaration.piecesJointes.length})
                </h4>
                <ul className="space-y-1.5">
                  {inspectedDeclaration.piecesJointes.map((pj) => (
                    <li
                      key={pj.id}
                      className="flex items-center justify-between text-xs p-2.5 rounded border border-slate-200 bg-slate-50"
                    >
                      <span className="inline-flex items-center gap-2 font-mono text-slate-800 truncate">
                        <FileText className="h-3.5 w-3.5 text-slate-500 shrink-0" />
                        <span className="truncate">{pj.nom}</span>
                      </span>
                      <span className="font-mono text-slate-500 shrink-0 ml-2">
                        {pj.tailleKo} Ko
                      </span>
                    </li>
                  ))}
                </ul>
              </div>

              {inspectedDeclaration.statut === 'HORS_LIGNE' && (
                <div className="p-4 rounded-md bg-amber-50 border border-amber-200 space-y-3 text-xs text-amber-900">
                  <p className="font-semibold flex items-center gap-1.5">
                    <WifiOff className="h-4 w-4 text-amber-700" />
                    <span>Déclaration enregistrée hors ligne</span>
                  </p>
                  <p>
                    Synchronisez ce dossier pour le transmettre au Secrétaire et à l’Officier
                    d’état civil pour contrôle et signature.
                  </p>
                  <button
                    type="button"
                    onClick={() => {
                      onSyncOfflineDeclarations();
                      setInspectedId(null);
                      onCloseExternalModals();
                    }}
                    className="inline-flex items-center gap-1.5 rounded-md bg-amber-700 hover:bg-amber-800 px-3.5 py-2 text-xs font-medium text-white"
                  >
                    <RefreshCw className="h-3.5 w-3.5" />
                    <span>Synchroniser et soumettre pour contrôle</span>
                  </button>
                </div>
              )}

              {inspectedDeclaration.statut === 'COMPLEMENT_REQUIS' && (
                <div className="p-4 rounded-md bg-amber-50 border border-amber-200 space-y-3 text-xs text-amber-900">
                  <p className="font-semibold flex items-center gap-1.5">
                    <HelpCircle className="h-4 w-4 text-amber-700" />
                    <span>Complément demandé par le secrétariat</span>
                  </p>
                  <p>{inspectedDeclaration.complementMotif}</p>

                  <div className="pt-2 space-y-2 border-t border-amber-200/80">
                    <div className="flex flex-wrap items-center gap-2">
                      <label className="inline-flex items-center gap-1.5 rounded-md border border-amber-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 cursor-pointer">
                        <Paperclip className="h-3.5 w-3.5" />
                        <span>Joindre les pièces complémentaires</span>
                        <input
                          type="file"
                          multiple
                          accept=".pdf,image/*"
                          onChange={handleResubmitFileAttach}
                          className="sr-only"
                        />
                      </label>
                      <button
                        type="button"
                        onClick={() =>
                          setResubmitFiles((prev) => [
                            ...prev,
                            {
                              id: `pj-add-${Date.now()}`,
                              nom: 'complement_temoins_cni.pdf',
                              type: 'application/pdf',
                              tailleKo: 280,
                            },
                          ])
                        }
                        className="rounded-md border border-amber-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-amber-100"
                      >
                        + Ajouter pièce de test
                      </button>
                    </div>
                    {resubmitFiles.length > 0 && (
                      <p className="font-mono text-[11px]">
                        Prêt : {resubmitFiles.map((f) => f.nom).join(', ')}
                      </p>
                    )}
                    <button
                      type="button"
                      onClick={() => {
                        onResubmitWithFiles(inspectedDeclaration.id, resubmitFiles);
                        setInspectedId(null);
                        onCloseExternalModals();
                      }}
                      className="inline-flex items-center gap-1.5 rounded-md bg-blue-700 hover:bg-blue-800 px-3.5 py-2 text-xs font-medium text-white"
                    >
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      <span>Resoumettre pour instruction</span>
                    </button>
                  </div>
                </div>
              )}

              {(inspectedDeclaration.statut === 'SOUMISE' ||
                inspectedDeclaration.statut === 'EN_CONTROLE') &&
                canInstruct && (
                  <div className="space-y-4 pt-4 border-t border-slate-200">
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1.5">
                        Observations d’instruction (Secrétaire / Chef de bureau)
                      </label>
                      <textarea
                        rows={3}
                        value={secretaryNotes}
                        onChange={(e) => setSecretaryNotes(e.target.value)}
                        placeholder="Ex: Pièces vérifiées, aucun doublon."
                        className="w-full rounded-md border border-slate-200 p-3 text-sm text-slate-900"
                      />
                    </div>

                    {showComplementBox && (
                      <div className="space-y-2 p-3 rounded-md bg-amber-50 border border-amber-200">
                        <label className="block text-xs font-semibold text-amber-900">
                          Complément à demander au déclarant
                        </label>
                        <input
                          type="text"
                          value={complementMotif}
                          onChange={(e) => setComplementMotif(e.target.value)}
                          placeholder="Ex : Joindre la CNI du second témoin..."
                          className="w-full rounded-md border border-amber-200 bg-white px-3 py-2 text-sm text-slate-900"
                        />
                        <div className="flex justify-end gap-2">
                          <button
                            type="button"
                            onClick={() => setShowComplementBox(false)}
                            className="px-3 py-1.5 text-xs text-slate-600"
                          >
                            Annuler
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              if (!complementMotif.trim()) return;
                              onRequestComplement(
                                inspectedDeclaration.id,
                                complementMotif.trim()
                              );
                              setInspectedId(null);
                              onCloseExternalModals();
                            }}
                            className="px-3 py-1.5 text-xs font-medium text-white bg-amber-700 rounded-md"
                          >
                            Envoyer la demande de complément
                          </button>
                        </div>
                      </div>
                    )}

                    {showRejectBox && (
                      <div className="space-y-2 p-3 rounded-md bg-red-50 border border-red-200">
                        <label className="block text-xs font-semibold text-red-900">
                          Motif du rejet
                        </label>
                        <input
                          type="text"
                          value={rejectReason}
                          onChange={(e) => setRejectReason(e.target.value)}
                          className="w-full rounded-md border border-red-200 bg-white px-3 py-2 text-sm text-slate-900"
                        />
                        <div className="flex justify-end gap-2">
                          <button
                            type="button"
                            onClick={() => setShowRejectBox(false)}
                            className="px-3 py-1.5 text-xs text-slate-600"
                          >
                            Annuler
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              if (!rejectReason.trim()) return;
                              onRejectDeclaration(inspectedDeclaration.id, rejectReason.trim());
                              setInspectedId(null);
                              onCloseExternalModals();
                            }}
                            className="px-3 py-1.5 text-xs font-medium text-white bg-red-700 rounded-md"
                          >
                            Confirmer le rejet
                          </button>
                        </div>
                      </div>
                    )}

                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => {
                            setShowComplementBox((v) => !v);
                            setShowRejectBox(false);
                          }}
                          className="inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium text-amber-800 border border-amber-200 rounded-md hover:bg-amber-50"
                        >
                          <HelpCircle className="h-3.5 w-3.5" />
                          <span>Demander un complément</span>
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setShowRejectBox((v) => !v);
                            setShowComplementBox(false);
                          }}
                          className="inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium text-red-700 border border-red-200 rounded-md hover:bg-red-50"
                        >
                          <XCircle className="h-3.5 w-3.5" />
                          <span>Rejeter</span>
                        </button>
                      </div>

                      <div className="flex flex-wrap items-center gap-2">
                        <button
                          type="button"
                          onClick={() => {
                            onSecretaryApprove(
                              inspectedDeclaration.id,
                              secretaryNotes.trim() ||
                                'Acte préparé pour contrôle du Chef de bureau.',
                              true
                            );
                            setInspectedId(null);
                            onCloseExternalModals();
                          }}
                          className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium text-blue-800 bg-blue-50 border border-blue-200 hover:bg-blue-100 rounded-md"
                        >
                          <FileCheck2 className="h-3.5 w-3.5" />
                          <span>Préparer pour Chef de bureau</span>
                        </button>

                        <button
                          type="button"
                          onClick={() => {
                            onSecretaryApprove(
                              inspectedDeclaration.id,
                              secretaryNotes.trim() || 'Dossier contrôlé et conforme.',
                              false
                            );
                            setInspectedId(null);
                            onCloseExternalModals();
                          }}
                          className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                        >
                          <CheckCircle2 className="h-3.5 w-3.5" />
                          <span>Valider pour signature</span>
                        </button>
                      </div>
                    </div>
                  </div>
                )}

              {inspectedDeclaration.statut === 'ACTE_PREPARE' && (
                <div className="space-y-4 pt-4 border-t border-slate-200">
                  <div className="p-4 rounded-md bg-blue-50 border border-blue-200 text-xs text-blue-900 space-y-1.5">
                    <p className="font-semibold flex items-center gap-1.5">
                      <FileCheck2 className="h-4 w-4 text-blue-700" />
                      <span>Acte préparé — Contrôle du Chef de bureau d’état civil</span>
                    </p>
                    <p>
                      {inspectedDeclaration.notesSecretaire ||
                        'Préparé par le secrétariat, en attente de validation du Chef de bureau.'}
                    </p>
                  </div>

                  {canChefValidate ? (
                    <button
                      type="button"
                      onClick={() => {
                        onChefValidatePrepared(inspectedDeclaration.id);
                        setInspectedId(null);
                        onCloseExternalModals();
                      }}
                      className="w-full inline-flex items-center justify-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800"
                    >
                      <CheckCircle2 className="h-4 w-4" />
                      <span>Contrôler et valider l’acte préparé</span>
                    </button>
                  ) : (
                    <p className="text-xs text-slate-500">
                      En attente du contrôle et de la validation par le Chef de bureau d’état
                      civil.
                    </p>
                  )}
                </div>
              )}

              {inspectedDeclaration.statut === 'VALIDEE' && (
                <div className="space-y-4 pt-4 border-t border-slate-200">
                  <div className="p-4 rounded-md bg-slate-50 border border-slate-200 space-y-2 text-xs">
                    <p className="font-semibold text-slate-900 flex items-center gap-1.5">
                      <ShieldCheck className="h-4 w-4 text-blue-700" />
                      <span>Signer électroniquement (officier + secrétaire)</span>
                    </p>
                    <ul className="text-slate-600 space-y-1 list-disc list-inside">
                      <li>Attribue automatiquement le Numéro National Unique et le NIPU</li>
                      <li>Génère le PDF signé et le QR code de vérification</li>
                      <li>Archive et transmet l’acte au registre et au BUNEC</li>
                    </ul>
                  </div>

                  {canSign ? (
                    <div className="space-y-3">
                      <div>
                        <label
                          htmlFor="x509-pin"
                          className="block text-xs font-medium text-slate-700 mb-1"
                        >
                          Code PIN certificat ({activeUser.certificatX509 || 'CM-X509-2026'})
                        </label>
                        <input
                          id="x509-pin"
                          type="password"
                          value={signaturePin}
                          onChange={(e) => setSignaturePin(e.target.value)}
                          placeholder="Saisir 4 chiffres (ex: 1234)"
                          className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                        />
                        {pinError && <p className="text-xs text-red-700 mt-1">{pinError}</p>}
                      </div>

                      <button
                        type="button"
                        onClick={handleSignSubmit}
                        className="w-full inline-flex items-center justify-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800"
                      >
                        <ShieldCheck className="h-4 w-4" />
                        <span>Signer électroniquement et transmettre au BUNEC</span>
                      </button>
                    </div>
                  ) : (
                    <p className="text-xs text-amber-700 font-medium">
                      En attente de signature électronique par l’Officier ou le Secrétaire d’état
                      civil.
                    </p>
                  )}
                </div>
              )}

              {inspectedDeclaration.statut === 'REJETEE' && (
                <div className="p-4 rounded-md bg-red-50 border border-red-200 text-xs text-red-900">
                  <p className="font-semibold">Déclaration rejetée</p>
                  <p className="mt-1">{inspectedDeclaration.motifRejet}</p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
