import React from 'react';
import { Printer, ShieldAlert, ShieldCheck, X } from 'lucide-react';
import { QRCodeSVG } from 'qrcode.react';
import type { ActeEtatCivil } from '../types/etatCivil';
import { getActeTypeLabel } from '../services/etatCivilApi';

interface ActeOfficielModalProps {
  acte: ActeEtatCivil;
  onClose: () => void;
}

export const ActeOfficielModal: React.FC<ActeOfficielModalProps> = ({ acte, onClose }) => {
  const handlePrint = () => {
    window.print();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/60 p-2 sm:p-4 overflow-y-auto">
      <div className="bg-white rounded-lg border border-slate-200 w-full max-w-3xl my-2 sm:my-8 overflow-hidden shadow-xl print-only-document">
        <div className="flex flex-wrap items-center justify-between gap-3 px-4 sm:px-6 py-3.5 sm:py-4 border-b border-slate-200 bg-slate-50 no-print">
          <div className="min-w-0">
            <h3 className="text-sm font-semibold text-slate-900 truncate">
              Aperçu officiel · {acte.numeroNational}
            </h3>
            <p className="text-xs text-slate-500">
              Document immuable généré par document-service (PDF / QR Code X.509)
            </p>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={handlePrint}
              className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-3.5 py-2 text-xs font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap"
            >
              <Printer className="h-3.5 w-3.5" />
              <span>Imprimer / PDF</span>
            </button>
            <button
              type="button"
              onClick={onClose}
              className="p-2 text-slate-500 hover:text-slate-900 rounded-md hover:bg-slate-200/60"
              aria-label="Fermer l’aperçu"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>

        <div className="p-5 sm:p-10 bg-white text-slate-900 space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 border-b border-slate-300">
            <div className="space-y-1 text-xs">
              <p className="font-bold tracking-wide text-slate-900">RÉPUBLIQUE DU CAMEROUN</p>
              <p className="text-slate-600 italic">Paix — Travail — Patrie</p>
              <p className="pt-2 font-semibold text-slate-800">
                Région : {acte.regionNom} · Commune : {acte.communeNom}
              </p>
              <p className="text-slate-700">{acte.mairieNom}</p>
            </div>

            <div className="sm:text-right space-y-1">
              <p className="text-xs font-medium text-slate-500">Numéro National Unique</p>
              <p className="font-mono text-sm font-semibold text-slate-900">
                {acte.numeroNational}
              </p>
              {acte.nipu && (
                <p className="font-mono text-xs text-blue-800 font-medium">NIPU : {acte.nipu}</p>
              )}
              <p className="text-xs text-slate-500">
                Établi le <span className="font-mono">{acte.dateEtablissement}</span>
              </p>
            </div>
          </div>

          {acte.statut === 'REVOQUE' && (
            <div className="flex items-start gap-3 p-4 rounded-md bg-red-50 border border-red-200 text-red-900 text-xs">
              <ShieldAlert className="h-5 w-5 text-red-700 shrink-0 mt-0.5" />
              <div>
                <p className="font-semibold">ACTE RÉVOQUÉ LE {acte.dateRevocation}</p>
                <p className="mt-1">{acte.motifRevocation}</p>
              </div>
            </div>
          )}

          <div className="text-center py-2">
            <h4 className="text-xl font-bold tracking-tight text-slate-900">
              Acte de {getActeTypeLabel(acte.type)}
            </h4>
            <p className="text-xs text-slate-500 mt-1">
              {acte.statut === 'RECONSTITUE'
                ? `Acte reconstitué d’après registre papier (${acte.tomeRegistre || 'Tome'} · ${acte.folioRegistre || 'Folio'})`
                : 'Extrait certifié conforme au registre numérique national'}
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-8 gap-y-4 py-4 border-y border-slate-200 text-sm">
            <div>
              <p className="text-xs text-slate-500">Nom et prénoms du titulaire</p>
              <p className="font-semibold text-slate-900 mt-0.5">
                {acte.titulaireNom} {acte.titulairePrenom}
              </p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Sexe</p>
              <p className="font-medium text-slate-900 mt-0.5">
                {acte.sexe === 'M' ? 'Masculin' : 'Féminin'}
              </p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Date de l’événement</p>
              <p className="font-mono text-slate-900 mt-0.5">{acte.dateEvenement}</p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Lieu de l’événement</p>
              <p className="font-medium text-slate-900 mt-0.5">{acte.lieuEvenement}</p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Père</p>
              <p className="font-medium text-slate-900 mt-0.5">{acte.nomPere || 'Non renseigné'}</p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Mère</p>
              <p className="font-medium text-slate-900 mt-0.5">{acte.nomMere || 'Non renseigné'}</p>
            </div>
            {acte.conjointNom && (
              <>
                <div>
                  <p className="text-xs text-slate-500">Conjoint(e)</p>
                  <p className="font-medium text-slate-900 mt-0.5">{acte.conjointNom}</p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">Régime matrimonial</p>
                  <p className="font-medium text-slate-900 mt-0.5">
                    {acte.regimeMatrimonial || 'Communauté de biens'}
                  </p>
                </div>
              </>
            )}
          </div>

          <div className="space-y-2">
            <h5 className="text-xs font-semibold text-slate-700">Mentions marginales</h5>
            {acte.mentionsMarginal.length === 0 ? (
              <p className="text-xs text-slate-500 italic">
                Néant — Aucune mention marginale portée à ce jour.
              </p>
            ) : (
              <ul className="space-y-2">
                {acte.mentionsMarginal.map((m) => (
                  <li
                    key={m.id}
                    className="text-xs text-slate-800 border border-slate-200 rounded-md p-3 bg-slate-50"
                  >
                    <div className="flex items-center justify-between font-medium text-slate-700 mb-1">
                      <span>Mention de {m.type.toLowerCase()}</span>
                      <span className="font-mono">{m.dateMention}</span>
                    </div>
                    <p>{m.contenu}</p>
                    <p className="text-slate-500 mt-1">
                      Officier : {m.officierNom} · Réf. {m.referenceDocument}
                    </p>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="pt-4 border-t border-slate-300 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6">
            <div className="space-y-1.5 text-xs">
              <div className="inline-flex items-center gap-1.5 font-semibold text-emerald-800">
                <ShieldCheck className="h-4 w-4" />
                <span>Signature électronique certifiée ({acte.signature.algorithme})</span>
              </div>
              <p className="text-slate-700">
                Signé par : <span className="font-medium">{acte.signature.officierNom}</span>
                {acte.signature.coSignataireSecretaire && (
                  <> · Secrétaire : <span className="font-medium">{acte.signature.coSignataireSecretaire}</span></>
                )}
              </p>
              <p className="text-slate-500 font-mono">
                Certificat : {acte.signature.certificatId}
                {acte.registreCode ? ` · Registre : ${acte.registreCode}` : ''}
              </p>
              <p className="text-slate-500 font-mono">
                Statut BUNEC : {acte.transmisBunec ? `Archivé & transmis (${acte.dateTransmissionBunec || acte.dateEtablissement})` : 'En cours de transmission'}
              </p>
              <p className="text-slate-500 font-mono break-all max-w-md">
                SHA-256 : {acte.signature.empreinteSha256}
              </p>
              <p className="text-slate-500 font-mono">Horodatage : {acte.signature.horodatage}</p>
            </div>

            <div className="flex flex-col items-center gap-1.5 p-3 border border-slate-200 rounded-md bg-white shrink-0">
              <QRCodeSVG value={acte.qrPayload} size={104} level="M" />
              <span className="font-mono text-[10px] text-slate-500">
                Vérification EtatCivil+
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
