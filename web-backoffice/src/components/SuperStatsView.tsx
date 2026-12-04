import React, { useMemo, useState } from 'react';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ReferenceLine,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  ArrowUpRight,
  Building2,
  Clock,
  FileCheck2,
  Scale,
  TrendingUp,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  Declaration,
  DemandeCopie,
  MairieTenant,
} from '../types/etatCivil';
import { CAMEROON_REGIONS } from '../data/mockRegistryData';
import {
  formatFcfa,
} from '../services/etatCivilApi';
import {
  computeMairieEvolution,
} from '../services/mockBackend';

interface SuperStatsViewProps {
  mairies: MairieTenant[];
  declarations: Declaration[];
  actes: ActeEtatCivil[];
  demandes: DemandeCopie[];
  onNavigateMairies: () => void;
}

type HorizonFilter = '6M' | '3M' | '1M';

const COLORS = {
  naissances: '#1D4ED8', // blue-700
  mariages: '#0F766E', // teal-700
  deces: '#D97706', // amber-600
  total: '#2563EB', // blue-600
  delaiNominal: '#1D4ED8',
  delaiAlerte: '#D97706',
};

export const SuperStatsView: React.FC<SuperStatsViewProps> = ({
  mairies,
  declarations,
  actes,
  demandes,
  onNavigateMairies,
}) => {
  const [selectedRegion, setSelectedRegion] = useState<string>('TOUTES');
  const [horizon, setHorizon] = useState<HorizonFilter>('6M');
  const [typeActeFilter, setTypeActeFilter] = useState<'TOUS' | ActeType>('TOUS');

  const filteredMairies = useMemo(() => {
    if (selectedRegion === 'TOUTES') return mairies;
    return mairies.filter((m) => m.regionNom === selectedRegion);
  }, [mairies, selectedRegion]);

  const filteredMairieIds = useMemo(
    () => new Set(filteredMairies.map((m) => m.id)),
    [filteredMairies]
  );

  const filteredActes = useMemo(
    () =>
      actes.filter(
        (a) =>
          filteredMairieIds.has(a.mairieId) &&
          (typeActeFilter === 'TOUS' || a.type === typeActeFilter)
      ),
    [actes, filteredMairieIds, typeActeFilter]
  );

  const filteredDeclarations = useMemo(
    () =>
      declarations.filter(
        (d) =>
          filteredMairieIds.has(d.mairieId) &&
          (typeActeFilter === 'TOUS' || d.type === typeActeFilter)
      ),
    [declarations, filteredMairieIds, typeActeFilter]
  );

  const filteredDemandes = useMemo(
    () => demandes.filter((d) => filteredMairieIds.has(d.mairieId)),
    [demandes, filteredMairieIds]
  );

  const monthsSliceCount = horizon === '6M' ? 6 : horizon === '3M' ? 3 : 1;

  // 1. Série mensuelle agrégée (Total enregistrements across mairies filtré par région, période et type d'acte)
  const monthlySeries = useMemo(() => {
    const baseMonths = ['Juin', 'Juil.', 'Août', 'Sept.', 'Oct.', 'Nov.'];
    const activeMonths = baseMonths.slice(baseMonths.length - monthsSliceCount);

    return activeMonths.map((moisLabel, idx) => {
      const actualIdx = baseMonths.indexOf(moisLabel);
      const isLastMonth = actualIdx === baseMonths.length - 1;

      let naissances = 0;
      let mariages = 0;
      let deces = 0;
      let delaiSum = 0;
      let delaiCount = 0;

      for (const m of filteredMairies) {
        const pt = m.historiqueMensuel[actualIdx];
        if (pt) {
          if (typeActeFilter === 'TOUS' || typeActeFilter === 'NAISSANCE') {
            naissances += pt.naissances;
          }
          if (typeActeFilter === 'TOUS' || typeActeFilter === 'MARIAGE') {
            mariages += pt.mariages;
          }
          if (typeActeFilter === 'TOUS' || typeActeFilter === 'DECES') {
            deces += pt.deces;
          }
          delaiSum += pt.delaiMoyenJours;
          delaiCount += 1;
        }
      }

      // Ajout des actes créés en direct dans le mois courant
      if (isLastMonth) {
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'NAISSANCE') {
          naissances += filteredActes.filter(
            (a) => a.type === 'NAISSANCE' && a.statut !== 'REVOQUE'
          ).length;
        }
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'MARIAGE') {
          mariages += filteredActes.filter(
            (a) => a.type === 'MARIAGE' && a.statut !== 'REVOQUE'
          ).length;
        }
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'DECES') {
          deces += filteredActes.filter(
            (a) => a.type === 'DECES' && a.statut !== 'REVOQUE'
          ).length;
        }
      }

      const total = naissances + mariages + deces;
      const delaiMoyen = delaiCount > 0 ? Number((delaiSum / delaiCount).toFixed(1)) : 0;

      return {
        mois: moisLabel,
        naissances,
        mariages,
        deces,
        total,
        delaiMoyen,
        ratioND: deces > 0 ? Number((naissances / deces).toFixed(1)) : naissances,
        index: idx,
      };
    });
  }, [filteredMairies, filteredActes, monthsSliceCount, typeActeFilter]);

  // 2. Totaux sur l'horizon sélectionné
  const totals = useMemo(() => {
    const naissances = monthlySeries.reduce((acc, s) => acc + s.naissances, 0);
    const mariages = monthlySeries.reduce((acc, s) => acc + s.mariages, 0);
    const deces = monthlySeries.reduce((acc, s) => acc + s.deces, 0);
    const totalRegistrations = naissances + mariages + deces;
    const birthDeathRatio = deces > 0 ? Number((naissances / deces).toFixed(2)) : naissances;

    const latestMonth = monthlySeries[monthlySeries.length - 1];
    const prevMonth = monthlySeries[monthlySeries.length - 2];
    const growthPct =
      latestMonth && prevMonth && prevMonth.total > 0
        ? Number((((latestMonth.total - prevMonth.total) / prevMonth.total) * 100).toFixed(1))
        : 0;

    const avgDelai =
      filteredMairies.length > 0
        ? Number(
            (
              filteredMairies.reduce((acc, m) => {
                const last = m.historiqueMensuel[m.historiqueMensuel.length - 1];
                return acc + (last?.delaiMoyenJours || 0);
              }, 0) / filteredMairies.length
            ).toFixed(1)
          )
        : 0;

    const totalRevenue = filteredDemandes
      .filter((d) => d.statut !== 'EN_ATTENTE_PAIEMENT')
      .reduce((acc, d) => acc + d.montantFcfa, 0);

    return {
      naissances,
      mariages,
      deces,
      totalRegistrations,
      birthDeathRatio,
      growthPct,
      avgDelai,
      totalRevenue,
    };
  }, [monthlySeries, filteredMairies, filteredDemandes]);

  // 3. Ratio Naissances vs Décès vs Mariages (Pie / Donut)
  const ratioBreakdown = useMemo(
    () => [
      { name: 'Naissances', value: totals.naissances, color: COLORS.naissances },
      { name: 'Mariages', value: totals.mariages, color: COLORS.mariages },
      { name: 'Décès', value: totals.deces, color: COLORS.deces },
    ],
    [totals]
  );

  // 4. Délai moyen de traitement et volumes par région
  const regionalStats = useMemo(() => {
    const regionsToCompute =
      selectedRegion === 'TOUTES'
        ? CAMEROON_REGIONS
        : CAMEROON_REGIONS.filter((r) => r === selectedRegion);

    return regionsToCompute
      .map((region) => {
        const regMairies = mairies.filter((m) => m.regionNom === region);
        if (regMairies.length === 0) return null;

        let naissances = 0;
        let mariages = 0;
        let deces = 0;
        let delaiSum = 0;
        let tardifSum = 0;

        for (const m of regMairies) {
          const slice = m.historiqueMensuel.slice(
            m.historiqueMensuel.length - monthsSliceCount
          );
          for (const pt of slice) {
            if (typeActeFilter === 'TOUS' || typeActeFilter === 'NAISSANCE') {
              naissances += pt.naissances;
            }
            if (typeActeFilter === 'TOUS' || typeActeFilter === 'MARIAGE') {
              mariages += pt.mariages;
            }
            if (typeActeFilter === 'TOUS' || typeActeFilter === 'DECES') {
              deces += pt.deces;
            }
          }
          const last = m.historiqueMensuel[m.historiqueMensuel.length - 1];
          delaiSum += last?.delaiMoyenJours || 0;
          tardifSum += last?.tauxTardifPct || 0;
        }

        const regActes = actes.filter(
          (a) =>
            a.regionNom === region &&
            a.statut !== 'REVOQUE' &&
            (typeActeFilter === 'TOUS' || a.type === typeActeFilter)
        );
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'NAISSANCE') {
          naissances += regActes.filter((a) => a.type === 'NAISSANCE').length;
        }
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'MARIAGE') {
          mariages += regActes.filter((a) => a.type === 'MARIAGE').length;
        }
        if (typeActeFilter === 'TOUS' || typeActeFilter === 'DECES') {
          deces += regActes.filter((a) => a.type === 'DECES').length;
        }

        const delaiMoyen = Number((delaiSum / regMairies.length).toFixed(1));
        const tauxTardif = Number((tardifSum / regMairies.length).toFixed(1));

        return {
          region,
          nbMairies: regMairies.length,
          naissances,
          mariages,
          deces,
          total: naissances + mariages + deces,
          delaiMoyen,
          tauxTardif,
          ratioND: deces > 0 ? Number((naissances / deces).toFixed(1)) : naissances,
        };
      })
      .filter((item): item is NonNullable<typeof item> => item !== null);
  }, [mairies, actes, selectedRegion, monthsSliceCount, typeActeFilter]);

  return (
    <div className="space-y-6">
      {/* En-tête analytique + filtres */}
      <div className="flex flex-col lg:flex-row lg:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Statistiques nationales
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Volumes, ratio naissances/décès et délais par région.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <div
            className="inline-flex items-center gap-1 bg-white border border-slate-200 rounded-lg p-1"
            role="group"
            aria-label="Horizon temporel"
          >
            {(
              [
                { id: '6M', label: '6 mois' },
                { id: '3M', label: 'Trimestre' },
                { id: '1M', label: 'Mois courant' },
              ] as const
            ).map((opt) => (
              <button
                key={opt.id}
                type="button"
                onClick={() => setHorizon(opt.id)}
                className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 ${
                  horizon === opt.id
                    ? 'bg-blue-700 text-white'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>

          <select
            id="super-stats-region"
            aria-label="Filtrer par région"
            value={selectedRegion}
            onChange={(e) => setSelectedRegion(e.target.value)}
            className="rounded-md border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-800 focus:border-blue-700 focus:outline-none"
          >
            <option value="TOUTES">Toutes les régions ({mairies.length} mairies)</option>
            {CAMEROON_REGIONS.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>

          <select
            id="super-stats-type-acte"
            aria-label="Filtrer par type d’acte"
            value={typeActeFilter}
            onChange={(e) => setTypeActeFilter(e.target.value as 'TOUS' | ActeType)}
            className="rounded-md border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-800 focus:border-blue-700 focus:outline-none"
          >
            <option value="TOUS">Tous types d’actes</option>
            <option value="NAISSANCE">Naissances</option>
            <option value="MARIAGE">Mariages</option>
            <option value="DECES">Décès</option>
          </select>
        </div>
      </div>

      {/* État vide si aucune mairie n'est encore enregistrée dans la région sélectionnée */}
      {filteredMairies.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-lg p-10 text-center space-y-4">
          <Building2 className="h-8 w-8 text-slate-400 mx-auto" />
          <div className="space-y-1">
            <h3 className="text-base font-semibold text-slate-900">
              Aucune mairie connectée dans la région {selectedRegion}
            </h3>
            <p className="text-sm text-slate-500 max-w-md mx-auto">
              Enregistrez une première commune de cette région depuis le répertoire national pour
              suivre ses indicateurs d’état civil.
            </p>
          </div>
          <div className="flex flex-wrap items-center justify-center gap-3">
            <button
              type="button"
              onClick={onNavigateMairies}
              className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2 text-xs font-medium text-white hover:bg-blue-800 transition-colors"
            >
              <span>Enregistrer une mairie</span>
              <ArrowUpRight className="h-3.5 w-3.5" />
            </button>
            <button
              type="button"
              onClick={() => setSelectedRegion('TOUTES')}
              className="rounded-md border border-slate-200 px-4 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              Afficher tout le Cameroun
            </button>
          </div>
        </div>
      ) : (
        <>
          {/* Bandeau de 4 KPI Nationaux */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Total des enregistrements</span>
                <FileCheck2 className="h-4 w-4 text-emerald-700" />
              </div>
              <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
                {new Intl.NumberFormat('fr-FR').format(totals.totalRegistrations)}
              </p>
              <p className="mt-1 text-xs text-slate-500">
                {horizon === '6M' ? 'Sur 6 mois' : horizon === '3M' ? 'Sur 3 mois' : 'Mois courant'}
                {horizon !== '1M' && (
                  <>
                    {' '}
                    ·{' '}
                    <span className="font-mono text-emerald-700 font-medium">
                      {totals.growthPct >= 0 ? '+' : ''}
                      {totals.growthPct} %
                    </span>{' '}
                    ce mois
                  </>
                )}
              </p>
            </div>

            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Ratio Naissances / Décès</span>
                <Scale className="h-4 w-4 text-emerald-700" />
              </div>
              <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
                {totals.birthDeathRatio} : 1
              </p>
              <p className="mt-1 text-xs text-slate-500 font-mono tabular-nums">
                {new Intl.NumberFormat('fr-FR').format(totals.naissances)} naiss. /{' '}
                {new Intl.NumberFormat('fr-FR').format(totals.deces)} décès
              </p>
            </div>

            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Délai moyen de traitement</span>
                <Clock className="h-4 w-4 text-slate-600" />
              </div>
              <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
                {totals.avgDelai} j
              </p>
              <p className="mt-1 text-xs text-slate-500">
                Objectif national SLA : &le; 4,0 jours
              </p>
            </div>

            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Mairies & dossiers actifs</span>
                <TrendingUp className="h-4 w-4 text-emerald-700" />
              </div>
              <p className="mt-2.5 text-3xl font-semibold text-slate-900 font-mono tabular-nums">
                {filteredMairies.filter((m) => m.statut === 'ACTIVE').length} /{' '}
                {filteredMairies.length}
              </p>
              <p className="mt-1 text-xs text-slate-500 font-mono tabular-nums">
                {filteredDeclarations.filter((d) => d.statut !== 'SIGNEE' && d.statut !== 'REJETEE').length}{' '}
                en instruction · {formatFcfa(totals.totalRevenue)}
              </p>
            </div>
          </div>

          {/* Rangée 1 Recharts : Volume national mensuel (AreaChart) + Ratio Naissances/Mariages/Décès (Donut) */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 sm:gap-6">
            <div className="lg:col-span-8 bg-white border border-slate-200 rounded-lg p-4 sm:p-6 space-y-4">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 pb-3 border-b border-slate-100">
                <div>
                  <h3 className="text-base font-semibold text-slate-900">
                    Évolution nationale des enregistrements d’actes
                  </h3>
                  <p className="text-xs text-slate-500 mt-0.5">
                    Naissances, mariages et décès consolidés sur toutes les mairies du périmètre
                  </p>
                </div>
                <span className="font-mono text-xs text-slate-500 tabular-nums">
                  Total période : {new Intl.NumberFormat('fr-FR').format(totals.totalRegistrations)}
                </span>
              </div>

              <div className="h-[230px] sm:h-[290px] w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <AreaChart
                    data={monthlySeries}
                    margin={{ top: 10, right: 16, left: -8, bottom: 0 }}
                  >
                    <defs>
                      <linearGradient id="gradNaissances" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor={COLORS.naissances} stopOpacity={0.22} />
                        <stop offset="95%" stopColor={COLORS.naissances} stopOpacity={0.01} />
                      </linearGradient>
                      <linearGradient id="gradMariages" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor={COLORS.mariages} stopOpacity={0.14} />
                        <stop offset="95%" stopColor={COLORS.mariages} stopOpacity={0.01} />
                      </linearGradient>
                    </defs>
                    <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" vertical={false} />
                    <XAxis
                      dataKey="mois"
                      tick={{ fontSize: 12, fill: '#64748B' }}
                      axisLine={{ stroke: '#E2E8F0' }}
                      tickLine={false}
                    />
                    <YAxis
                      tick={{ fontSize: 12, fill: '#64748B' }}
                      axisLine={false}
                      tickLine={false}
                    />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: '#FFFFFF',
                        borderColor: '#E2E8F0',
                        borderRadius: '8px',
                        fontSize: '12px',
                      }}
                    />
                    <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '8px' }} />
                    <Area
                      type="monotone"
                      dataKey="naissances"
                      name="Naissances"
                      stroke={COLORS.naissances}
                      strokeWidth={2}
                      fillOpacity={1}
                      fill="url(#gradNaissances)"
                    />
                    <Area
                      type="monotone"
                      dataKey="mariages"
                      name="Mariages"
                      stroke={COLORS.mariages}
                      strokeWidth={2}
                      fillOpacity={1}
                      fill="url(#gradMariages)"
                    />
                    <Area
                      type="monotone"
                      dataKey="deces"
                      name="Décès"
                      stroke={COLORS.deces}
                      strokeWidth={2}
                      fill="none"
                    />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="lg:col-span-4 bg-white border border-slate-200 rounded-lg p-4 sm:p-6 flex flex-col justify-between space-y-4">
              <div className="pb-3 border-b border-slate-100">
                <h3 className="text-base font-semibold text-slate-900">
                  Répartition Naissances vs Décès
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Structure démographique des actes enregistrés
                </p>
              </div>

              <div className="h-[210px] w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={ratioBreakdown}
                      dataKey="value"
                      nameKey="name"
                      cx="50%"
                      cy="50%"
                      innerRadius={54}
                      outerRadius={82}
                      paddingAngle={2}
                    >
                      {ratioBreakdown.map((entry) => (
                        <Cell key={entry.name} fill={entry.color} />
                      ))}
                    </Pie>
                    <Tooltip
                      contentStyle={{
                        backgroundColor: '#FFFFFF',
                        borderColor: '#E2E8F0',
                        borderRadius: '8px',
                        fontSize: '12px',
                      }}
                    />
                  </PieChart>
                </ResponsiveContainer>
              </div>

              <div className="space-y-2 pt-2 border-t border-slate-100 text-xs">
                {ratioBreakdown.map((item) => {
                  const pct =
                    totals.totalRegistrations > 0
                      ? Math.round((item.value / totals.totalRegistrations) * 100)
                      : 0;
                  return (
                    <div key={item.name} className="flex items-center justify-between">
                      <span className="inline-flex items-center gap-2 text-slate-700 font-medium">
                        <span
                          className="h-2.5 w-2.5 rounded-sm shrink-0"
                          style={{ backgroundColor: item.color }}
                        />
                        {item.name}
                      </span>
                      <span className="font-mono text-slate-900 tabular-nums">
                        {new Intl.NumberFormat('fr-FR').format(item.value)} ({pct} %)
                      </span>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>

          {/* Rangée 2 Recharts : Délai moyen par région (BarChart + seuil SLA) & Comparatif Naissances vs Décès par région */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 sm:gap-6">
            <div className="lg:col-span-6 bg-white border border-slate-200 rounded-lg p-4 sm:p-6 space-y-4">
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div>
                  <h3 className="text-base font-semibold text-slate-900">
                    Délai moyen de traitement par région (en jours)
                  </h3>
                  <p className="text-xs text-slate-500 mt-0.5">
                    De la déclaration jusqu’à la signature électronique X.509 (seuil cible : 4 j)
                  </p>
                </div>
              </div>

              <div className="h-[230px] sm:h-[270px] w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart
                    data={regionalStats}
                    margin={{ top: 10, right: 12, left: -14, bottom: 0 }}
                  >
                    <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" vertical={false} />
                    <XAxis
                      dataKey="region"
                      interval={0}
                      tick={{ fontSize: 11, fill: '#64748B' }}
                      axisLine={{ stroke: '#E2E8F0' }}
                      tickLine={false}
                    />
                    <YAxis
                      unit=" j"
                      tick={{ fontSize: 12, fill: '#64748B' }}
                      axisLine={false}
                      tickLine={false}
                    />
                    <Tooltip
                      formatter={(value) => [`${value} jours`, 'Délai moyen']}
                      contentStyle={{
                        backgroundColor: '#FFFFFF',
                        borderColor: '#E2E8F0',
                        borderRadius: '8px',
                        fontSize: '12px',
                      }}
                    />
                    <ReferenceLine
                      y={4}
                      stroke="#DC2626"
                      strokeDasharray="4 4"
                      label={{
                        value: 'Objectif 4 j',
                        position: 'insideTopRight',
                        fill: '#DC2626',
                        fontSize: 11,
                      }}
                    />
                    <Bar dataKey="delaiMoyen" name="Délai moyen (j)" radius={[4, 4, 0, 0]} maxBarSize={44}>
                      {regionalStats.map((entry) => (
                        <Cell
                          key={entry.region}
                          fill={entry.delaiMoyen <= 4 ? COLORS.delaiNominal : COLORS.delaiAlerte}
                        />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="lg:col-span-6 bg-white border border-slate-200 rounded-lg p-4 sm:p-6 space-y-4">
              <div className="flex items-center justify-between pb-3 border-b border-slate-100">
                <div>
                  <h3 className="text-base font-semibold text-slate-900">
                    Volume Naissances vs Décès par région
                  </h3>
                  <p className="text-xs text-slate-500 mt-0.5">
                    Comparaison régionale des enregistrements sur la période sélectionnée
                  </p>
                </div>
              </div>

              <div className="h-[230px] sm:h-[270px] w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart
                    data={regionalStats}
                    margin={{ top: 10, right: 12, left: -10, bottom: 0 }}
                  >
                    <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" vertical={false} />
                    <XAxis
                      dataKey="region"
                      interval={0}
                      tick={{ fontSize: 11, fill: '#64748B' }}
                      axisLine={{ stroke: '#E2E8F0' }}
                      tickLine={false}
                    />
                    <YAxis
                      tick={{ fontSize: 12, fill: '#64748B' }}
                      axisLine={false}
                      tickLine={false}
                    />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: '#FFFFFF',
                        borderColor: '#E2E8F0',
                        borderRadius: '8px',
                        fontSize: '12px',
                      }}
                    />
                    <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '8px' }} />
                    <Bar
                      dataKey="naissances"
                      name="Naissances"
                      fill={COLORS.naissances}
                      radius={[4, 4, 0, 0]}
                      maxBarSize={32}
                    />
                    <Bar
                      dataKey="deces"
                      name="Décès"
                      fill={COLORS.deces}
                      radius={[4, 4, 0, 0]}
                      maxBarSize={32}
                    />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>

          {/* Tableau comparatif détaillé des mairies enregistrées */}
          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-4 sm:px-6 py-4 border-b border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-2 sm:gap-4">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Performance détaillée par mairie connectée
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Évolution mensuelle, ratio naissances/décès, délai de traitement et progression de
                  la numérisation
                </p>
              </div>
              <button
                type="button"
                onClick={onNavigateMairies}
                className="inline-flex items-center gap-1 text-xs font-medium text-blue-700 hover:text-blue-900 whitespace-nowrap shrink-0"
              >
                <span>Gérer les mairies & codes</span>
                <ArrowUpRight className="h-3.5 w-3.5" />
              </button>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                    <th className="py-3 px-4">Mairie & Région</th>
                    <th className="py-3 px-4 text-right">Naissances (mois)</th>
                    <th className="py-3 px-4 text-right">Décès (mois)</th>
                    <th className="py-3 px-4 text-right">Ratio N / D</th>
                    <th className="py-3 px-4 text-right">Délai moyen</th>
                    <th className="py-3 px-4 text-right">Évolution</th>
                    <th className="py-3 px-4 text-right">Numérisation</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredMairies.map((m) => {
                    const liveNaissCount = actes.filter(
                      (a) => a.mairieId === m.id && a.type === 'NAISSANCE' && a.statut !== 'REVOQUE'
                    ).length;
                    const liveDecesCount = actes.filter(
                      (a) => a.mairieId === m.id && a.type === 'DECES' && a.statut !== 'REVOQUE'
                    ).length;
                    const liveCount = actes.filter(
                      (a) => a.mairieId === m.id && a.statut !== 'REVOQUE'
                    ).length;
                    const evo = computeMairieEvolution(m, liveCount);
                    const last = m.historiqueMensuel[m.historiqueMensuel.length - 1];
                    const naiss = (last?.naissances || 0) + liveNaissCount;
                    const dec = (last?.deces || 0) + liveDecesCount;
                    const ratio = dec > 0 ? (naiss / dec).toFixed(1) : String(naiss);

                    return (
                      <tr key={m.id} className="hover:bg-slate-50 transition-colors">
                        <td className="py-3.5 px-4">
                          <div className="font-medium text-slate-900">{m.communeNom}</div>
                          <div className="text-xs text-slate-500">
                            {m.regionNom} · {m.codeMairie}
                          </div>
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-slate-900">
                          {naiss}
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-slate-700">
                          {dec}
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-slate-800">
                          {ratio} : 1
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums">
                          <span
                            className={
                              evo.delaiMoyenActuel <= 4
                                ? 'text-emerald-700 font-medium'
                                : 'text-amber-700 font-medium'
                            }
                          >
                            {evo.delaiMoyenActuel} j
                          </span>
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-emerald-700 font-semibold">
                          {evo.evolutionNaissancesPct >= 0 ? '+' : ''}
                          {evo.evolutionNaissancesPct} %
                        </td>
                        <td className="py-3.5 px-4 text-right font-mono text-xs tabular-nums text-slate-700">
                          {evo.numerisationPct} %
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </div>
  );
};
