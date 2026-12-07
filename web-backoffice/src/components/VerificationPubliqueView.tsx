import React, { useState } from 'react';
import { QrCode, Search, ShieldAlert, ShieldCheck, ShieldQuestion } from 'lucide-react';
import type { ActeEtatCivil } from '../types/etatCivil';
import {
  getActeTypeLabel,
} from '../services/etatCivilApi';
import {
  verifyPublicAct,
} from '../services/mockBackend';

interface VerificationPubliqueViewProps {
  actes: ActeEtatCivil[];
  onRecordVerificationAudit: (query: string, verdict: string) => void;
}

export const VerificationPubliqueView: React.FC<VerificationPubliqueViewProps> = ({
  actes,
  onRecordVerificationAudit,
}) => {
  const [query, setQuery] = useState('CM-CE-YDE1-2026-N-004812');
  const [result, setResult] = useState<ReturnType<typeof verifyPublicAct> | null>(() =>
    verifyPublicAct('CM-CE-YDE1-2026-N-004812', actes)
  );

  const runVerification = (inputQuery: string) => {
    const res = verifyPublicAct(inputQuery, actes);
    setResult(res);
    onRecordVerificationAudit(inputQuery, res.verdict);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim()) return;
    runVerification(query);
  };

  const handleSimulatePreset = (value: string) => {
    setQuery(value);
    runVerification(value);
  };

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">
          Vérification publique par QR code
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Contrôle d’authenticité sans exposition de données personnelles.
        </p>
      </div>

      <div className="bg-white border border-slate-200 rounded-lg p-6 space-y-5">
        <form onSubmit={handleSubmit} className="space-y-3">
          <label
            htmlFor="qr-verify-input"
            className="block text-xs font-semibold text-slate-700"
          >
            Numéro national de l’acte ou contenu scanné du QR code
          </label>
          <div className="flex flex-col sm:flex-row gap-3">
            <div className="relative flex-1">
              <QrCode className="h-4 w-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="qr-verify-input"
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Ex: CM-CE-YDE1-2026-N-004812 ou ETATCIVIL+|..."
                className="w-full rounded-md border border-slate-200 pl-10 pr-4 py-2.5 text-sm font-mono text-slate-900 focus:border-blue-700 focus:outline-none focus:ring-1 focus:ring-blue-700"
              />
            </div>
            <button
              type="submit"
              className="inline-flex items-center justify-center gap-2 rounded-md bg-blue-700 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0"
            >
              <Search className="h-4 w-4" />
              <span>Vérifier l’acte</span>
            </button>
          </div>
        </form>

        <div className="flex flex-wrap items-center gap-2 pt-1 text-xs">
          <span className="text-slate-500">Tests rapides :</span>
          <button
            type="button"
            onClick={() => handleSimulatePreset('CM-CE-YDE1-2026-N-004812')}
            className="px-2.5 py-1 rounded border border-slate-200 text-slate-700 hover:border-blue-700 hover:text-blue-800 font-mono"
          >
            Acte authentique
          </button>
          <button
            type="button"
            onClick={() => handleSimulatePreset('CM-OU-BAF1-1994-N-001209')}
            className="px-2.5 py-1 rounded border border-slate-200 text-slate-700 hover:border-blue-700 hover:text-blue-800 font-mono"
          >
            Acte reconstitué
          </button>
          <button
            type="button"
            onClick={() => handleSimulatePreset('CM-CE-YDE1-2024-N-001999')}
            className="px-2.5 py-1 rounded border border-slate-200 text-slate-700 hover:border-red-600 hover:text-red-800 font-mono"
          >
            Acte révoqué
          </button>
          <button
            type="button"
            onClick={() => handleSimulatePreset('CM-XX-FAUX-2025-N-999999')}
            className="px-2.5 py-1 rounded border border-slate-200 text-slate-700 hover:border-slate-400 font-mono"
          >
            Numéro inconnu
          </button>
        </div>
      </div>

      {result && (
        <div
          className={`rounded-lg border p-6 space-y-4 ${
            result.verdict === 'AUTHENTIQUE'
              ? 'bg-emerald-50 border-emerald-200'
              : result.verdict === 'REVOQUE'
              ? 'bg-red-50 border-red-200'
              : 'bg-slate-100 border-slate-300'
          }`}
        >
          <div className="flex items-start gap-3">
            {result.verdict === 'AUTHENTIQUE' ? (
              <ShieldCheck className="h-7 w-7 text-emerald-700 shrink-0" />
            ) : result.verdict === 'REVOQUE' ? (
              <ShieldAlert className="h-7 w-7 text-red-700 shrink-0" />
            ) : (
              <ShieldQuestion className="h-7 w-7 text-slate-600 shrink-0" />
            )}
            <div>
              <h3
                className={`text-lg font-bold ${
                  result.verdict === 'AUTHENTIQUE'
                    ? 'text-emerald-900'
                    : result.verdict === 'REVOQUE'
                    ? 'text-red-900'
                    : 'text-slate-900'
                }`}
              >
                {result.verdict === 'AUTHENTIQUE'
                  ? 'AUTHENTIQUE — Acte certifié valide'
                  : result.verdict === 'REVOQUE'
                  ? 'RÉVOQUÉ — Acte annulé et non valide'
                  : 'INCONNU — Aucun acte correspondant dans le registre'}
              </h3>
              <p className="text-xs text-slate-700 mt-1">
                {result.verdict === 'AUTHENTIQUE'
                  ? 'La signature électronique X.509 est valide. Conformément à la protection des données, l’identité nominative complète n’est pas affichée publiquement.'
                  : result.verdict === 'REVOQUE'
                  ? 'Cet acte a été révoqué par l’autorité compétente. Ne pas l’accepter pour une démarche administrative.'
                  : 'Vérifiez la saisie du numéro national ou scannez à nouveau le QR code imprimé sur le document.'}
              </p>
            </div>
          </div>

          {result.actePublic && (
            <div className="bg-white rounded-md border border-slate-200 p-4 grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
              <div>
                <p className="text-slate-500">Numéro national</p>
                <p className="font-mono font-semibold text-slate-900 mt-0.5">
                  {result.actePublic.numeroNational}
                </p>
              </div>
              <div>
                <p className="text-slate-500">Nature & statut registre</p>
                <p className="font-medium text-slate-900 mt-0.5">
                  Acte de {getActeTypeLabel(result.actePublic.type)} ·{' '}
                  {result.actePublic.statut === 'RECONSTITUE'
                    ? 'Reconstitué'
                    : result.actePublic.statut === 'REVOQUE'
                    ? 'Révoqué'
                    : 'Actif'}
                </p>
              </div>
              <div>
                <p className="text-slate-500">Centre émetteur</p>
                <p className="font-medium text-slate-900 mt-0.5">
                  {result.actePublic.centreNom} ({result.actePublic.regionNom})
                </p>
              </div>
              <div>
                <p className="text-slate-500">Date d’établissement & empreinte</p>
                <p className="font-mono text-slate-900 mt-0.5">
                  {result.actePublic.dateEtablissement} · {result.actePublic.empreintePartielle}
                </p>
              </div>
              {result.actePublic.motifRevocation && (
                <div className="sm:col-span-2 pt-2 border-t border-slate-100 text-red-800">
                  <span className="font-semibold">Motif de révocation :</span>{' '}
                  {result.actePublic.motifRevocation}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
