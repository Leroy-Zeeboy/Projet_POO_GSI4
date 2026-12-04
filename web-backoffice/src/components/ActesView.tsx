import React, { useMemo, useState } from 'react';
import { FilePlus, Lock, Search, ShieldAlert, ShieldCheck, X } from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  MentionType,
  UtilisateurSysteme,
} from '../types/etatCivil';
import { getActeTypeLabel } from '../services/etatCivilApi';

interface ActesViewProps {
  actes: ActeEtatCivil[];
  activeUser: UtilisateurSysteme;
  onPreviewActe: (acte: ActeEtatCivil) => void;
  onAddMention: (
    acteId: string,
    payload: { type: MentionType; contenu: string; referenceDocument: string }
  ) => void;
  onRevokeActe: (acteId: string, motif: string) => void;
}

export const ActesView: React.FC<ActesViewProps> = ({
  actes,
  activeUser,
  onPreviewActe,
  onAddMention,
  onRevokeActe,
}) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState<'TOUS' | ActeType>('TOUS');
  const [statutFilter, setStatutFilter] = useState<'TOUS' | ActeEtatCivil['statut']>('TOUS');

  const [mentionTarget, setMentionTarget] = useState<ActeEtatCivil | null>(null);
  const [mentionType, setMentionType] = useState<MentionType>('MARIAGE');
  const [mentionContenu, setMentionContenu] = useState('');
  const [mentionRef, setMentionRef] = useState('');

  const [revokeTarget, setRevokeTarget] = useState<ActeEtatCivil | null>(null);
  const [revokeMotif, setRevokeMotif] = useState('');

  const filteredActes = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return actes.filter((a) => {
      if (typeFilter !== 'TOUS' && a.type !== typeFilter) return false;
      if (statutFilter !== 'TOUS' && a.statut !== statutFilter) return false;
      if (!q) return true;
      return (
        a.numeroNational.toLowerCase().includes(q) ||
        a.titulaireNom.toLowerCase().includes(q) ||
        a.titulairePrenom.toLowerCase().includes(q) ||
        a.mairieNom.toLowerCase().includes(q)
      );
    });
  }, [actes, typeFilter, statutFilter, searchQuery]);

  const handleSubmitMention = (e: React.FormEvent) => {
    e.preventDefault();
    if (!mentionTarget || !mentionContenu.trim()) return;
    onAddMention(mentionTarget.id, {
      type: mentionType,
      contenu: mentionContenu.trim(),
      referenceDocument: mentionRef.trim() || `REF-${Date.now()}`,
    });
    setMentionTarget(null);
    setMentionContenu('');
    setMentionRef('');
  };

  const handleSubmitRevoke = (e: React.FormEvent) => {
    e.preventDefault();
    if (!revokeTarget || !revokeMotif.trim()) return;
    onRevokeActe(revokeTarget.id, revokeMotif.trim());
    setRevokeTarget(null);
    setRevokeMotif('');
  };

  const canSignOrModify =
    activeUser.role === 'OFFICIER' ||
    activeUser.role === 'MAIRE' ||
    activeUser.role === 'SUPER_ADMIN';

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">
          Registre des actes signés · {activeUser.mairieNom}
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Actes signés, numéros nationaux uniques et mentions marginales.
        </p>
      </div>

      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-3 bg-white border border-slate-200 rounded-lg p-3">
        <div className="flex items-center gap-1 overflow-x-auto">
          {(['TOUS', 'ACTIF', 'RECONSTITUE', 'REVOQUE'] as const).map((st) => (
            <button
              key={st}
              type="button"
              onClick={() => setStatutFilter(st)}
              className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap ${
                statutFilter === st
                  ? 'bg-slate-900 text-white'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
              }`}
            >
              {st === 'TOUS'
                ? 'Tous les actes'
                : st === 'ACTIF'
                ? 'Actifs'
                : st === 'RECONSTITUE'
                ? 'Reconstitués'
                : 'Révoqués'}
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
            <option value="TOUS">Tous types</option>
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
              placeholder="N° national, nom ou mairie..."
              className="w-full sm:w-64 rounded-md border border-slate-200 bg-white pl-8 pr-3 py-1.5 text-xs text-slate-800 placeholder:text-slate-400 focus:border-blue-700 focus:outline-none"
            />
          </div>
        </div>
      </div>

      <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
        {filteredActes.length === 0 ? (
          <div className="p-10 text-center text-sm text-slate-500">
            Aucun acte trouvé pour ce périmètre.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                  <th className="py-3 px-4">N° National & NIPU</th>
                  <th className="py-3 px-4">Titulaire & type</th>
                  <th className="py-3 px-4">Mairie émettrice</th>
                  <th className="py-3 px-4">Mentions</th>
                  <th className="py-3 px-4">Registre / BUNEC</th>
                  <th className="py-3 px-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {filteredActes.map((acte) => (
                  <tr key={acte.id} className="hover:bg-slate-50 transition-colors">
                    <td className="py-3 px-4 font-mono text-xs text-slate-900 whitespace-nowrap">
                      <div>{acte.numeroNational}</div>
                      {acte.nipu && (
                        <div className="text-[11px] text-slate-500 mt-0.5">{acte.nipu}</div>
                      )}
                    </td>
                    <td className="py-3 px-4">
                      <div className="font-medium text-slate-900">
                        {acte.titulaireNom} {acte.titulairePrenom}
                      </div>
                      <div className="text-xs text-slate-500">
                        {getActeTypeLabel(acte.type)} · Événement le {acte.dateEvenement}
                      </div>
                    </td>
                    <td className="py-3 px-4 text-xs text-slate-600">
                      <div>{acte.mairieNom}</div>
                      <div className="text-slate-400">
                        Signé le {acte.dateEtablissement} · {acte.signature.officierNom}
                        {acte.signature.coSignataireSecretaire
                          ? ` + ${acte.signature.coSignataireSecretaire}`
                          : ''}
                      </div>
                    </td>
                    <td className="py-3 px-4 text-xs font-mono tabular-nums text-slate-600 whitespace-nowrap">
                      {acte.mentionsMarginal.length} mention(s)
                    </td>
                    <td className="py-3 px-4 text-xs whitespace-nowrap">
                      {acte.statut === 'REVOQUE' ? (
                        <span className="inline-flex items-center gap-1 font-semibold text-red-700">
                          <ShieldAlert className="h-3.5 w-3.5" />
                          Révoqué
                        </span>
                      ) : (
                        <div className="space-y-0.5">
                          <span className="inline-flex items-center gap-1 font-medium text-emerald-700">
                            <Lock className="h-3.5 w-3.5" />
                            {acte.statut === 'RECONSTITUE'
                              ? 'Reconstitué · Immuable'
                              : 'Signé X.509 · Immuable'}
                          </span>
                          <div className="text-[11px] text-slate-500 font-mono">
                            {acte.transmisBunec ? 'Transmis BUNEC' : 'Archive locale'}
                          </div>
                        </div>
                      )}
                    </td>
                    <td className="py-3 px-4 text-right whitespace-nowrap">
                      <div className="inline-flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => onPreviewActe(acte)}
                          className="text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-blue-200 hover:border-blue-700 transition-colors"
                        >
                          PDF / QR
                        </button>
                        {acte.statut !== 'REVOQUE' && canSignOrModify && (
                          <button
                            type="button"
                            onClick={() => setMentionTarget(acte)}
                            className="inline-flex items-center gap-1 text-xs font-medium text-slate-700 hover:text-slate-900 px-2.5 py-1.5 rounded border border-slate-200 hover:border-slate-400 transition-colors"
                          >
                            <FilePlus className="h-3 w-3" />
                            <span>Mention</span>
                          </button>
                        )}
                        {acte.statut !== 'REVOQUE' && canSignOrModify && (
                          <button
                            type="button"
                            onClick={() => setRevokeTarget(acte)}
                            className="text-xs font-medium text-red-700 hover:text-red-900 px-2 py-1.5 rounded hover:bg-red-50 transition-colors"
                          >
                            Révoquer
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {mentionTarget && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-lg my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Ajouter une mention marginale
                </h3>
                <p className="text-xs text-slate-500 font-mono break-all">
                  {mentionTarget.numeroNational} · {mentionTarget.titulaireNom}{' '}
                  {mentionTarget.titulairePrenom}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setMentionTarget(null)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleSubmitMention} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <div className="p-3 rounded-md bg-slate-50 border border-slate-200 text-xs text-slate-600 flex items-start gap-2">
                <ShieldCheck className="h-4 w-4 text-blue-700 shrink-0 mt-0.5" />
                <span>
                  L’acte original reste strictement inchangé. La mention est ajoutée en annexe
                  marginale et publiée sur Kafka (<span className="font-mono">mention.ajoutee</span>).
                </span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nature de la mention
                  </label>
                  <select
                    value={mentionType}
                    onChange={(e) => setMentionType(e.target.value as MentionType)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="MARIAGE">Mariage</option>
                    <option value="DIVORCE">Divorce</option>
                    <option value="DECES">Décès</option>
                    <option value="RECONNAISSANCE">Reconnaissance</option>
                    <option value="RECTIFICATION">Rectification judiciaire</option>
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Référence acte / jugement
                  </label>
                  <input
                    type="text"
                    required
                    value={mentionRef}
                    onChange={(e) => setMentionRef(e.target.value)}
                    placeholder="Ex: CM-CE-YDE1-2026-M-000412"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Libellé officiel de la mention marginale
                </label>
                <textarea
                  rows={3}
                  required
                  value={mentionContenu}
                  onChange={(e) => setMentionContenu(e.target.value)}
                  placeholder="Ex: Marié(e) le 28 novembre 2026 à la Mairie de Yaoundé 1er..."
                  className="w-full rounded-md border border-slate-200 p-3 text-sm text-slate-900"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setMentionTarget(null)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                >
                  Enregistrer la mention
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {revokeTarget && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-md my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <h3 className="text-base font-semibold text-red-800">Révoquer l’acte</h3>
              <button
                type="button"
                onClick={() => setRevokeTarget(null)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleSubmitRevoke} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <p className="text-xs text-slate-600">
                La révocation invalide immédiatement l’acte{' '}
                <span className="font-mono font-semibold text-slate-900">
                  {revokeTarget.numeroNational}
                </span>{' '}
                sur le portail de vérification publique QR code.
              </p>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Décision judiciaire ou motif officiel d’annulation
                </label>
                <textarea
                  rows={3}
                  required
                  value={revokeMotif}
                  onChange={(e) => setRevokeMotif(e.target.value)}
                  placeholder="Ex: Annulation par jugement TPI N° 214/2026..."
                  className="w-full rounded-md border border-slate-200 p-3 text-sm text-slate-900"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setRevokeTarget(null)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-red-700 hover:bg-red-800 rounded-md"
                >
                  Confirmer la révocation
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
