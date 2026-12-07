import React, { useMemo, useState } from 'react';
import {
  Building2,
  Hospital,
  KeyRound,
  MapPin,
  Plus,
  ScrollText,
  Users,
} from 'lucide-react';
import type {
  ActeType,
  AuditEntry,
  FormationSanitaire,
  MairieTenant,
  PermissionCode,
  RolePermissionsMap,
  UserRole,
  UtilisateurSysteme,
} from '../types/etatCivil';
import { CAMEROON_REGIONS } from '../data/mockRegistryData';
import { getRoleLabel } from '../services/etatCivilApi';

interface AdministrationViewProps {
  mairies: MairieTenant[];
  formations: FormationSanitaire[];
  users: UtilisateurSysteme[];
  auditLogs: AuditEntry[];
  rolePermissions: RolePermissionsMap;
  activeUser: UtilisateurSysteme;
  onAddFormation: (payload: {
    mairieId: string;
    nom: string;
    type: FormationSanitaire['type'];
  }) => void;
  onToggleRolePermission: (role: UserRole, permission: PermissionCode) => void;
}

const PERMISSION_COLUMNS: Array<{ code: PermissionCode; label: string }> = [
  { code: 'DECLARER_NAISSANCE', label: 'Décl. naissance' },
  { code: 'DECLARER_MARIAGE_DECES', label: 'Mariage / Décès' },
  { code: 'INSTRUIRE_DOSSIER', label: 'Instruction' },
  { code: 'VALIDER_ACTE_PREPARE', label: 'Chef bureau' },
  { code: 'SIGNER_ACTE', label: 'Signature' },
  { code: 'MENTION_REVOCATION', label: 'Mentions / Révoq.' },
  { code: 'NUMERISER_ARCHIVES', label: 'Numérisation' },
  { code: 'DELIVRER_GUICHET', label: 'Guichet' },
  { code: 'GERER_REFERENTIEL', label: 'Référentiel' },
  { code: 'CONSULTER_AUDIT', label: 'Audit' },
];

const MANAGED_ROLES: UserRole[] = [
  'SUPER_ADMIN',
  'MAIRE',
  'CHEF_BUREAU',
  'SECRETAIRE',
  'OFFICIER',
  'PRO_SANTE',
  'AGENT_NUMERISATION',
  'AGENT_GUICHET',
  'CONSEIL',
  'DECLARANT',
];

export const AdministrationView: React.FC<AdministrationViewProps> = ({
  mairies,
  formations,
  users,
  auditLogs,
  rolePermissions,
  activeUser,
  onAddFormation,
  onToggleRolePermission,
}) => {
  const [activeTab, setActiveTab] = useState<'audit' | 'referentiel' | 'droits'>('audit');
  const [auditFilter, setAuditFilter] = useState('');
  const [regionFilter, setRegionFilter] = useState<string>('TOUTES');
  const [periodFilter, setPeriodFilter] = useState<'TOUTES' | 'AUJOURD_HUI' | '7J' | '30J'>(
    'TOUTES'
  );
  const [typeActeFilter, setTypeActeFilter] = useState<'TOUS' | ActeType>('TOUS');

  const [fsNom, setFsNom] = useState('');
  const [fsType, setFsType] = useState<FormationSanitaire['type']>('CMA');
  const [fsMairieId, setFsMairieId] = useState(mairies[0]?.id || '');

  React.useEffect(() => {
    if (mairies[0] && !mairies.some((m) => m.id === fsMairieId)) {
      setFsMairieId(mairies[0].id);
    }
  }, [mairies, fsMairieId]);

  const handleCreateFormation = (e: React.FormEvent) => {
    e.preventDefault();
    if (!fsNom.trim() || !fsMairieId) return;
    onAddFormation({
      mairieId: fsMairieId,
      nom: fsNom.trim(),
      type: fsType,
    });
    setFsNom('');
  };

  const scopedAuditLogs = useMemo(() => {
    if (activeUser.role === 'SUPER_ADMIN') return auditLogs;
    return auditLogs.filter((entry) => !entry.mairieId || entry.mairieId === activeUser.mairieId);
  }, [auditLogs, activeUser]);

  const filteredAudit = useMemo(() => {
    const q = auditFilter.trim().toLowerCase();
    const refNow = new Date('2026-11-30T23:59:59Z').getTime();

    return scopedAuditLogs.filter((entry) => {
      const mairie = mairies.find((m) => m.id === entry.mairieId);
      const effectiveRegion = entry.regionNom || mairie?.regionNom || '';
      if (regionFilter !== 'TOUTES' && effectiveRegion !== regionFilter) return false;
      if (typeActeFilter !== 'TOUS' && entry.typeActe !== typeActeFilter) return false;

      if (periodFilter !== 'TOUTES') {
        const entryTime = new Date(entry.horodatage.replace(' ', 'T') + 'Z').getTime();
        if (!Number.isNaN(entryTime)) {
          const diffDays = (refNow - entryTime) / (1000 * 60 * 60 * 24);
          if (periodFilter === 'AUJOURD_HUI' && diffDays > 1.2) return false;
          if (periodFilter === '7J' && diffDays > 7) return false;
          if (periodFilter === '30J' && diffDays > 30) return false;
        }
      }

      if (!q) return true;
      return (
        entry.acteurNom.toLowerCase().includes(q) ||
        entry.action.toLowerCase().includes(q) ||
        entry.ressource.toLowerCase().includes(q) ||
        entry.details.toLowerCase().includes(q)
      );
    });
  }, [scopedAuditLogs, mairies, regionFilter, typeActeFilter, periodFilter, auditFilter]);

  const scopedFormations = useMemo(() => {
    if (activeUser.role === 'SUPER_ADMIN') return formations;
    return formations.filter((f) => f.mairieId === activeUser.mairieId);
  }, [formations, activeUser]);

  const scopedUsers = useMemo(() => {
    if (activeUser.role === 'SUPER_ADMIN') return users;
    return users.filter((u) => u.mairieId === activeUser.mairieId);
  }, [users, activeUser]);

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">
          {activeUser.role === 'SUPER_ADMIN'
            ? 'Pilotage · Audit, référentiel national et droits'
            : `Administration · ${activeUser.mairieNom}`}
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Consultation du journal d’audit (filtré par région, période et type d’acte), gestion du
          référentiel et configuration des droits et rôles.
        </p>
      </div>

      <div className="flex flex-wrap items-center gap-1 bg-white border border-slate-200 rounded-lg p-1.5 self-start w-full sm:w-fit">
        <button
          type="button"
          onClick={() => setActiveTab('audit')}
          className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md whitespace-nowrap ${
            activeTab === 'audit'
              ? 'bg-slate-900 text-white'
              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
          }`}
        >
          <ScrollText className="h-3.5 w-3.5" />
          <span>Journal d’audit ({filteredAudit.length})</span>
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('referentiel')}
          className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md whitespace-nowrap ${
            activeTab === 'referentiel'
              ? 'bg-slate-900 text-white'
              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
          }`}
        >
          <Hospital className="h-3.5 w-3.5" />
          <span>Référentiel (centres, santé, agents)</span>
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('droits')}
          className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md whitespace-nowrap ${
            activeTab === 'droits'
              ? 'bg-slate-900 text-white'
              : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
          }`}
        >
          <KeyRound className="h-3.5 w-3.5" />
          <span>Droits et rôles</span>
        </button>
      </div>

      {activeTab === 'audit' && (
        <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200 space-y-3">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Journal d’audit immuable (audit-service)
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Filtrer par région, période et type d’acte
                </p>
              </div>
              <input
                type="search"
                value={auditFilter}
                onChange={(e) => setAuditFilter(e.target.value)}
                placeholder="Acteur, action ou ressource..."
                className="w-full sm:w-64 rounded-md border border-slate-200 px-3 py-1.5 text-xs text-slate-800 focus:border-blue-700 focus:outline-none"
              />
            </div>

            <div className="flex flex-wrap items-center gap-2.5">
              <select
                value={regionFilter}
                onChange={(e) => setRegionFilter(e.target.value)}
                aria-label="Filtrer l’audit par région"
                className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-700"
              >
                <option value="TOUTES">Toutes les régions</option>
                {CAMEROON_REGIONS.map((r) => (
                  <option key={r} value={r}>
                    Région : {r}
                  </option>
                ))}
              </select>

              <select
                value={periodFilter}
                onChange={(e) =>
                  setPeriodFilter(e.target.value as 'TOUTES' | 'AUJOURD_HUI' | '7J' | '30J')
                }
                aria-label="Filtrer l’audit par période"
                className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-700"
              >
                <option value="TOUTES">Toute la période</option>
                <option value="AUJOURD_HUI">Aujourd’hui</option>
                <option value="7J">7 derniers jours</option>
                <option value="30J">30 derniers jours</option>
              </select>

              <select
                value={typeActeFilter}
                onChange={(e) => setTypeActeFilter(e.target.value as 'TOUS' | ActeType)}
                aria-label="Filtrer l’audit par type d’acte"
                className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-700"
              >
                <option value="TOUS">Tous types d’actes</option>
                <option value="NAISSANCE">Naissances</option>
                <option value="MARIAGE">Mariages</option>
                <option value="DECES">Décès</option>
              </select>
            </div>
          </div>

          <div className="overflow-x-auto">
            {filteredAudit.length === 0 ? (
              <div className="p-8 text-center text-xs text-slate-500">
                Aucune entrée d’audit ne correspond à ces critères.
              </div>
            ) : (
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                    <th className="py-3 px-4">Horodatage</th>
                    <th className="py-3 px-4">Acteur & rôle</th>
                    <th className="py-3 px-4">Région / Type</th>
                    <th className="py-3 px-4">Action</th>
                    <th className="py-3 px-4">Ressource</th>
                    <th className="py-3 px-4">Détails</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-xs">
                  {filteredAudit.map((entry) => {
                    const mairie = mairies.find((m) => m.id === entry.mairieId);
                    const reg = entry.regionNom || mairie?.regionNom || 'National';
                    return (
                      <tr key={entry.id} className="hover:bg-slate-50">
                        <td className="py-3 px-4 font-mono text-slate-500 whitespace-nowrap tabular-nums">
                          {entry.horodatage}
                        </td>
                        <td className="py-3 px-4">
                          <div className="font-medium text-slate-900">{entry.acteurNom}</div>
                          <div className="text-slate-500">{entry.acteurRole}</div>
                        </td>
                        <td className="py-3 px-4 whitespace-nowrap text-slate-600">
                          <div>{reg}</div>
                          {entry.typeActe && (
                            <div className="font-mono text-[11px] text-slate-400">
                              {entry.typeActe}
                            </div>
                          )}
                        </td>
                        <td className="py-3 px-4 font-mono font-medium text-slate-800 whitespace-nowrap">
                          {entry.action}
                        </td>
                        <td className="py-3 px-4 font-mono text-slate-700 whitespace-nowrap">
                          {entry.ressource}
                        </td>
                        <td className="py-3 px-4 text-slate-600">{entry.details}</td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            )}
          </div>
        </div>
      )}

      {activeTab === 'referentiel' && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Régions couvertes</span>
                <MapPin className="h-4 w-4 text-blue-700" />
              </div>
              <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono">
                {CAMEROON_REGIONS.length} régions
              </p>
              <p className="text-xs text-slate-500 mt-1 truncate">
                {CAMEROON_REGIONS.slice(0, 5).join(', ')}…
              </p>
            </div>
            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Communes & centres</span>
                <Building2 className="h-4 w-4 text-slate-600" />
              </div>
              <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono">
                {activeUser.role === 'SUPER_ADMIN' ? mairies.length : 1} centre(s)
              </p>
              <p className="text-xs text-slate-500 mt-1">
                Principaux et secondaires rattachés
              </p>
            </div>
            <div className="bg-white border border-slate-200 rounded-lg p-5">
              <div className="flex items-center justify-between text-xs font-medium text-slate-500">
                <span>Agents & professionnels</span>
                <Users className="h-4 w-4 text-emerald-700" />
              </div>
              <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono">
                {scopedUsers.filter((u) => u.actif).length} actif(s)
              </p>
              <p className="text-xs text-slate-500 mt-1">
                {scopedFormations.length} formation(s) sanitaire(s)
              </p>
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            <div className="lg:col-span-8 bg-white border border-slate-200 rounded-lg overflow-hidden">
              <div className="px-5 py-4 border-b border-slate-200">
                <h3 className="text-base font-semibold text-slate-900">
                  Formations sanitaires rattachées ({scopedFormations.length})
                </h3>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                      <th className="py-3 px-4">Formation sanitaire</th>
                      <th className="py-3 px-4">Commune</th>
                      <th className="py-3 px-4">Mairie de rattachement</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 text-sm">
                    {scopedFormations.map((fs) => {
                      const mairie = mairies.find((m) => m.id === fs.mairieId);
                      return (
                        <tr key={fs.id} className="hover:bg-slate-50">
                          <td className="py-3 px-4">
                            <div className="font-medium text-slate-900">{fs.nom}</div>
                            <div className="text-xs text-slate-500">{fs.type.replace('_', ' ')}</div>
                          </td>
                          <td className="py-3 px-4 text-xs text-slate-600">{fs.communeNom}</td>
                          <td className="py-3 px-4 text-xs text-slate-700">
                            {mairie?.nom || fs.mairieId}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>

            <form
              onSubmit={handleCreateFormation}
              className="lg:col-span-4 bg-white border border-slate-200 rounded-lg p-5 space-y-4"
            >
              <h3 className="text-sm font-semibold text-slate-900">
                Rattacher une formation sanitaire
              </h3>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom de l’établissement
                </label>
                <input
                  type="text"
                  required
                  value={fsNom}
                  onChange={(e) => setFsNom(e.target.value)}
                  placeholder="Ex: Hôpital Gynéco-Obstétrique"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">Catégorie</label>
                <select
                  value={fsType}
                  onChange={(e) => setFsType(e.target.value as FormationSanitaire['type'])}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  <option value="HOPITAL_CENTRAL">Hôpital Central</option>
                  <option value="HOPITAL_REGIONAL">Hôpital Régional</option>
                  <option value="CMA">CMA</option>
                  <option value="CLINIQUE">Clinique agréée</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Mairie destinataire
                </label>
                <select
                  value={fsMairieId}
                  onChange={(e) => setFsMairieId(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  {(activeUser.role === 'SUPER_ADMIN'
                    ? mairies
                    : mairies.filter((m) => m.id === activeUser.mairieId)
                  ).map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.nom}
                    </option>
                  ))}
                </select>
              </div>
              <button
                type="submit"
                className="w-full inline-flex items-center justify-center gap-1.5 rounded-md bg-blue-700 px-4 py-2 text-xs font-medium text-white hover:bg-blue-800"
              >
                <Plus className="h-3.5 w-3.5" />
                <span>Enregistrer la formation sanitaire</span>
              </button>
            </form>
          </div>
        </div>
      )}

      {activeTab === 'droits' && (
        <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200">
            <h3 className="text-base font-semibold text-slate-900">
              Gestion des droits et des rôles (RBAC)
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">
              Activez ou retirez les permissions applicatives par rôle (chaque modification est
              journalisée).
            </p>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-[11px] font-medium text-slate-500">
                  <th className="py-3 px-4 sticky left-0 bg-slate-50">Rôle</th>
                  {PERMISSION_COLUMNS.map((col) => (
                    <th key={col.code} className="py-3 px-2.5 text-center whitespace-nowrap">
                      {col.label}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-xs">
                {MANAGED_ROLES.map((role) => {
                  const perms = rolePermissions[role] || [];
                  return (
                    <tr key={role} className="hover:bg-slate-50">
                      <td className="py-3 px-4 font-medium text-slate-900 whitespace-nowrap sticky left-0 bg-white">
                        {getRoleLabel(role)}
                      </td>
                      {PERMISSION_COLUMNS.map((col) => {
                        const checked = perms.includes(col.code);
                        return (
                          <td key={col.code} className="py-3 px-2.5 text-center">
                            <input
                              type="checkbox"
                              checked={checked}
                              onChange={() => onToggleRolePermission(role, col.code)}
                              aria-label={`${getRoleLabel(role)} - ${col.label}`}
                              className="h-4 w-4 rounded border-slate-300 text-blue-700 focus:ring-blue-600 cursor-pointer"
                            />
                          </td>
                        );
                      })}
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};
