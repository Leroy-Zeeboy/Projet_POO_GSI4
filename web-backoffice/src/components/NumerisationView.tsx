import React, { useMemo, useState } from 'react';
import { AlertTriangle, Archive, CheckCircle2, Upload, ZoomIn, ZoomOut } from 'lucide-react';
import type {
  ActeEtatCivil,
  ActeType,
  Citoyen,
  MairieTenant,
} from '../types/etatCivil';
import {
  detectDuplicateCitizen,
} from '../services/mockBackend';

interface NumerisationViewProps {
  mairies: MairieTenant[];
  citoyens: Citoyen[];
  actes: ActeEtatCivil[];
  onCreateReconstitutedActe: (payload: {
    type: ActeType;
    mairieId: string;
    dateEvenement: string;
    titulaireNom: string;
    titulairePrenom: string;
    sexe: 'M' | 'F';
    lieuEvenement: string;
    nomPere: string;
    nomMere: string;
    tomeRegistre: string;
    folioRegistre: string;
    anneeRegistre: string;
    imageArchiveUrl: string;
  }) => void;
}

const DEFAULT_ARCHIVE_IMAGE = '/src/assets/images/archive_registre_papier_1796058906962.jpg';

export const NumerisationView: React.FC<NumerisationViewProps> = ({
  mairies,
  citoyens,
  actes,
  onCreateReconstitutedActe,
}) => {
  const [imageUrl, setImageUrl] = useState(DEFAULT_ARCHIVE_IMAGE);
  const [zoomed, setZoomed] = useState(false);

  const [type, setType] = useState<ActeType>('NAISSANCE');
  const [mairieId, setMairieId] = useState(mairies[0]?.id || 'mairie-yde1');
  const [tome, setTome] = useState('Tome II');
  const [folio, setFolio] = useState('Folio 115 / N° 35');
  const [annee, setAnnee] = useState('1983');
  const [dateEvenement, setDateEvenement] = useState('1983-01-15');
  const [nom, setNom] = useState('');
  const [prenom, setPrenom] = useState('');
  const [sexe, setSexe] = useState<'M' | 'F'>('F');
  const [lieu, setLieu] = useState('');
  const [pere, setPere] = useState('');
  const [mere, setMere] = useState('');
  const [ignoreDuplicate, setIgnoreDuplicate] = useState(false);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  React.useEffect(() => {
    if (mairies[0] && !mairies.some((m) => m.id === mairieId)) {
      setMairieId(mairies[0].id);
    }
  }, [mairies, mairieId]);

  const duplicateMatch = useMemo(
    () => detectDuplicateCitizen(nom, prenom, mere, citoyens, actes),
    [nom, prenom, mere, citoyens, actes]
  );

  const handleUploadPage = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setImageUrl(reader.result);
      }
    };
    reader.readAsDataURL(file);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (duplicateMatch && !ignoreDuplicate) return;

    onCreateReconstitutedActe({
      type,
      mairieId,
      dateEvenement,
      titulaireNom: nom.trim(),
      titulairePrenom: prenom.trim(),
      sexe,
      lieuEvenement: lieu.trim(),
      nomPere: pere.trim(),
      nomMere: mere.trim(),
      tomeRegistre: tome.trim(),
      folioRegistre: folio.trim(),
      anneeRegistre: annee.trim(),
      imageArchiveUrl: imageUrl,
    });

    setSuccessMsg(
      `Acte reconstitué indexé pour ${nom.trim()} ${prenom.trim()} (${tome}, ${folio}).`
    );
    setNom('');
    setPrenom('');
    setLieu('');
    setPere('');
    setMere('');
    setIgnoreDuplicate(false);
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold tracking-tight text-slate-900">
          Numérisation des registres
        </h2>
        <p className="mt-1 text-sm text-slate-600">
          Transcription des anciens registres papier en actes reconstitués.
        </p>
      </div>

      {successMsg && (
        <div className="flex items-center justify-between gap-3 p-4 rounded-lg bg-emerald-50 border border-emerald-200 text-sm text-emerald-900">
          <span className="inline-flex items-center gap-2 font-medium">
            <CheckCircle2 className="h-4 w-4 text-emerald-700" />
            {successMsg}
          </span>
          <button
            type="button"
            onClick={() => setSuccessMsg(null)}
            className="text-xs font-medium text-emerald-800 hover:underline"
          >
            Fermer
          </button>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-5 bg-white border border-slate-200 rounded-lg overflow-hidden">
          <div className="px-4 py-3 border-b border-slate-200 flex flex-wrap items-center justify-between gap-2">
            <span className="text-xs font-semibold text-slate-800">
              Numérisation de la page du registre
            </span>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setZoomed((z) => !z)}
                className="inline-flex items-center gap-1 text-xs font-medium text-slate-700 hover:text-slate-900 px-2 py-1 rounded border border-slate-200"
              >
                {zoomed ? (
                  <>
                    <ZoomOut className="h-3.5 w-3.5" />
                    <span>Réduire</span>
                  </>
                ) : (
                  <>
                    <ZoomIn className="h-3.5 w-3.5" />
                    <span>Agrandir</span>
                  </>
                )}
              </button>
              <label className="inline-flex items-center gap-1 text-xs font-medium text-blue-700 hover:text-blue-900 px-2 py-1 rounded border border-blue-200 cursor-pointer">
                <Upload className="h-3.5 w-3.5" />
                <span>Charger</span>
                <input
                  type="file"
                  accept="image/*"
                  onChange={handleUploadPage}
                  className="sr-only"
                />
              </label>
            </div>
          </div>

          <div className="p-4 bg-slate-100 overflow-auto max-h-[620px]">
            <img
              src={imageUrl}
              alt="Page numérisée d’un registre d’état civil papier"
              referrerPolicy="no-referrer"
              className={`rounded border border-slate-300 transition-transform duration-200 mx-auto ${
                zoomed ? 'scale-150 origin-top' : 'w-full h-auto object-cover'
              }`}
            />
          </div>
        </div>

        <div className="lg:col-span-7 bg-white border border-slate-200 rounded-lg p-6">
          <div className="pb-4 border-b border-slate-100 flex items-center justify-between">
            <div>
              <h3 className="text-base font-semibold text-slate-900">
                Transcription et indexation de l’acte
              </h3>
              <p className="text-xs text-slate-500 mt-0.5">
                Statut attribué : Acte reconstitué · Vérification anti-doublon automatique
              </p>
            </div>
            <Archive className="h-4 w-4 text-slate-400" />
          </div>

          <form onSubmit={handleSubmit} className="mt-5 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Type d’acte
                </label>
                <select
                  value={type}
                  onChange={(e) => setType(e.target.value as ActeType)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  <option value="NAISSANCE">Naissance</option>
                  <option value="MARIAGE">Mariage</option>
                  <option value="DECES">Décès</option>
                </select>
              </div>
              <div className="sm:col-span-2">
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Mairie détentrice du registre
                </label>
                <select
                  value={mairieId}
                  onChange={(e) => setMairieId(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  {mairies.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.nom} ({m.regionNom})
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Tome du registre
                </label>
                <input
                  type="text"
                  required
                  value={tome}
                  onChange={(e) => setTome(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Folio / Numéro d’ordre
                </label>
                <input
                  type="text"
                  required
                  value={folio}
                  onChange={(e) => setFolio(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Année du registre
                </label>
                <input
                  type="text"
                  required
                  value={annee}
                  onChange={(e) => setAnnee(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 pt-2 border-t border-slate-100">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom du titulaire
                </label>
                <input
                  type="text"
                  required
                  value={nom}
                  onChange={(e) => setNom(e.target.value)}
                  placeholder="Ex: Ndi Samba"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Prénom(s)
                </label>
                <input
                  type="text"
                  required
                  value={prenom}
                  onChange={(e) => setPrenom(e.target.value)}
                  placeholder="Ex: Claire"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">Sexe</label>
                <select
                  value={sexe}
                  onChange={(e) => setSexe(e.target.value as 'M' | 'F')}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                >
                  <option value="F">Féminin</option>
                  <option value="M">Masculin</option>
                </select>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Date de l’événement
                </label>
                <input
                  type="date"
                  required
                  value={dateEvenement}
                  onChange={(e) => setDateEvenement(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm font-mono text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Lieu de l’événement
                </label>
                <input
                  type="text"
                  required
                  value={lieu}
                  onChange={(e) => setLieu(e.target.value)}
                  placeholder="Ex: Yaoundé"
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom du père
                </label>
                <input
                  type="text"
                  required
                  value={pere}
                  onChange={(e) => setPere(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">
                  Nom de la mère
                </label>
                <input
                  type="text"
                  required
                  value={mere}
                  onChange={(e) => setMere(e.target.value)}
                  className="w-full rounded-md border border-slate-200 px-3 py-2 text-sm text-slate-900"
                />
              </div>
            </div>

            {duplicateMatch && (
              <div className="p-3.5 rounded-md border border-amber-300 bg-amber-50 text-xs text-amber-900 space-y-2">
                <div className="flex items-start gap-2">
                  <AlertTriangle className="h-4 w-4 text-amber-700 shrink-0 mt-0.5" />
                  <div>
                    <p className="font-semibold">
                      Doublon potentiel détecté ({duplicateMatch.scoreSimilarite} %)
                    </p>
                    <p className="mt-0.5">{duplicateMatch.resume}</p>
                  </div>
                </div>
                <label className="inline-flex items-center gap-2 font-medium cursor-pointer">
                  <input
                    type="checkbox"
                    checked={ignoreDuplicate}
                    onChange={(e) => setIgnoreDuplicate(e.target.checked)}
                    className="rounded border-amber-400 text-blue-700"
                  />
                  <span>Forcer l’indexation après vérification physique du registre</span>
                </label>
              </div>
            )}

            <div className="flex justify-end pt-3 border-t border-slate-100">
              <button
                type="submit"
                disabled={Boolean(duplicateMatch && !ignoreDuplicate)}
                className="px-4 py-2.5 text-sm font-medium text-white bg-blue-700 hover:bg-blue-800 disabled:opacity-40 disabled:cursor-not-allowed rounded-md transition-colors"
              >
                Indexer l’acte reconstitué
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};
