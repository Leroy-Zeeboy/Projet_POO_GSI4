import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  Coins,
  FileText,
  Landmark,
  Lock,
  Plus,
  TrendingUp,
  Users,
  X,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  Declaration,
  DeliberationConseil,
  DemandeCopie,
  MairieTenant,
  UtilisateurSysteme,
} from '../types/etatCivil';
import {
  formatFcfa,
  getRoleLabel,
} from '../services/etatCivilApi';
import {
  computeMairieEvolution,
} from '../services/mockBackend';

interface ConseilEspaceViewProps {
  mairie: MairieTenant;
  activeUser: UtilisateurSysteme;
  agentsOfMairie: UtilisateurSysteme[];
  declarationsOfMairie: Declaration[];
  actesOfMairie: ActeEtatCivil[];
  demandesOfMairie: DemandeCopie[];
  deliberationsOfMairie: DeliberationConseil[];
  initialTab?: 'overview' | 'deliberations' | 'registres';
  openDelibSignal?: number;
  onCreateDeliberation: (payload: {
    objet: string;
    categorie: DeliberationConseil['categorie'];
    decision: string;
    statut: DeliberationConseil['statut'];
    voixPour: number;
    voixTotal: number;
  }) => void;
  onPreviewActe: (acte: ActeEtatCivil) => void;
}

const CATEGORY_LABELS: Record<DeliberationConseil['categorie'], string> = {
  NUMERISATION: 'Numérisation',
  BUDGET_ETAT_CIVIL: 'Budget & recettes',
  ORGANISATION_GUICHET: 'Guichet & services',
  CONTROLE_REGISTRE: 'Contrôle des registres',
};

export const ConseilEspaceView: React.FC<ConseilEspaceViewProps> = ({
  mairie,
  activeUser,
  agentsOfMairie,
  declarationsOfMairie,
  actesOfMairie,
  demandesOfMairie,
  deliberationsOfMairie,
  initialTab = 'overview',
  openDelibSignal = 0,
  onCreateDeliberation,
  onPreviewActe,
}) => {
  const [showDelibModal, setShowDelibModal] = useState(false);
  const [objet, setObjet] = useState('');
  const [categorie, setCategorie] =
    useState<DeliberationConseil['categorie']>('BUDGET_ETAT_CIVIL');
  const [decision, setDecision] = useState('');
  const [statut, setStatut] = useState<DeliberationConseil['statut']>('ADOPTEE');
  const [voixPour, setVoixPour] = useState(28);
  const [voixTotal, setVoixTotal] = useState(31);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  React.useEffect(() => {
    if (openDelibSignal > 0) {
      setShowDelibModal(true);
    }
  }, [openDelibSignal]);

  const evolution = useMemo(
    () => computeMairieEvolution(mairie, actesOfMairie.length),
    [mairie, actesOfMairie.length]
  );

  const recettesTotalFcfa = useMemo(
    () =>
      demandesOfMairie
        .filter((d) => d.statut !== 'EN_ATTENTE_PAIEMENT')
        .reduce((acc, d) => acc + d.montantFcfa, 0),
    [demandesOfMairie]
  );

  const handleSubmitDelib = (e: React.FormEvent) => {
    e.preventDefault();
    if (!objet.trim() || !decision.trim()) return;
    onCreateDeliberation({
      objet: objet.trim(),
      categorie,
      decision: decision.trim(),
      statut,
      voixPour: Math.min(voixTotal, Math.max(0, Number(voixPour) || 0)),
      voixTotal: Math.max(1, Number(voixTotal) || 1),
    });
    setSuccessMsg(`Délibération « ${objet.trim()} » enregistrée au procès-verbal communal.`);
    setObjet('');
    setDecision('');
    setShowDelibModal(false);
  };

  return (
    <div className="space-y-8">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs font-medium text-blue-700">
            <Lock className="h-3.5 w-3.5" />
            <span>
              Conseil municipal · {mairie.codeMairie} · {mairie.regionNom}
            </span>
          </div>
          <h2 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">
            {mairie.nom}
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Contrôle communal, suivi des recettes d’état civil et délibérations.
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowDelibModal(true)}
          className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0 self-start sm:self-auto"
        >
          <Plus className="h-4 w-4" />
          <span>Nouvelle délibération</span>
        </button>
      </div>

      {successMsg && (
        <div className="p-4 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-900 flex items-center justify-between gap-3">
          <span className="inline-flex items-center gap-2 font-medium">
            <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0" />
            <span>{successMsg}</span>
          </span>
          <button
            type="button"
            onClick={() => setSuccessMsg(null)}
            className="font-medium underline shrink-0"
          >
            Fermer
          </button>
        </div>
      )}

      {/* 3 KPI essentiels du Conseil */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 sm:gap-5">
        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Recettes état civil (Mobile Money)</span>
            <Coins className="h-4 w-4 text-blue-700" />
          </div>
          <p className="mt-2.5 text-2xl sm:text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {formatFcfa(recettesTotalFcfa)}
          </p>
          <p className="mt-1 text-xs text-slate-500">
            {demandesOfMairie.length} demande(s) de copies traitée(s)
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Progression numérisation</span>
            <TrendingUp className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-2.5 text-2xl sm:text-3xl font-semibold text-emerald-700 font-mono tabular-nums">
            {evolution.numerisationPct} %
          </p>
          <p className="mt-1 text-xs text-slate-500">
            Délai moyen actuel : {evolution.delaiMoyenActuel} j
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Délibérations communales</span>
            <Landmark className="h-4 w-4 text-slate-600" />
          </div>
          <p className="mt-2.5 text-2xl sm:text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {deliberationsOfMairie.length}
          </p>
          <p className="mt-1 text-xs text-slate-500">
            {agentsOfMairie.filter((a) => a.actif).length} agent(s) actif(s) contrôlé(s)
          </p>
        </div>
      </div>

      {/* ONGLET 1 : VUE DU CONSEIL */}
      {initialTab === 'overview' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          <div className="lg:col-span-7 bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200 flex items-center justify-between gap-3">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Dernières délibérations du Conseil
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Décisions votées pour le service d’état civil de {mairie.communeNom}
                </p>
              </div>
            </div>

            {deliberationsOfMairie.length === 0 ? (
              <div className="p-8 text-center text-sm text-slate-500">
                Aucune délibération enregistrée pour cette commune.
              </div>
            ) : (
              <ul className="divide-y divide-slate-100">
                {deliberationsOfMairie.map((d) => (
                  <li key={d.id} className="p-5 space-y-2">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="font-mono text-xs text-slate-500">{d.reference}</span>
                      <span
                        className={`text-xs font-semibold ${
                          d.statut === 'ADOPTEE' ? 'text-emerald-700' : 'text-amber-700'
                        }`}
                      >
                        {d.statut === 'ADOPTEE'
                          ? `Adoptée (${d.voixPour}/${d.voixTotal})`
                          : 'En examen'}
                      </span>
                    </div>
                    <p className="text-sm font-semibold text-slate-900">{d.objet}</p>
                    <p className="text-xs text-slate-600 leading-relaxed">{d.decision}</p>
                    <p className="text-[11px] text-slate-400">
                      {CATEGORY_LABELS[d.categorie]} · Séance du {d.dateSeance} · Rapporteur :{' '}
                      {d.rapporteurNom}
                    </p>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="lg:col-span-5 space-y-5">
            <div className="bg-white border border-slate-200 rounded-lg p-5 space-y-4">
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <h3 className="text-base font-semibold text-slate-900">
                  Effectifs & activité communale
                </h3>
                <Users className="h-4 w-4 text-slate-400" />
              </div>
              <div className="space-y-3 text-xs">
                <div className="flex items-center justify-between">
                  <span className="text-slate-600">Maire en exercice</span>
                  <span className="font-semibold text-slate-900">{mairie.maireNom}</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-600">Actes actifs au registre</span>
                  <span className="font-mono font-semibold text-slate-900 tabular-nums">
                    {actesOfMairie.filter((a) => a.statut !== 'REVOQUE').length}
                  </span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-600">Déclarations en cours</span>
                  <span className="font-mono font-semibold text-slate-900 tabular-nums">
                    {
                      declarationsOfMairie.filter(
                        (d) => d.statut !== 'SIGNEE' && d.statut !== 'REJETEE'
                      ).length
                    }
                  </span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="text-slate-600">Conseiller connecté</span>
                  <span className="font-medium text-blue-700">{activeUser.nomComplet}</span>
                </div>
              </div>
            </div>

            <div className="bg-white border border-slate-200 rounded-lg p-5 space-y-3">
              <h3 className="text-sm font-semibold text-slate-900">Agents sous contrôle</h3>
              {agentsOfMairie.length === 0 ? (
                <p className="text-xs text-slate-500">Aucun agent enregistré.</p>
              ) : (
                <ul className="divide-y divide-slate-100 text-xs">
                  {agentsOfMairie.map((agt) => (
                    <li key={agt.id} className="py-2 flex items-center justify-between gap-2">
                      <div className="min-w-0">
                        <p className="font-medium text-slate-900 truncate">{agt.nomComplet}</p>
                        <p className="text-slate-500 truncate">{getRoleLabel(agt.role)}</p>
                      </div>
                      <span
                        className={`shrink-0 font-medium ${
                          agt.actif ? 'text-emerald-700' : 'text-red-700'
                        }`}
                      >
                        {agt.actif ? 'Actif' : 'Désactivé'}
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </div>
      )}

      {/* ONGLET 2 : DÉLIBÉRATIONS */}
      {initialTab === 'deliberations' && (
        <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200">
            <h3 className="text-base font-semibold text-slate-900">
              Registre des délibérations · {mairie.communeNom}
            </h3>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                  <th className="py-3 px-4">Référence</th>
                  <th className="py-3 px-4">Objet & décision</th>
                  <th className="py-3 px-4">Catégorie</th>
                  <th className="py-3 px-4">Séance</th>
                  <th className="py-3 px-4">Vote</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {deliberationsOfMairie.map((d) => (
                  <tr key={d.id} className="hover:bg-slate-50">
                    <td className="py-3.5 px-4 font-mono text-xs text-slate-700 whitespace-nowrap">
                      {d.reference}
                    </td>
                    <td className="py-3.5 px-4 max-w-md">
                      <p className="font-medium text-slate-900">{d.objet}</p>
                      <p className="text-xs text-slate-500 mt-0.5">{d.decision}</p>
                    </td>
                    <td className="py-3.5 px-4 text-xs text-slate-600 whitespace-nowrap">
                      {CATEGORY_LABELS[d.categorie]}
                    </td>
                    <td className="py-3.5 px-4 font-mono text-xs text-slate-500 whitespace-nowrap">
                      {d.dateSeance}
                    </td>
                    <td className="py-3.5 px-4 text-xs font-mono whitespace-nowrap">
                      <span
                        className={
                          d.statut === 'ADOPTEE'
                            ? 'text-emerald-700 font-semibold'
                            : 'text-amber-700 font-semibold'
                        }
                      >
                        {d.statut === 'ADOPTEE'
                          ? `Adoptée (${d.voixPour}/${d.voixTotal})`
                          : 'En examen'}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ONGLET 3 : REGISTRES & RECETTES (LECTURE SEULE) */}
      {initialTab === 'registres' && (
        <div className="space-y-6">
          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200 flex items-center justify-between">
              <h3 className="text-base font-semibold text-slate-900">
                Actes contrôlés dans la commune ({actesOfMairie.length})
              </h3>
              <FileText className="h-4 w-4 text-slate-400" />
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                    <th className="py-3 px-4">N° National</th>
                    <th className="py-3 px-4">Titulaire</th>
                    <th className="py-3 px-4">Date</th>
                    <th className="py-3 px-4">Statut</th>
                    <th className="py-3 px-4 text-right">Aperçu</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {actesOfMairie.map((a) => (
                    <tr key={a.id} className="hover:bg-slate-50">
                      <td className="py-3.5 px-4 font-mono text-xs text-slate-800 whitespace-nowrap">
                        {a.numeroNational}
                      </td>
                      <td className="py-3.5 px-4">
                        <span className="font-medium text-slate-900">
                          {a.titulaireNom} {a.titulairePrenom}
                        </span>
                      </td>
                      <td className="py-3.5 px-4 font-mono text-xs text-slate-600 whitespace-nowrap">
                        {a.dateEtablissement}
                      </td>
                      <td className="py-3.5 px-4 text-xs font-medium whitespace-nowrap">
                        <span className={a.statut === 'REVOQUE' ? 'text-red-700' : 'text-emerald-700'}>
                          {a.statut === 'REVOQUE'
                            ? 'Révoqué'
                            : a.statut === 'RECONSTITUE'
                            ? 'Reconstitué'
                            : 'Actif'}
                        </span>
                      </td>
                      <td className="py-3.5 px-4 text-right whitespace-nowrap">
                        <button
                          type="button"
                          onClick={() => onPreviewActe(a)}
                          className="text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-blue-200"
                        >
                          Ouvrir A4 / QR
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* MODAL NOUVELLE DÉLIBÉRATION */}
      {showDelibModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-lg my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Nouvelle délibération du Conseil
                </h3>
                <p className="text-xs text-slate-500">{mairie.nom}</p>
              </div>
              <button
                type="button"
                onClick={() => setShowDelibModal(false)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleSubmitDelib} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Objet de la délibération
                </label>
                <input
                  type="text"
                  required
                  value={objet}
                  onChange={(e) => setObjet(e.target.value)}
                  placeholder="Ex : Extension de la numérisation aux registres 1975–1985"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Domaine
                  </label>
                  <select
                    value={categorie}
                    onChange={(e) =>
                      setCategorie(e.target.value as DeliberationConseil['categorie'])
                    }
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="BUDGET_ETAT_CIVIL">Budget & recettes</option>
                    <option value="NUMERISATION">Numérisation</option>
                    <option value="ORGANISATION_GUICHET">Guichet & services</option>
                    <option value="CONTROLE_REGISTRE">Contrôle des registres</option>
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Statut du vote
                  </label>
                  <select
                    value={statut}
                    onChange={(e) =>
                      setStatut(e.target.value as DeliberationConseil['statut'])
                    }
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="ADOPTEE">Adoptée en séance</option>
                    <option value="EN_EXAMEN">En examen en commission</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Résolution / Décision
                </label>
                <textarea
                  rows={3}
                  required
                  value={decision}
                  onChange={(e) => setDecision(e.target.value)}
                  placeholder="Détail de la résolution adoptée par le Conseil municipal..."
                  className="w-full rounded-md border border-slate-200 p-3 text-sm text-slate-900"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Voix pour
                  </label>
                  <input
                    type="number"
                    min={0}
                    value={voixPour}
                    onChange={(e) => setVoixPour(Number(e.target.value))}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Total conseillers présents
                  </label>
                  <input
                    type="number"
                    min={1}
                    value={voixTotal}
                    onChange={(e) => setVoixTotal(Number(e.target.value))}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowDelibModal(false)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                >
                  Enregistrer la délibération
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
