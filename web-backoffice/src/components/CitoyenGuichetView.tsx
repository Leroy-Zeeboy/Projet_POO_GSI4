import React, { useMemo, useState } from 'react';
import {
  CheckCircle2,
  CreditCard,
  Download,
  Mail,
  MessageSquare,
  Search,
  Smartphone,
  Store,
  X,
} from 'lucide-react';
import type {
  ActeEtatCivil,
  DeliveryMode,
  DemandeCopie,
  NotificationLog,
  PaymentOperator,
  UtilisateurSysteme,
} from '../types/etatCivil';
import { formatFcfa } from '../services/etatCivilApi';

interface CitoyenGuichetViewProps {
  actes: ActeEtatCivil[];
  demandes: DemandeCopie[];
  notifications: NotificationLog[];
  activeUser?: UtilisateurSysteme | null;
  onCreateDemande: (payload: {
    numeroActe: string;
    typeDocument: 'COPIE_INTEGRALE' | 'EXTRAIT';
    modeDelivrance: DeliveryMode;
    demandeurNom: string;
    demandeurTelephone: string;
    demandeurEmail: string;
    operateur?: PaymentOperator;
    numeroPaiement?: string;
    paiementSurPlace?: boolean;
  }) => DemandeCopie;
  onDeliverAtGuichet?: (demandeId: string) => void;
  onPreviewActeByNumber: (numeroNational: string) => void;
}

export const CitoyenGuichetView: React.FC<CitoyenGuichetViewProps> = ({
  actes,
  demandes,
  notifications,
  activeUser,
  onCreateDemande,
  onDeliverAtGuichet,
  onPreviewActeByNumber,
}) => {
  const validActes = actes.filter((a) => a.statut !== 'REVOQUE');
  const [numeroActe, setNumeroActe] = useState(validActes[0]?.numeroNational || '');
  const [typeDocument, setTypeDocument] = useState<'COPIE_INTEGRALE' | 'EXTRAIT'>('COPIE_INTEGRALE');
  const [modeDelivrance, setModeDelivrance] = useState<DeliveryMode>('PDF_EN_LIGNE');
  const [demandeurNom, setDemandeurNom] = useState(
    activeUser?.role === 'DECLARANT' ? activeUser.nomComplet : ''
  );
  const [demandeurTel, setDemandeurTel] = useState(activeUser?.telephone || '677412890');
  const [demandeurEmail, setDemandeurEmail] = useState(
    activeUser?.role === 'DECLARANT' ? activeUser.email : ''
  );
  const [trackQuery, setTrackQuery] = useState('');

  // Mobile money checkout modal
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [operateur, setOperateur] = useState<PaymentOperator>('MTN_MOMO');
  const [numeroPaiement, setNumeroPaiement] = useState('677412890');
  const [paymentProcessing, setPaymentProcessing] = useState(false);
  const [lastCreatedDemande, setLastCreatedDemande] = useState<DemandeCopie | null>(null);

  const isGuichetStaff =
    activeUser != null &&
    ['SECRETAIRE', 'CHEF_BUREAU', 'AGENT_GUICHET', 'OFFICIER', 'MAIRE'].includes(
      activeUser.role
    );

  const tarifFcfa =
    (typeDocument === 'COPIE_INTEGRALE' ? 1000 : 500) + 500;

  const filteredDemandes = useMemo(() => {
    const q = trackQuery.trim().toLowerCase();
    if (!q) return demandes;
    return demandes.filter(
      (d) =>
        d.reference.toLowerCase().includes(q) ||
        d.demandeurNom.toLowerCase().includes(q) ||
        d.numeroActe.toLowerCase().includes(q)
    );
  }, [demandes, trackQuery]);

  const handleOpenPayment = (e: React.FormEvent) => {
    e.preventDefault();
    if (!numeroActe.trim() || !demandeurNom.trim()) return;
    setNumeroPaiement(demandeurTel);
    setShowPaymentModal(true);
  };

  const handleRequestGuichetPaymentLater = () => {
    if (!numeroActe.trim() || !demandeurNom.trim()) return;
    const created = onCreateDemande({
      numeroActe: numeroActe.trim(),
      typeDocument,
      modeDelivrance: 'RETRAIT_GUICHET',
      demandeurNom: demandeurNom.trim(),
      demandeurTelephone: demandeurTel.trim(),
      demandeurEmail: demandeurEmail.trim() || 'citoyen@etatcivil.cm',
      paiementSurPlace: true,
    });
    setLastCreatedDemande(created);
    if (activeUser?.role !== 'DECLARANT') {
      setDemandeurNom('');
      setDemandeurEmail('');
    }
  };

  const handleConfirmPayment = () => {
    setPaymentProcessing(true);
    setTimeout(() => {
      const created = onCreateDemande({
        numeroActe: numeroActe.trim(),
        typeDocument,
        modeDelivrance,
        demandeurNom: demandeurNom.trim(),
        demandeurTelephone: demandeurTel.trim(),
        demandeurEmail: demandeurEmail.trim() || 'citoyen@etatcivil.cm',
        operateur,
        numeroPaiement: numeroPaiement.trim(),
      });
      setPaymentProcessing(false);
      setShowPaymentModal(false);
      setLastCreatedDemande(created);
      if (activeUser?.role !== 'DECLARANT') {
        setDemandeurNom('');
        setDemandeurEmail('');
      }
    }, 450);
  };

  return (
    <div className="space-y-8">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">
          {isGuichetStaff
            ? 'Guichet communal & Délivrance des copies'
            : 'Services aux citoyens · Copies & Mobile Money'}
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Demande de copie intégrale ou d’extrait, paiement Mobile Money (MTN MoMo / Orange Money),
          délivrance au guichet par le secrétariat et notifications SMS / e-mail.
        </p>
      </div>

      {lastCreatedDemande && (
        <div className="p-4 rounded-lg bg-emerald-50 border border-emerald-200 flex flex-col sm:flex-row sm:items-center justify-between gap-4 text-sm text-emerald-900">
          <div className="flex items-start gap-2.5">
            <CheckCircle2 className="h-5 w-5 text-emerald-700 shrink-0 mt-0.5" />
            <div>
              <p className="font-semibold">
                {lastCreatedDemande.referencePaiement
                  ? `Paiement Mobile Money confirmé (${lastCreatedDemande.referencePaiement})`
                  : `Demande enregistrée pour retrait au guichet (${lastCreatedDemande.reference})`}
              </p>
              <p className="text-xs text-emerald-800 mt-0.5">
                Demande {lastCreatedDemande.reference} · Notification envoyée via la passerelle SMS /
                e-mail.
              </p>
            </div>
          </div>
          {lastCreatedDemande.statut === 'DELIVREE' && (
            <button
              type="button"
              onClick={() => onPreviewActeByNumber(lastCreatedDemande.numeroActe)}
              className="inline-flex items-center gap-1.5 rounded-md bg-blue-700 px-3.5 py-2 text-xs font-medium text-white hover:bg-blue-800 whitespace-nowrap shrink-0"
            >
              <Download className="h-3.5 w-3.5" />
              <span>Télécharger l’acte (PDF signé)</span>
            </button>
          )}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Formulaire demande de copie */}
        <div className="lg:col-span-5 bg-white border border-slate-200 rounded-lg p-6">
          <div className="pb-4 border-b border-slate-100">
            <h3 className="text-base font-semibold text-slate-900">
              Demander une copie intégrale ou un extrait
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">
              Tarification communale officielle · Timbre numérique inclus
            </p>
          </div>

          <form onSubmit={handleOpenPayment} className="mt-5 space-y-4">
            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">
                Acte concerné (Numéro National Unique)
              </label>
              <select
                value={numeroActe}
                onChange={(e) => setNumeroActe(e.target.value)}
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900 focus:border-blue-700 focus:outline-none"
              >
                {validActes.map((a) => (
                  <option key={a.id} value={a.numeroNational}>
                    {a.numeroNational} — {a.titulaireNom} {a.titulairePrenom}
                  </option>
                ))}
              </select>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Format du document
                </label>
                <select
                  value={typeDocument}
                  onChange={(e) =>
                    setTypeDocument(e.target.value as 'COPIE_INTEGRALE' | 'EXTRAIT')
                  }
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-blue-700 focus:outline-none"
                >
                  <option value="COPIE_INTEGRALE">Copie intégrale</option>
                  <option value="EXTRAIT">Extrait d’acte</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Mode de délivrance
                </label>
                <select
                  value={modeDelivrance}
                  onChange={(e) => setModeDelivrance(e.target.value as DeliveryMode)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-blue-700 focus:outline-none"
                >
                  <option value="PDF_EN_LIGNE">Téléchargement PDF signé</option>
                  <option value="RETRAIT_GUICHET">Retrait / Délivrance au guichet</option>
                </select>
              </div>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-700 mb-1">
                Nom complet du demandeur
              </label>
              <input
                type="text"
                required
                value={demandeurNom}
                onChange={(e) => setDemandeurNom(e.target.value)}
                placeholder="Ex: Brice Kamga Fotso"
                className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-blue-700 focus:outline-none"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Téléphone (SMS)
                </label>
                <input
                  type="tel"
                  required
                  value={demandeurTel}
                  onChange={(e) => setDemandeurTel(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900 focus:border-blue-700 focus:outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Adresse e-mail
                </label>
                <input
                  type="email"
                  value={demandeurEmail}
                  onChange={(e) => setDemandeurEmail(e.target.value)}
                  placeholder="nom@exemple.cm"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900 focus:border-blue-700 focus:outline-none"
                />
              </div>
            </div>

            <div className="p-3.5 rounded-md bg-slate-50 border border-slate-200 flex items-center justify-between">
              <span className="text-xs font-medium text-slate-600">
                Montant total (frais + timbre)
              </span>
              <span className="font-mono text-base font-bold text-slate-900 tabular-nums">
                {formatFcfa(tarifFcfa)}
              </span>
            </div>

            <div className="space-y-2">
              <button
                type="submit"
                className="w-full inline-flex items-center justify-center gap-2 rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800 transition-colors"
              >
                <CreditCard className="h-4 w-4" />
                <span>Payer par Mobile Money</span>
              </button>

              {modeDelivrance === 'RETRAIT_GUICHET' && (
                <button
                  type="button"
                  onClick={handleRequestGuichetPaymentLater}
                  className="w-full inline-flex items-center justify-center gap-2 rounded-md border border-slate-200 bg-white px-4 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50 transition-colors"
                >
                  <Store className="h-3.5 w-3.5" />
                  <span>Enregistrer pour délivrance au guichet</span>
                </button>
              )}
            </div>
          </form>
        </div>

        {/* Suivi des demandes + délivrance au guichet + passerelle SMS / e-mail */}
        <div className="lg:col-span-7 space-y-6">
          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
              <div>
                <h3 className="text-base font-semibold text-slate-900">
                  Suivi des demandes de copies ({filteredDemandes.length})
                </h3>
                <p className="text-xs text-slate-500 mt-0.5">
                  Téléchargement PDF signé ou délivrance physique au guichet par le secrétariat
                </p>
              </div>
              <div className="relative">
                <Search className="h-3.5 w-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="search"
                  value={trackQuery}
                  onChange={(e) => setTrackQuery(e.target.value)}
                  placeholder="Référence, nom ou acte..."
                  className="w-full sm:w-52 rounded-md border border-slate-200 pl-8 pr-3 py-1.5 text-xs text-slate-800 focus:border-blue-700 focus:outline-none"
                />
              </div>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-slate-200 bg-slate-50 text-xs font-medium text-slate-500">
                    <th className="py-3 px-4">Réf.</th>
                    <th className="py-3 px-4">Acte & demandeur</th>
                    <th className="py-3 px-4">Paiement</th>
                    <th className="py-3 px-4">Statut</th>
                    <th className="py-3 px-4 text-right">Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-sm">
                  {filteredDemandes.map((dem) => (
                    <tr key={dem.id} className="hover:bg-slate-50">
                      <td className="py-3 px-4 font-mono text-xs text-slate-800 whitespace-nowrap">
                        {dem.reference}
                      </td>
                      <td className="py-3 px-4">
                        <div className="font-medium text-slate-900">{dem.demandeurNom}</div>
                        <div className="text-xs font-mono text-slate-500">{dem.numeroActe}</div>
                      </td>
                      <td className="py-3 px-4 text-xs">
                        <div className="font-mono font-medium text-slate-900 tabular-nums">
                          {formatFcfa(dem.montantFcfa)}
                        </div>
                        <div className="text-slate-500">
                          {dem.operateur === 'MTN_MOMO'
                            ? 'MTN MoMo'
                            : dem.operateur === 'ORANGE_MONEY'
                            ? 'Orange Money'
                            : 'Guichet mairie'}{' '}
                          {dem.referencePaiement && (
                            <>
                              · <span className="font-mono">{dem.referencePaiement}</span>
                            </>
                          )}
                        </div>
                      </td>
                      <td className="py-3 px-4 text-xs font-medium whitespace-nowrap">
                        <span
                          className={
                            dem.statut === 'DELIVREE'
                              ? 'text-emerald-700'
                              : dem.statut === 'PRETE_GUICHET'
                              ? 'text-blue-700 font-semibold'
                              : 'text-amber-700'
                          }
                        >
                          {dem.statut === 'DELIVREE'
                            ? 'Délivrée'
                            : dem.statut === 'PRETE_GUICHET'
                            ? 'Prêt au guichet'
                            : dem.statut === 'PAYEE'
                            ? 'Payée'
                            : 'À régler au guichet'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-right whitespace-nowrap">
                        <div className="inline-flex items-center gap-2">
                          {dem.statut !== 'DELIVREE' &&
                            isGuichetStaff &&
                            onDeliverAtGuichet && (
                              <button
                                type="button"
                                onClick={() => onDeliverAtGuichet(dem.id)}
                                className="text-xs font-medium text-white bg-blue-700 hover:bg-blue-800 px-2.5 py-1.5 rounded transition-colors"
                              >
                                Délivrer au guichet
                              </button>
                            )}
                          <button
                            type="button"
                            onClick={() => onPreviewActeByNumber(dem.numeroActe)}
                            className="text-xs font-medium text-blue-700 hover:text-blue-900 px-2.5 py-1.5 rounded border border-slate-200 hover:border-blue-700"
                          >
                            PDF signé
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="bg-white border border-slate-200 rounded-lg overflow-hidden">
            <div className="px-5 py-4 border-b border-slate-200">
              <h3 className="text-base font-semibold text-slate-900">
                Passerelle SMS / e-mail · Notifications envoyées
              </h3>
              <p className="text-xs text-slate-500 mt-0.5">
                Messages déclenchés à chaque changement d’état, paiement Mobile Money ou délivrance
                au guichet
              </p>
            </div>
            <ul className="divide-y divide-slate-100">
              {notifications.map((n) => (
                <li key={n.id} className="p-4 flex items-start gap-3 text-xs">
                  {n.canal === 'SMS' ? (
                    <MessageSquare className="h-4 w-4 text-blue-700 shrink-0 mt-0.5" />
                  ) : (
                    <Mail className="h-4 w-4 text-slate-600 shrink-0 mt-0.5" />
                  )}
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-semibold text-slate-900">
                        {n.canal} · {n.destinataire}
                      </span>
                      <span className="font-mono text-slate-400 whitespace-nowrap">
                        {n.horodatage}
                      </span>
                    </div>
                    <p className="font-medium text-slate-700 mt-0.5">{n.sujet}</p>
                    <p className="text-slate-600 mt-0.5">{n.message}</p>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>

      {/* Modal Opérateur Mobile Money */}
      {showPaymentModal && (
        <div className="fixed inset-0 z-50 flex items-start sm:items-center justify-center bg-slate-900/50 p-3 sm:p-4 overflow-y-auto">
          <div className="bg-white rounded-lg border border-slate-200 w-full max-w-md my-4 overflow-hidden shadow-xl max-h-[90vh] flex flex-col">
            <div className="flex items-center justify-between px-5 sm:px-6 py-4 border-b border-slate-200 shrink-0">
              <div className="flex items-center gap-2">
                <Smartphone className="h-4 w-4 text-blue-700" />
                <h3 className="text-base font-semibold text-slate-900">
                  Opérateur Mobile Money
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setShowPaymentModal(false)}
                className="p-1.5 text-slate-500 hover:text-slate-900"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="p-5 sm:p-6 space-y-5 overflow-y-auto">
              <div className="p-3.5 rounded-md bg-slate-50 border border-slate-200 flex items-center justify-between">
                <span className="text-xs text-slate-600">Montant à régler</span>
                <span className="font-mono text-lg font-bold text-slate-900 tabular-nums">
                  {formatFcfa(tarifFcfa)}
                </span>
              </div>

              <div className="space-y-2">
                <span className="block text-xs font-medium text-slate-700">
                  Choisir l’opérateur
                </span>
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => setOperateur('MTN_MOMO')}
                    className={`p-3 rounded-md border text-left transition-colors ${
                      operateur === 'MTN_MOMO'
                        ? 'border-amber-500 bg-amber-50 text-slate-900'
                        : 'border-slate-200 bg-white text-slate-600 hover:border-slate-300'
                    }`}
                  >
                    <p className="text-xs font-bold">MTN MoMo</p>
                    <p className="text-[11px] text-slate-500 mt-0.5">*126# · Cameroun</p>
                  </button>
                  <button
                    type="button"
                    onClick={() => setOperateur('ORANGE_MONEY')}
                    className={`p-3 rounded-md border text-left transition-colors ${
                      operateur === 'ORANGE_MONEY'
                        ? 'border-orange-500 bg-orange-50 text-slate-900'
                        : 'border-slate-200 bg-white text-slate-600 hover:border-slate-300'
                    }`}
                  >
                    <p className="text-xs font-bold">Orange Money</p>
                    <p className="text-[11px] text-slate-500 mt-0.5">#150# · Cameroun</p>
                  </button>
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Numéro de compte Mobile Money
                </label>
                <input
                  type="tel"
                  value={numeroPaiement}
                  onChange={(e) => setNumeroPaiement(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900 focus:border-blue-700 focus:outline-none"
                />
              </div>

              <button
                type="button"
                disabled={paymentProcessing || !numeroPaiement.trim()}
                onClick={handleConfirmPayment}
                className="w-full rounded-md bg-blue-700 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-800 disabled:opacity-50 transition-colors"
              >
                {paymentProcessing
                  ? 'Confirmation USSD en cours...'
                  : 'Valider le paiement Mobile Money'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
