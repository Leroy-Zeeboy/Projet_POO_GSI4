import React, { useMemo, useState } from 'react';
import {
  Building2,
  CheckCircle2,
  KeyRound,
  Plus,
  RefreshCw,
  Search,
  ShieldAlert,
  X,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  Declaration,
  MairieTenant,
  UtilisateurSysteme,
} from '../types/etatCivil';
import { CAMEROON_REGIONS } from '../data/mockRegistryData';

interface SuperAdminMairiesViewProps {
  mairies: MairieTenant[];
  users: UtilisateurSysteme[];
  actes: ActeEtatCivil[];
  declarations: Declaration[];
  onRegisterMairie: (payload: {
    communeNom: string;
    regionNom: string;
    nom: string;
    typeCentre: 'PRINCIPAL' | 'SECONDAIRE';
    maireNom: string;
    maireEmail: string;
    maireTelephone: string;
  }) => { mairie: MairieTenant; identifiant: string; codeAcces: string };
  onResendMairieCode: (mairieId: string) => {
    mairie: MairieTenant;
    nouveauCode: string;
  } | null;
  onToggleMairieStatus: (mairieId: string) => void;
}

export const SuperAdminMairiesView: React.FC<SuperAdminMairiesViewProps> = ({
  mairies,
  users,
  actes,
  declarations,
  onRegisterMairie,
  onResendMairieCode,
  onToggleMairieStatus,
}) => {
  const [regionFilter, setRegionFilter] = useState('TOUTES');
  const [searchQuery, setSearchQuery] = useState('');
  const [showCreateModal, setShowCreateModal] = useState(false);

  // Formulaire nouvelle mairie
  const [communeNom, setCommuneNom] = useState('');
  const [regionNom, setRegionNom] = useState('Centre');
  const [nomCentre, setNomCentre] = useState('');
  const [typeCentre, setTypeCentre] = useState<'PRINCIPAL' | 'SECONDAIRE'>('PRINCIPAL');
  const [maireNom, setMaireNom] = useState('');
  const [maireEmail, setMaireEmail] = useState('');
  const [maireTelephone, setMaireTelephone] = useState('');

  // Notification de renvoi de code / création
  const [credentialBanner, setCredentialBanner] = useState<{
    titre: string;
    mairieNom: string;
    destinataire: string;
    identifiant: string;
    codeAcces: string;
  } | null>(null);

  const filteredMairies = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return mairies.filter((m) => {
      if (regionFilter !== 'TOUTES' && m.regionNom !== regionFilter) return false;
      if (!q) return true;
      return (
        m.nom.toLowerCase().includes(q) ||
        m.communeNom.toLowerCase().includes(q) ||
        m.codeMairie.toLowerCase().includes(q) ||
        m.maireNom.toLowerCase().includes(q)
      );
    });
  }, [mairies, regionFilter, searchQuery]);

  const handleCreateSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!communeNom.trim() || !maireNom.trim()) return;
    const result = onRegisterMairie({
      communeNom: communeNom.trim(),
      regionNom,
      nom: nomCentre.trim() || `Mairie de ${communeNom.trim()}`,
      typeCentre,
      maireNom: maireNom.trim(),
      maireEmail: maireEmail.trim() || 'mairie@etatcivil.cm',
      maireTelephone: maireTelephone.trim() || '677000000',
    });

    setCredentialBanner({
      titre: 'Nouvelle mairie enregistrée · Codes d’inscription générés pour le Maire',
      mairieNom: result.mairie.nom,
      destinataire: `${result.mairie.maireEmail} · +237 ${result.mairie.maireTelephone}`,
      identifiant: `${result.mairie.codeMairie} (ou ${result.identifiant})`,
      codeAcces: result.codeAcces,
    });

    setCommuneNom('');
    setNomCentre('');
    setMaireNom('');
    setMaireEmail('');
    setMaireTelephone('');
    setShowCreateModal(false);
  };

  const handleResendCodes = (mairieId: string) => {
    const res = onResendMairieCode(mairieId);
    if (!res) return;
    setCredentialBanner({
      titre: 'Nouveaux codes régénérés et renvoyés au Maire',
      mairieNom: res.mairie.nom,
      destinataire: `${res.mairie.maireEmail} · SMS +237 ${res.mairie.maireTelephone}`,
      identifiant: res.mairie.identifiantConnexion,
      codeAcces: res.nouveauCode,
    });
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Mairies du Cameroun
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Enregistrement des communes et renvoi des codes perdus.
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowCreateModal(true)}
          className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0 self-start sm:self-auto"
        >
          <Plus className="h-4 w-4" />
          <span>Enregistrer une mairie</span>
        </button>
      </div>

      {/* Confirmation renvoi / création de codes */}
      {credentialBanner && (
        <div className="bg-emerald-50 border border-emerald-200 rounded-lg p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2 text-sm font-semibold text-emerald-900">
              <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0" />
              <span>{credentialBanner.titre}</span>
            </div>
            <p className="text-xs text-emerald-800">
              {credentialBanner.mairieNom} · Transmis à {credentialBanner.destinataire}
            </p>
            <div className="pt-1 flex flex-wrap items-center gap-4 font-mono text-xs text-slate-900">
              <span>
                Code Mairie / Identifiant : <strong>{credentialBanner.identifiant}</strong>
              </span>
              <span>
                Code d’activation Maire : <strong>{credentialBanner.codeAcces}</strong>
              </span>
            </div>
          </div>
          <button
            type="button"
            onClick={() => setCredentialBanner(null)}
            className="text-xs font-medium text-emerald-900 hover:underline self-start sm:self-center"
          >
            Fermer
          </button>
        </div>
      )}

      {/* KPI Nationaux Mairies */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        <div className="bg-white border border-slate-200 rounded-lg p-4">
          <p className="text-xs font-medium text-slate-500">Mairies enregistrées</p>
          <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono tabular-nums">
            {mairies.length}
          </p>
        </div>
        <div className="bg-white border border-slate-200 rounded-lg p-4">
          <p className="text-xs font-medium text-slate-500">Mairies actives</p>
          <p className="mt-2 text-2xl font-semibold text-emerald-700 font-mono tabular-nums">
            {mairies.filter((m) => m.statut === 'ACTIVE').length}
          </p>
        </div>
        <div className="bg-white border border-slate-200 rounded-lg p-4">
          <p className="text-xs font-medium text-slate-500">Agents habilités (total)</p>
          <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono tabular-nums">
            {users.filter((u) => u.role !== 'SUPER_ADMIN' && u.role !== 'MAIRE').length}
          </p>
        </div>
        <div className="bg-white border border-slate-200 rounded-lg p-4">
          <p className="text-xs font-medium text-slate-500">Actes nationaux signés</p>
          <p className="mt-2 text-2xl font-semibold text-slate-900 font-mono tabular-nums">
            {actes.filter((a) => a.statut !== 'REVOQUE').length}
          </p>
        </div>
      </div>

      {/* Filtres */}
      <div className="bg-white border border-slate-200 rounded-lg p-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <label htmlFor="super-region-filter" className="text-xs font-medium text-slate-600">
            Région
          </label>
          <select
            id="super-region-filter"
            value={regionFilter}
            onChange={(e) => setRegionFilter(e.target.value)}
            className="rounded-md border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium text-slate-800 focus:border-blue-700 focus:outline-none"
          >
            <option value="TOUTES">Toutes les régions ({mairies.length})</option>
            {CAMEROON_REGIONS.map((reg) => (
              <option key={reg} value={reg}>
                {reg}
              </option>
            ))}
          </select>
        </div>

        <div className="relative">
          <Search className="h-3.5 w-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="search"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Rechercher commune, code ou maire..."
            className="w-full sm:w-72 rounded-md border border-slate-200 pl-8 pr-3 py-1.5 text-xs text-slate-800 focus:border-blue-700 focus:outline-none"
          />
        </div>
      </div>

      {/* Tableau des Mairies */}
      <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                <th className="py-3 px-4">Code & Mairie</th>
                <th className="py-3 px-4">Maire responsable</th>
                <th className="py-3 px-4">Identifiants actuels</th>
                <th className="py-3 px-4">Activité</th>
                <th className="py-3 px-4">Statut</th>
                <th className="py-3 px-4 text-right">Actions accès</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-sm">
              {filteredMairies.length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-10 px-4 text-center text-xs text-slate-500">
                    Aucune mairie enregistrée. Cliquez sur « Enregistrer une mairie » pour créer
                    une commune et générer ses codes d’activation.
                  </td>
                </tr>
              ) : (
                filteredMairies.map((m) => {
                  const nbAgents = users.filter(
                    (u) => u.mairieId === m.id && u.role !== 'MAIRE'
                  ).length;
                  const nbActes = actes.filter((a) => a.mairieId === m.id).length;
                  const nbDecl = declarations.filter((d) => d.mairieId === m.id).length;

                  return (
                    <tr key={m.id} className="hover:bg-slate-50 transition-colors">
                      <td className="py-3.5 px-4">
                        <div className="flex items-center gap-2">
                          <Building2 className="h-4 w-4 text-slate-400 shrink-0" />
                          <div>
                            <div className="font-medium text-slate-900">{m.nom}</div>
                            <div className="text-xs text-slate-500 font-mono">
                              {m.codeMairie} · {m.regionNom}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td className="py-3.5 px-4 text-xs">
                        <div className="font-medium text-slate-900">{m.maireNom}</div>
                        <div className="text-slate-500">
                          {m.maireEmail} · {m.maireTelephone}
                        </div>
                        <div className="mt-0.5 text-[11px] font-medium">
                          {m.maireInscrit ? (
                            <span className="text-emerald-700">Compte Maire inscrit</span>
                          ) : (
                            <span className="text-amber-700">
                              En attente d’inscription du Maire
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="py-3.5 px-4 font-mono text-xs">
                        <div className="text-slate-800">{m.identifiantConnexion}</div>
                        <div className="text-slate-500">Activation : {m.codeAcces}</div>
                        {m.dernierRenvoiCode && (
                          <div className="text-[11px] text-amber-700 mt-0.5">
                            Renvoyé le {m.dernierRenvoiCode}
                          </div>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-xs font-mono tabular-nums text-slate-600 whitespace-nowrap">
                        {nbAgents} agent(s) · {nbDecl} décl. · {nbActes} acte(s)
                      </td>
                      <td className="py-3.5 px-4 text-xs font-medium whitespace-nowrap">
                        {m.statut === 'ACTIVE' ? (
                          <span className="text-emerald-700">Active</span>
                        ) : (
                          <span className="inline-flex items-center gap-1 text-red-700">
                            <ShieldAlert className="h-3.5 w-3.5" />
                            Suspendue
                          </span>
                        )}
                      </td>
                      <td className="py-3.5 px-4 text-right whitespace-nowrap">
                        <div className="inline-flex items-center gap-2">
                          <button
                            type="button"
                            onClick={() => handleResendCodes(m.id)}
                            className="inline-flex items-center gap-1.5 text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-blue-200 hover:border-blue-700 transition-colors"
                            title="Régénérer et renvoyer un nouveau code au Maire"
                          >
                            <RefreshCw className="h-3.5 w-3.5" />
                            <span>Renvoyer les codes</span>
                          </button>
                          <button
                            type="button"
                            onClick={() => onToggleMairieStatus(m.id)}
                            className="text-xs font-medium text-slate-700 hover:text-slate-900 px-2.5 py-1.5 rounded border border-slate-200 hover:border-slate-400 transition-colors"
                          >
                            {m.statut === 'ACTIVE' ? 'Suspendre' : 'Réactiver'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Modal Enregistrement d'une nouvelle Mairie */}
      {showCreateModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-lg my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div className="flex items-center gap-2">
                <KeyRound className="h-4 w-4 text-blue-700" />
                <h3 className="text-base font-semibold text-slate-900">
                  Enregistrer une mairie camerounaise
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setShowCreateModal(false)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <form onSubmit={handleCreateSubmit} className="p-5 sm:p-6 space-y-4 overflow-y-auto">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Région
                  </label>
                  <select
                    value={regionNom}
                    onChange={(e) => setRegionNom(e.target.value)}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    {CAMEROON_REGIONS.map((r) => (
                      <option key={r} value={r}>
                        {r}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Type de centre
                  </label>
                  <select
                    value={typeCentre}
                    onChange={(e) => setTypeCentre(e.target.value as 'PRINCIPAL' | 'SECONDAIRE')}
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  >
                    <option value="PRINCIPAL">Centre principal</option>
                    <option value="SECONDAIRE">Centre secondaire</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Commune
                </label>
                <input
                  type="text"
                  required
                  value={communeNom}
                  onChange={(e) => setCommuneNom(e.target.value)}
                  placeholder="Ex: Kribi 1er, Limbé 1er, Bertoua 1er"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Intitulé officiel de la mairie
                </label>
                <input
                  type="text"
                  value={nomCentre}
                  onChange={(e) => setNomCentre(e.target.value)}
                  placeholder="Ex: Mairie de Kribi 1er"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>

              <div className="pt-2 border-t border-slate-100 space-y-3">
                <p className="text-xs font-semibold text-slate-700">
                  Maire destinataire (recevra un code d’activation pour créer son compte)
                </p>
                <div>
                  <label className="block text-xs font-medium text-slate-700 mb-1">
                    Nom complet du Maire
                  </label>
                  <input
                    type="text"
                    required
                    value={maireNom}
                    onChange={(e) => setMaireNom(e.target.value)}
                    placeholder="Ex: M. Sabikanda Pierre"
                    className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                  />
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-medium text-slate-700 mb-1">
                      E-mail officiel
                    </label>
                    <input
                      type="email"
                      required
                      value={maireEmail}
                      onChange={(e) => setMaireEmail(e.target.value)}
                      placeholder="maire@commune.cm"
                      className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-slate-700 mb-1">
                      Téléphone (SMS codes)
                    </label>
                    <input
                      type="tel"
                      required
                      value={maireTelephone}
                      onChange={(e) => setMaireTelephone(e.target.value)}
                      placeholder="6XXXXXXXX"
                      className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                    />
                  </div>
                </div>
              </div>

              <div className="flex justify-end gap-3 pt-3">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2 text-sm text-slate-700 border border-slate-200 rounded-md"
                >
                  Annuler
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-md"
                >
                  Enregistrer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
