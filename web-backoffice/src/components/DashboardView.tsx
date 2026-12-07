import React, { useMemo, useState } from 'react';
import { AlertTriangle, Building2, CheckCircle2, FileCheck2, TrendingUp } from 'lucide-react';
import type { ActeEtatCivil, Declaration, DemandeCopie, MairieTenant } from '../types/etatCivil';
import { CAMEROON_REGIONS } from '../data/mockRegistryData';
import {
  formatFcfa,
} from '../services/etatCivilApi';
import {
  computeMairieEvolution,
} from '../services/mockBackend';

interface DashboardViewProps {
  mairies: MairieTenant[];
  declarations: Declaration[];
  actes: ActeEtatCivil[];
  demandes: DemandeCopie[];
  onNavigateMairies: () => void;
}

export const DashboardView: React.FC<DashboardViewProps> = ({
  mairies,
  declarations,
  actes,
  demandes,
  onNavigateMairies,
}) => {
  const [selectedRegion, setSelectedRegion] = useState<string>('TOUTES');

  const filteredMairies = useMemo(() => {
    if (selectedRegion === 'TOUTES') return mairies;
    return mairies.filter((m) => m.regionNom === selectedRegion);
  }, [mairies, selectedRegion]);

  const totalRevenueFcfa = demandes
    .filter((d) => d.statut !== 'EN_ATTENTE_PAIEMENT')
    .reduce((acc, d) => acc + d.montantFcfa, 0);

  const regionalBreakdown = useMemo(() => {
    return CAMEROON_REGIONS.map((region) => {
      const mList = mairies.filter((m) => m.regionNom === region);
      const totalNaiss = mList.reduce(
        (acc, m) => acc + (m.historiqueMensuel[m.historiqueMensuel.length - 1]?.naissances || 0),
        0
      );
      return {
        region,
        nbMairies: mList.length,
        naissancesMois: totalNaiss,
      };
    }).filter((r) => selectedRegion === 'TOUTES' || r.region === selectedRegion);
  }, [mairies, selectedRegion]);

  const maxRegionalNaiss = Math.max(1, ...regionalBreakdown.map((r) => r.naissancesMois));

  return (
    <div className="space-y-8">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Supervision statistique nationale
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Vue consolidée réservée au Super Admin sur l’ensemble des mairies camerounaises.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <label htmlFor="nat-region-filter" className="text-xs font-medium text-slate-600">
            Région
          </label>
          <select
            id="nat-region-filter"
            value={selectedRegion}
            onChange={(e) => setSelectedRegion(e.target.value)}
            className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm text-slate-800"
          >
            <option value="TOUTES">Toutes les régions (10)</option>
            {CAMEROON_REGIONS.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Mairies actives</span>
            <Building2 className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-3 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {filteredMairies.filter((m) => m.statut === 'ACTIVE').length} / {filteredMairies.length}
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Actes nationaux signés</span>
            <FileCheck2 className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-3 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {actes.filter((a) => a.statut !== 'REVOQUE').length}
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Déclarations en cours</span>
            <AlertTriangle className="h-4 w-4 text-amber-600" />
          </div>
          <p className="mt-3 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
            {declarations.filter((d) => d.statut !== 'SIGNEE' && d.statut !== 'REJETEE').length}
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-lg p-5">
          <div className="flex items-center justify-between text-xs font-medium text-slate-500">
            <span>Recettes Mobile Money</span>
            <CheckCircle2 className="h-4 w-4 text-emerald-700" />
          </div>
          <p className="mt-3 text-2xl font-semibold text-slate-900 font-mono tabular-nums">
            {formatFcfa(totalRevenueFcfa)}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-6 bg-white border border-slate-200 rounded-lg p-6 space-y-4">
          <div className="pb-3 border-b border-slate-100">
            <h3 className="text-base font-semibold text-slate-900">
              Activité mensuelle par région
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">
              Consolidation des naissances enregistrées dans les mairies connectées
            </p>
          </div>
          <div className="space-y-3">
            {regionalBreakdown.map((row) => (
              <div key={row.region} className="space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <span className="font-medium text-slate-800">{row.region}</span>
                  <span className="font-mono text-slate-500 tabular-nums">
                    {row.nbMairies} mairie(s) · {row.naissancesMois} naiss.
                  </span>
                </div>
                <div className="h-2 w-full rounded-sm bg-slate-100 overflow-hidden">
                  <div
                    className="h-full bg-emerald-700 rounded-sm"
                    style={{
                      width: `${Math.max(4, Math.round((row.naissancesMois / maxRegionalNaiss) * 100))}%`,
                    }}
                  />
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="lg:col-span-6 bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-200 flex items-center justify-between">
            <div>
              <h3 className="text-base font-semibold text-slate-900">
                Taux d’évolution comparé des mairies
              </h3>
              <p className="text-xs text-slate-500 mt-0.5">
                Croissance mensuelle et délai moyen de traitement
              </p>
            </div>
            <button
              type="button"
              onClick={onNavigateMairies}
              className="text-xs font-medium text-emerald-800 hover:underline"
            >
              Gérer les mairies
            </button>
          </div>
          <div className="divide-y divide-slate-100">
            {filteredMairies.map((m) => {
              const liveCount = actes.filter((a) => a.mairieId === m.id).length;
              const evo = computeMairieEvolution(m, liveCount);
              return (
                <div
                  key={m.id}
                  className="px-6 py-3.5 flex items-center justify-between text-sm hover:bg-slate-50"
                >
                  <div>
                    <p className="font-medium text-slate-900">{m.communeNom}</p>
                    <p className="text-xs text-slate-500">
                      {m.regionNom} · Délai moyen {evo.delaiMoyenActuel} j
                    </p>
                  </div>
                  <div className="text-right font-mono tabular-nums text-xs">
                    <p className="font-semibold text-emerald-700 inline-flex items-center gap-1">
                      <TrendingUp className="h-3.5 w-3.5" />
                      +{evo.evolutionNaissancesPct} %
                    </p>
                    <p className="text-slate-500">Numérisation {evo.numerisationPct} %</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};
