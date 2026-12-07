import React, { useState } from 'react';
import {
  Archive,
  ArrowRight,
  Building2,
  CreditCard,
  FilePlus2,
  Landmark,
  Lock,
  QrCode,
  ShieldCheck,
  UserCheck,
} from 'lucide-react';
import type { NavSection, UserRole } from '../types/etatCivil';

interface InterfaceSpec {
  id: string;
  titre: string;
  acteur: string;
  perimetre: string;
  icon: React.ComponentType<{ className?: string }>;
  resume: string;
  fonctionnement: string[];
  microservices: string[];
  targetRole?: UserRole;
  targetSection?: NavSection;
  publicTarget?: 'VERIFICATION' | 'CITOYEN';
}

const INTERFACES_SPECS: InterfaceSpec[] = [
  {
    id: 'super-admin',
    titre: '01. Superviseur national (BUNEC)',
    acteur: 'Superviseur national · BUNEC Cameroun',
    perimetre: 'National (toutes les mairies et centres)',
    icon: ShieldCheck,
    resume:
      'Affecte et suit les registres aux centres, contrôle la tenue des registres et transmissions, et consulte les statistiques et l’audit filtrés.',
    fonctionnement: [
      'Affecte les registres aux centres d’état civil et contrôle la tenue des registres et transmissions BUNEC.',
      'Consulte le tableau de bord statistique national filtré par région, période et type d’acte.',
      'Consulte le journal d’audit filtré par région, période et type d’acte.',
      'Enregistre les mairies et gère le référentiel national et les droits et rôles.',
    ],
    microservices: ['bunec-registre-service', 'referentiel-service', 'audit-service'],
    targetRole: 'SUPER_ADMIN',
    targetSection: 'super_registres',
  },
  {
    id: 'maire',
    titre: '02. Administrateur · Maire',
    acteur: 'Maire / Administrateur communal',
    perimetre: 'Strictement cloisonné à SA propre mairie',
    icon: Building2,
    resume:
      'Gère le référentiel communal, les droits/rôles, consulte son journal d’audit et crée les espaces de sa mairie.',
    fonctionnement: [
      'Gère le référentiel communal (centres, formations sanitaires, agents et espaces) et les droits/rôles.',
      'Consulte le journal d’audit de sa mairie filtré par région, période et type d’acte.',
      'Prend directement des actes de naissance et suit le taux d’évolution communal.',
      'Communique par messagerie directe avec les autres mairies.',
    ],
    microservices: ['declaration-service', 'acte-service', 'referentiel-service', 'audit-service'],
    targetRole: 'MAIRE',
    targetSection: 'maire_espace',
  },
  {
    id: 'conseil',
    titre: '03. Conseil municipal',
    acteur: 'Conseiller municipal · Organe délibérant',
    perimetre: 'Strictement cloisonné à sa commune',
    icon: Landmark,
    resume:
      'Suit les recettes Mobile Money, l’avancement de la numérisation et adopte les délibérations communales.',
    fonctionnement: [
      'Consulte les recettes perçues sur les copies d’actes (MTN MoMo / Orange Money) et le taux de numérisation.',
      'Enregistre les délibérations votées en séance.',
      'Contrôle les registres d’actes de la commune en lecture sécurisée.',
    ],
    microservices: ['conseil-service', 'paiement-service', 'acte-service'],
    targetRole: 'CONSEIL',
    targetSection: 'conseil_espace',
  },
  {
    id: 'chef-bureau',
    titre: '04. Chef de bureau d’état civil',
    acteur: 'Chef de bureau (hérite des outils du Secrétaire)',
    perimetre: 'Cloisonné à sa mairie d’affectation',
    icon: UserCheck,
    resume:
      'Dispose de toutes les fonctions du Secrétaire et assure le contrôle et la validation finale des actes préparés.',
    fonctionnement: [
      'Hérite des fonctions du Secrétaire (déclarer une naissance, instruire, demander un complément, signer).',
      'Contrôle et valide l’acte préparé par le secrétariat avant la signature définitive.',
      'Supervise la délivrance des copies au guichet.',
    ],
    microservices: ['declaration-service', 'acte-service', 'document-service'],
    targetRole: 'CHEF_BUREAU',
    targetSection: 'declarations',
  },
  {
    id: 'secretaire',
    titre: '05. Secrétaire d’état civil',
    acteur: 'Secrétaire d’état civil habilité',
    perimetre: 'Cloisonné à sa mairie d’affectation',
    icon: FilePlus2,
    resume:
      'Déclare les naissances (hors ligne possible), instruit les déclarations, demande des compléments, co-signe et délivre au guichet.',
    fonctionnement: [
      'Instruit les déclarations entrantes avec option « Demander un complément » et synchronisation hors ligne.',
      'Prépare l’acte pour le Chef de bureau ou participe à la signature électronique (officier + secrétaire).',
      'Délivre la copie intégrale ou l’extrait au guichet après validation.',
    ],
    microservices: ['declaration-service', 'citoyen-service', 'document-service (MinIO)'],
    targetRole: 'SECRETAIRE',
    targetSection: 'declarations',
  },
  {
    id: 'officier',
    titre: '06. Officier d’état civil',
    acteur: 'Officier d’état civil habilité',
    perimetre: 'Cloisonné à sa mairie d’affectation',
    icon: UserCheck,
    resume:
      'Appose la signature électronique (officier + secrétaire), attribue le numéro national + NIPU, transmet au BUNEC et gère mentions/révocations.',
    fonctionnement: [
      'Signe électroniquement les actes validés avec attribution du Numéro National Unique et du NIPU.',
      'Génère le PDF signé avec QR code et transmet automatiquement au registre et au BUNEC.',
      'Ajoute une mention marginale ou révoque un acte si nécessaire.',
    ],
    microservices: ['acte-service', 'document-service', 'bunec-sync-service'],
    targetRole: 'OFFICIER',
    targetSection: 'actes',
  },
  {
    id: 'pro-sante',
    titre: '07. Professionnel de santé',
    acteur: 'Maternité / Hôpital / CMA',
    perimetre: 'Déclarations de naissance rattachées à sa mairie',
    icon: FilePlus2,
    resume:
      'Déclare les naissances (mode hors ligne possible), synchronise les brouillons hors ligne et soumet pour contrôle et signature.',
    fonctionnement: [
      'Saisit les déclarations de naissance en maternité (y compris en mode hors ligne).',
      'Synchronise les déclarations hors ligne vers la mairie dès que la connexion est rétablie.',
      'Soumet les dossiers pour contrôle et signature électronique.',
    ],
    microservices: ['declaration-service (offline sync)', 'document-service'],
    targetRole: 'PRO_SANTE',
    targetSection: 'declarations',
  },
  {
    id: 'declarant-citoyen',
    titre: '08. Déclarant / Citoyen & Vérificateur public',
    acteur: 'Déclarant, Usager ou Vérificateur public (école, concours)',
    perimetre: 'Portail citoyen et vérification publique QR',
    icon: QrCode,
    resume:
      'Déclare mariage/décès avec pièces numérisées, numérise un ancien registre, demande et paie ses copies par Mobile Money et vérifie l’authenticité QR.',
    fonctionnement: [
      'Déclare un mariage ou un décès avec pièces numérisées obligatoires, ou numérise un ancien registre (acte reconstitué).',
      'Demande une copie intégrale ou un extrait, paie par Mobile Money (MTN MoMo / Orange Money), suit les notifications SMS/e-mail et télécharge le PDF signé.',
      'Vérifie l’authenticité d’un acte par QR code ou numéro (authentique / révoqué / inconnu).',
    ],
    microservices: ['paiement-service', 'notification-service', 'verification-service'],
    targetRole: 'DECLARANT',
    targetSection: 'declarations',
  },
];

interface InterfacesGuideViewProps {
  onTestInterface: (spec: InterfaceSpec) => void;
  onBack?: () => void;
}

export const InterfacesGuideView: React.FC<InterfacesGuideViewProps> = ({
  onTestInterface,
  onBack,
}) => {
  const [selectedId, setSelectedId] = useState<string>(INTERFACES_SPECS[0].id);
  const current = INTERFACES_SPECS.find((s) => s.id === selectedId) || INTERFACES_SPECS[0];
  const CurrentIcon = current.icon;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold tracking-tight text-slate-900">
            Représentation des interfaces et fonctionnement
          </h2>
          <p className="mt-1 text-sm text-slate-600">
            Architecture fonctionnelle complète : séparation Super Admin, Maire cloisonné, Agents
            créés et Portails publics.
          </p>
        </div>
        {onBack && (
          <button
            type="button"
            onClick={onBack}
            className="text-xs font-medium text-slate-700 hover:text-slate-900 px-3 py-2 rounded-md border border-slate-200 bg-white self-start sm:self-auto"
          >
            Retour à l’accueil
          </button>
        )}
      </div>

      {/* Chaîne hiérarchique visuelle */}
      <div className="bg-white border border-slate-200 rounded-lg p-5">
        <p className="text-xs font-semibold text-slate-500 mb-3">
          Chaîne de délégation et d’isolation des données
        </p>
        <div className="grid grid-cols-1 md:grid-cols-4 gap-3 text-xs">
          <div className="p-3.5 rounded-md bg-slate-900 text-white space-y-1">
            <p className="font-semibold">1. Super Admin National</p>
            <p className="text-slate-300">
              Enregistre toutes les mairies du Cameroun et renvoie les codes perdus.
            </p>
          </div>
          <div className="p-3.5 rounded-md bg-blue-50 border border-blue-200 text-slate-900 space-y-1">
            <p className="font-semibold text-blue-900">2. Maire & Conseil (Espace cloisonné)</p>
            <p className="text-slate-600">
              Le Maire gère agents et actes ; le Conseil suit recettes, numérisation et vote les
              délibérations.
            </p>
          </div>
          <div className="p-3.5 rounded-md bg-slate-50 border border-slate-200 text-slate-900 space-y-1">
            <p className="font-semibold">3. Agents créés par le Maire</p>
            <p className="text-slate-600">
              Secrétaire (contrôle), Officier (signature X.509), Archiviste (reconstitution),
              Guichetier.
            </p>
          </div>
          <div className="p-3.5 rounded-md bg-slate-50 border border-slate-200 text-slate-900 space-y-1">
            <p className="font-semibold">4. Citoyens & Concours</p>
            <p className="text-slate-600">
              Demande de copies via Mobile Money (MTN/Orange) et vérification QR publique sans PII.
            </p>
          </div>
        </div>
      </div>

      {/* Liste cliquable + Panneau détaillé */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        <div className="lg:col-span-5 space-y-2">
          {INTERFACES_SPECS.map((spec) => {
            const Icon = spec.icon;
            const active = spec.id === current.id;
            return (
              <button
                key={spec.id}
                type="button"
                onClick={() => setSelectedId(spec.id)}
                className={`w-full flex items-start gap-3 p-4 rounded-lg border text-left transition-colors ${
                  active
                    ? 'bg-white border-blue-700 ring-1 ring-blue-700'
                    : 'bg-white border-slate-200 hover:border-slate-300'
                }`}
              >
                <Icon
                  className={`h-4 w-4 shrink-0 mt-0.5 ${
                    active ? 'text-blue-700' : 'text-slate-400'
                  }`}
                />
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-slate-900">{spec.titre}</p>
                  <p className="text-xs text-slate-500 mt-0.5">{spec.perimetre}</p>
                </div>
              </button>
            );
          })}
        </div>

        <div className="lg:col-span-7 bg-white border border-slate-200 rounded-lg p-6 space-y-5">
          <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-4 border-b border-slate-100">
            <div className="flex items-start gap-3">
              <span className="p-2.5 rounded-md bg-blue-50 text-blue-700 border border-blue-200 shrink-0">
                <CurrentIcon className="h-5 w-5" />
              </span>
              <div>
                <h3 className="text-lg font-bold text-slate-900">{current.titre}</h3>
                <p className="text-xs text-slate-500 mt-0.5">{current.acteur}</p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => onTestInterface(current)}
              className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-4 py-2 text-xs font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0"
            >
              <span>Ouvrir cette interface</span>
              <ArrowRight className="h-3.5 w-3.5" />
            </button>
          </div>

          <div className="flex items-center gap-2 text-xs text-slate-700 bg-slate-50 border border-slate-200 rounded-md px-3.5 py-2.5">
            <Lock className="h-3.5 w-3.5 text-slate-500 shrink-0" />
            <span>
              <strong>Périmètre d’accès :</strong> {current.perimetre}
            </span>
          </div>

          <p className="text-sm text-slate-700 leading-relaxed">{current.resume}</p>

          <div>
            <h4 className="text-xs font-semibold text-slate-700 mb-2.5">
              Comment fonctionne cette interface étape par étape
            </h4>
            <ol className="space-y-2 text-sm text-slate-700 list-decimal list-inside">
              {current.fonctionnement.map((step, i) => (
                <li key={i} className="leading-relaxed">
                  {step}
                </li>
              ))}
            </ol>
          </div>

          <div className="pt-4 border-t border-slate-100">
            <p className="text-xs font-semibold text-slate-500 mb-1.5">
              Microservices et bus sollicités
            </p>
            <p className="font-mono text-xs text-slate-700">
              {current.microservices.join(' · ')}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};
