import React, { useMemo, useState } from 'react';
import { BookCheck, BookOpen, CheckCircle2, Plus, Send, ShieldCheck } from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  MairieTenant,
  RegistreCommunal,
} from '../types/etatCivil';
import { getActeTypeLabel } from '../services/etatCivilApi';

interface RegistresBunecViewProps {
  mairies: MairieTenant[];
  registres: RegistreCommunal[];
  actes: ActeEtatCivil[];
  onAssignRegistre: (payload: {
    mairieId: string;
    typeActe: ActeType;
    annee: string;
    plageFolios: string;
    capaciteMax: number;
  }) => void;
  onControlRegistreBunec: (
    registreId: string,
    statut: RegistreCommunal['statut'],
    observations: string
  ) => void;
  onConfirmActeBunec: (acteId: string) => void;
  onPreviewActe: (acte: ActeEtatCivil) => void;
}

export const RegistresBunecView: React.FC<RegistresBunecViewProps> = ({
  mairies,
  registres,
  actes,
  onAssignRegistre,
  onControlRegistreBunec,
  onConfirmActeBunec,
  onPreviewActe,
}) => {
  const [regionFilter, setRegionFilter] = useState('TOUTES');
  const [mairieId, setMairieId] = useState(mairies[0]?.id || '');
  const [typeActe, setTypeActe] = useState<ActeType>('NAISSANCE');
  const [annee, setAnnee] = useState('2026');
  const [plageFolios, setPlageFolios] = useState('Folios 001 – 500');
  const [capaciteMax, setCapaciteMax] = useState(500);
  const [controlFeedback, setControlFeedback] = useState<string | null>(null);

  React.useEffect(() => {
    if (mairies[0] && !mairies.some((m) => m.id === mairieId)) {
      setMairieId(mairies[0].id);
    }
  }, [mairies, mairieId]);

  const filteredRegistres = useMemo(() => {
    if (regionFilter === 'TOUTES') return registres;
    return registres.filter((r) => r.regionNom === regionFilter);
  }, [registres, regionFilter]);

  const transmittedActes = useMemo(() => {
    if (regionFilter === 'TOUTES') return actes;
    return actes.filter((a) => a.regionNom === regionFilter);
  }, [actes, regionFilter]);

  const handleAssignSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!mairieId) return;
    onAssignRegistre({
      mairieId,
      typeActe,
      annee: annee.trim() || '2026',
      plageFolios: plageFolios.trim() || 'Folios 001 – 500',
      capaciteMax: Math.max(50, Number(capaciteMax) || 500),
    });
    setControlFeedback('Nouveau registre affecté au centre d’état civil.');
  };

  const regions = Array.from(new Set(mairies.map((m) => m.regionNom)));

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Supervision BUNEC · Registres et transmissions
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Affecter et suivre les registres aux centres d’état civil, et contrôler la tenue des
            registres et transmissions.
          </p>
        </div>

        <select
          value={regionFilter}
          onChange={(e) => setRegionFilter(e.target.value)}
          aria-label="Filtrer par région"
          className="rounded-md border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-800 focus:border-blue-700 focus:outline-none self-start sm:self-auto"
        >
          <option value="TOUTES">Toutes les régions ({registres.length} registres)</option>
          {regions.map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>
      </div>

      {controlFeedback && (
        <div className="p-3.5 rounded-lg bg-emerald-50 border border-emerald-200 text-xs text-emerald-900 flex items-center justify-between gap-3">
          <span className="inline-flex items-center gap-2 font-medium">
            <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0" />
            <span>{controlFeedback}</span>
          </span>
          <button
            type="button"
            onClick={() => setControlFeedback(null)}
            className="font-medium underline"
          >
            Fermer
          </button>
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Registres affectés</span>
            <BookOpen className="h-4 w-4 text-blue-700" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {filteredRegistres.length}
          </p>
          <p className="mt-1 text-xs text-slate-500">
            {filteredRegistres.filter((r) => r.statut === 'VERIFIE_BUNEC').length} contrôlé(s)
            conformes BUNEC
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Actes transmis au BUNEC</span>
            <Send className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {transmittedActes.filter((a) => a.transmisBunec).length} / {transmittedActes.length}
          </p>
          <p className="mt-1 text-xs text-slate-500">Synchronisation registre central</p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Contrôle de tenue</span>
            <ShieldCheck className="h-4 w-4 text-slate-600" />
          </div>
          <p className="mt-2.5 text-3xl font-semibold text-emerald-700 font-mono tabular-nums">
            {filteredRegistres.length > 0
              ? Math.round(
                  (filteredRegistres.filter((r) => r.statut === 'VERIFIE_BUNEC').length /
                    filteredRegistres.length) *
                    100
                )
              : 100}{' '}
            %
          </p>
          <p className="mt-1 text-xs text-slate-500">Taux de conformité inspecté</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Liste et contrôle des registres affectés aux centres */}
        <div className="lg:col-span-8 bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200">
            <h3 className="text-base font-semibold text-slate-900">
              Registres affectés aux centres ({filteredRegistres.length})
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">
              Suivi des folios, taux de remplissage et validation du contrôle BUNEC
            </p>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                  <th className="py-3 px-4">Code registre</th>
                  <th className="py-3 px-4">Centre & type</th>
                  <th className="py-3 px-4">Remplissage</th>
                  <th className="py-3 px-4">Statut BUNEC</th>
                  <th className="py-3 px-4 text-right">Contrôle</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {filteredRegistres.map((reg) => {
                  const pct = Math.min(
                    100,
                    Math.round((reg.actesInscrits / Math.max(1, reg.capaciteMax)) * 100)
                  );
                  return (
                    <tr key={reg.id} className="hover:bg-slate-50">
                      <td className="py-3 px-4 font-mono text-xs text-slate-900 whitespace-nowrap">
                        <div>{reg.codeRegistre}</div>
                        <div className="text-[11px] text-slate-500">{reg.plageFolios}</div>
                      </td>
                      <td className="py-3 px-4">
                        <div className="font-medium text-slate-900">{reg.mairieNom}</div>
                        <div className="text-xs text-slate-500">
                          {getActeTypeLabel(reg.typeActe)} · {reg.regionNom} ({reg.annee})
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs font-mono tabular-nums whitespace-nowrap">
                        <div>
                          {reg.actesInscrits} / {reg.capaciteMax} ({pct}%)
                        </div>
                        <div className="w-24 h-1.5 bg-slate-100 rounded-full mt-1 overflow-hidden">
                          <div
                            className="h-full bg-blue-700 rounded-full"
                            style={{ width: `${pct}%` }}
                          />
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs font-medium whitespace-nowrap">
                        <span
                          className={
                            reg.statut === 'VERIFIE_BUNEC'
                              ? 'text-emerald-700'
                              : reg.statut === 'CLOTURE'
                              ? 'text-slate-600'
                              : 'text-blue-700'
                          }
                        >
                          {reg.statut === 'VERIFIE_BUNEC'
                            ? 'Vérifié BUNEC'
                            : reg.statut === 'CLOTURE'
                            ? 'Clôturé'
                            : 'Ouvert'}
                        </span>
                        {reg.dernierControleBunec && (
                          <div className="text-[11px] font-mono text-slate-400">
                            {reg.dernierControleBunec}
                          </div>
                        )}
                      </td>
                      <td className="py-3 px-4 text-right whitespace-nowrap">
                        <div className="inline-flex items-center gap-1.5">
                          {reg.statut !== 'VERIFIE_BUNEC' && (
                            <button
                              type="button"
                              onClick={() => {
                                onControlRegistreBunec(
                                  reg.id,
                                  'VERIFIE_BUNEC',
                                  'Tenue des folios et transmissions vérifiées conformes par le BUNEC.'
                                );
                                setControlFeedback(
                                  `Registre ${reg.codeRegistre} validé conforme par le BUNEC.`
                                );
                              }}
                              className="inline-flex items-center gap-1 text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-blue-200 hover:border-blue-700"
                            >
                              <BookCheck className="h-3.5 w-3.5" />
                              <span>Contrôler</span>
                            </button>
                          )}
                          {reg.statut !== 'CLOTURE' && (
                            <button
                              type="button"
                              onClick={() => {
                                onControlRegistreBunec(
                                  reg.id,
                                  'CLOTURE',
                                  'Registre clôturé en fin d’exercice.'
                                );
                                setControlFeedback(`Registre ${reg.codeRegistre} clôturé.`);
                              }}
                              className="text-xs text-slate-600 hover:text-slate-900 px-2.5 py-1.5 rounded border border-slate-200"
                            >
                              Clôturer
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>

        {/* Formulaire d'affectation d'un nouveau registre */}
        <form
          onSubmit={handleAssignSubmit}
          className="lg:col-span-4 bg-white border border-slate-200 rounded-lg p-5 space-y-4"
        >
          <h3 className="text-sm font-semibold text-slate-900">
            Affecter un nouveau registre
          </h3>
          <p className="text-xs text-slate-500">
            Attribue une nouvelle souche de registre coté et paraphé à un centre d’état civil.
          </p>

          <div>
            <label className="block text-xs font-medium text-slate-700 mb-1">
              Centre / Mairie destinataire
            </label>
            <select
              value={mairieId}
              onChange={(e) => setMairieId(e.target.value)}
              className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
            >
              {mairies.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.communeNom} ({m.regionNom})
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">Type d’acte</label>
              <select
                value={typeActe}
                onChange={(e) => setTypeActe(e.target.value as ActeType)}
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
              >
                <option value="NAISSANCE">Naissance</option>
                <option value="MARIAGE">Mariage</option>
                <option value="DECES">Décès</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">Année</label>
              <input
                type="text"
                required
                value={annee}
                onChange={(e) => setAnnee(e.target.value)}
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">
                Plage de folios
              </label>
              <input
                type="text"
                required
                value={plageFolios}
                onChange={(e) => setPlageFolios(e.target.value)}
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">Capacité</label>
              <input
                type="number"
                min={50}
                max={2000}
                value={capaciteMax}
                onChange={(e) => setCapaciteMax(Number(e.target.value))}
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
              />
            </div>
          </div>

          <button
            type="submit"
            className="w-full inline-flex items-center justify-center gap-1.5 rounded-md bg-blue-700 px-4 py-2.5 text-xs font-medium text-white hover:bg-blue-800"
          >
            <Plus className="h-3.5 w-3.5" />
            <span>Affecter le registre au centre</span>
          </button>
        </form>
      </div>

      {/* Contrôle des transmissions d'actes vers le BUNEC */}
      <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-200">
          <h3 className="text-base font-semibold text-slate-900">
            Transmissions d’actes au registre national / BUNEC
          </h3>
          <p className="text-xs text-slate-500 mt-0.5">
            Vérification des actes signés reçus des communes
          </p>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                <th className="py-3 px-4">N° National & NIPU</th>
                <th className="py-3 px-4">Titulaire & mairie</th>
                <th className="py-3 px-4">Date transmission</th>
                <th className="py-3 px-4">Statut transmission</th>
                <th className="py-3 px-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-sm">
              {transmittedActes.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50">
                  <td className="py-3 px-4 font-mono text-xs text-slate-900 whitespace-nowrap">
                    <div>{a.numeroNational}</div>
                    {a.nipu && <div className="text-[11px] text-slate-500">{a.nipu}</div>}
                  </td>
                  <td className="py-3 px-4">
                    <div className="font-medium text-slate-900">
                      {a.titulaireNom} {a.titulairePrenom}
                    </div>
                    <div className="text-xs text-slate-500">
                      {getActeTypeLabel(a.type)} · {a.mairieNom}
                    </div>
                  </td>
                  <td className="py-3 px-4 font-mono text-xs text-slate-600 whitespace-nowrap">
                    {a.dateTransmissionBunec || a.dateEtablissement}
                  </td>
                  <td className="py-3 px-4 text-xs font-medium whitespace-nowrap">
                    <span className={a.transmisBunec ? 'text-emerald-700' : 'text-amber-700'}>
                      {a.transmisBunec ? 'Transmis & archivé BUNEC' : 'En attente de réception'}
                    </span>
                  </td>
                  <td className="py-3 px-4 text-right whitespace-nowrap">
                    <div className="inline-flex items-center gap-2">
                      {!a.transmisBunec && (
                        <button
                          type="button"
                          onClick={() => {
                            onConfirmActeBunec(a.id);
                            setControlFeedback(
                              `Transmission confirmée au BUNEC pour ${a.numeroNational}.`
                            );
                          }}
                          className="text-xs font-medium text-white bg-blue-700 hover:bg-blue-800 px-2.5 py-1.5 rounded"
                        >
                          Confirmer réception
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => onPreviewActe(a)}
                        className="text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-slate-200"
                      >
                        Consulter
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
