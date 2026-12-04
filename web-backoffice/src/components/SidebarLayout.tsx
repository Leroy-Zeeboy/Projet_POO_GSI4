import React, { useState } from 'react';
import {
  Archive,
  BarChart3,
  BookOpenCheck,
  Building2,
  CreditCard,
  FilePlus2,
  Home,
  Landmark,
  LogOut,
  Menu,
  MessageSquare,
  QrCode,
  ScrollText,
  ShieldCheck,
  TrendingUp,
  Users,
  X,
} from 'lucide-react';
import type { NavSection, UserRole, UtilisateurSysteme } from '../types/etatCivil';
import { getRoleLabel } from '../services/etatCivilApi';

interface SidebarLayoutProps {
  activeSection: NavSection;
  onNavigate: (section: NavSection) => void;
  activeUser: UtilisateurSysteme;
  onGoHome: () => void;
  onLogout: () => void;
  onQuickAction: () => void;
  pendingCount: number;
  children: React.ReactNode;
}

const NAV_ITEMS: Array<{
  id: NavSection;
  label: string;
  sectionTitle: string;
  icon: React.ComponentType<{ className?: string }>;
  roles: UserRole[];
}> = [
  {
    id: 'super_mairies',
    label: 'Mairies du Cameroun',
    sectionTitle: 'Mairies & codes',
    icon: Building2,
    roles: ['SUPER_ADMIN'],
  },
  {
    id: 'super_registres',
    label: 'Registres & BUNEC',
    sectionTitle: 'Tenue des registres & transmissions BUNEC',
    icon: BookOpenCheck,
    roles: ['SUPER_ADMIN'],
  },
  {
    id: 'super_stats',
    label: 'Statistiques',
    sectionTitle: 'Tableau de bord statistique national',
    icon: BarChart3,
    roles: ['SUPER_ADMIN'],
  },
  {
    id: 'super_audit',
    label: 'Audit, Référentiel & Droits',
    sectionTitle: 'Audit, référentiel et droits',
    icon: ScrollText,
    roles: ['SUPER_ADMIN', 'MAIRE'],
  },
  {
    id: 'maire_espace',
    label: 'Actes de naissance',
    sectionTitle: 'Mon espace Maire',
    icon: Building2,
    roles: ['MAIRE'],
  },
  {
    id: 'maire_agents',
    label: 'Espaces & comptes',
    sectionTitle: 'Espaces de ma mairie',
    icon: Users,
    roles: ['MAIRE'],
  },
  {
    id: 'maire_evolution',
    label: 'Taux d’évolution',
    sectionTitle: 'Taux d’évolution',
    icon: TrendingUp,
    roles: ['MAIRE'],
  },
  {
    id: 'maire_messagerie',
    label: 'Autres mairies',
    sectionTitle: 'Discussion inter-mairies',
    icon: MessageSquare,
    roles: ['MAIRE'],
  },
  {
    id: 'conseil_espace',
    label: 'Vue du Conseil',
    sectionTitle: 'Espace Conseil municipal',
    icon: Landmark,
    roles: ['CONSEIL'],
  },
  {
    id: 'conseil_deliberations',
    label: 'Délibérations',
    sectionTitle: 'Délibérations communales',
    icon: ScrollText,
    roles: ['CONSEIL'],
  },
  {
    id: 'conseil_registres',
    label: 'Registres & actes',
    sectionTitle: 'Contrôle des registres',
    icon: BookOpenCheck,
    roles: ['CONSEIL'],
  },
  {
    id: 'declarations',
    label: 'Déclarations',
    sectionTitle: 'Déclarations & instruction',
    icon: FilePlus2,
    roles: ['MAIRE', 'CHEF_BUREAU', 'OFFICIER', 'SECRETAIRE', 'PRO_SANTE', 'DECLARANT'],
  },
  {
    id: 'actes',
    label: 'Registre des actes',
    sectionTitle: 'Registre des actes',
    icon: BookOpenCheck,
    roles: [
      'MAIRE',
      'CHEF_BUREAU',
      'OFFICIER',
      'SECRETAIRE',
      'AGENT_NUMERISATION',
      'DECLARANT',
    ],
  },
  {
    id: 'numerisation',
    label: 'Numérisation',
    sectionTitle: 'Archives papier & reconstitution',
    icon: Archive,
    roles: ['CHEF_BUREAU', 'OFFICIER', 'AGENT_NUMERISATION', 'DECLARANT'],
  },
  {
    id: 'guichet',
    label: 'Guichet & Copies',
    sectionTitle: 'Copies, Mobile Money & Délivrance',
    icon: CreditCard,
    roles: ['MAIRE', 'CHEF_BUREAU', 'OFFICIER', 'SECRETAIRE', 'AGENT_GUICHET', 'DECLARANT'],
  },
  {
    id: 'verification',
    label: 'Vérification QR',
    sectionTitle: 'Vérification d’authenticité QR',
    icon: QrCode,
    roles: [
      'SUPER_ADMIN',
      'CHEF_BUREAU',
      'OFFICIER',
      'SECRETAIRE',
      'AGENT_GUICHET',
      'DECLARANT',
    ],
  },
];

export const SidebarLayout: React.FC<SidebarLayoutProps> = ({
  activeSection,
  onNavigate,
  activeUser,
  onGoHome,
  onLogout,
  onQuickAction,
  pendingCount,
  children,
}) => {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const visibleNavItems = NAV_ITEMS.filter((item) => item.roles.includes(activeUser.role));
  const currentMeta = NAV_ITEMS.find((item) => item.id === activeSection) || visibleNavItems[0];

  const handleNavClick = (section: NavSection) => {
    onNavigate(section);
    setMobileMenuOpen(false);
  };

  const primaryActionLabel =
    activeUser.role === 'SUPER_ADMIN'
      ? 'Mairies & codes'
      : activeUser.role === 'MAIRE'
      ? 'Prendre un acte'
      : activeUser.role === 'CONSEIL'
      ? 'Nouvelle délibération'
      : activeUser.role === 'AGENT_NUMERISATION'
      ? 'Numériser'
      : activeUser.role === 'AGENT_GUICHET'
      ? 'Nouvelle copie'
      : activeUser.role === 'PRO_SANTE'
      ? 'Déclarer naissance'
      : 'Nouvelle déclaration';

  const sidebarContent = (
    <div className="flex h-full flex-col bg-white text-slate-800 border-r border-slate-200">
      <div className="flex items-center justify-between px-5 h-16 border-b border-slate-200">
        <button
          type="button"
          onClick={onGoHome}
          title="Page d’accueil"
          className="flex items-center gap-2.5 text-left focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 rounded"
        >
          <span className="flex h-8 w-8 items-center justify-center rounded-md bg-blue-700 text-white shrink-0">
            <ShieldCheck className="h-4 w-4" />
          </span>
          <span className="font-display text-lg font-bold tracking-tight text-slate-900 whitespace-nowrap">
            EtatCivil+
          </span>
        </button>
        <button
          type="button"
          onClick={() => setMobileMenuOpen(false)}
          className="lg:hidden p-1.5 text-slate-400 hover:text-slate-900"
          aria-label="Fermer le menu"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1" aria-label="Navigation">
        {visibleNavItems.map((item) => {
          const Icon = item.icon;
          const isActive = activeSection === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => handleNavClick(item.id)}
              className={`w-full flex items-center justify-between gap-3 px-3 py-2.5 text-sm font-medium rounded-md transition-colors whitespace-nowrap ${
                isActive
                  ? 'bg-blue-50 text-blue-800'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
              }`}
            >
              <span className="flex items-center gap-3 min-w-0">
                <Icon
                  className={`h-4 w-4 shrink-0 ${
                    isActive ? 'text-blue-700' : 'text-slate-400'
                  }`}
                />
                <span className="truncate">{item.label}</span>
              </span>
              {item.id === 'declarations' && pendingCount > 0 && (
                <span className="font-mono text-xs tabular-nums text-amber-700 font-semibold">
                  {pendingCount}
                </span>
              )}
            </button>
          );
        })}
      </nav>

      <div className="border-t border-slate-200 p-4 space-y-3 bg-slate-50/60">
        <div className="flex items-center gap-3">
          {activeUser.avatarUrl ? (
            <img
              src={activeUser.avatarUrl}
              alt={activeUser.nomComplet}
              referrerPolicy="no-referrer"
              className="h-9 w-9 rounded-full object-cover border border-slate-200 shrink-0"
            />
          ) : (
            <div className="flex h-9 w-9 items-center justify-center rounded-full bg-blue-50 border border-blue-200 text-xs font-semibold text-blue-800 shrink-0">
              {activeUser.nomComplet
                .split(' ')
                .slice(0, 2)
                .map((p) => p[0])
                .join('')}
            </div>
          )}
          <div className="min-w-0">
            <p className="text-sm font-medium text-slate-900 truncate">{activeUser.nomComplet}</p>
            <p className="text-xs text-slate-500 truncate">{getRoleLabel(activeUser.role)}</p>
          </div>
        </div>

        <p className="text-[11px] text-slate-500 truncate border-t border-slate-200 pt-2">
          {activeUser.espaceNom ? `${activeUser.espaceNom} · ` : ''}
          {activeUser.mairieNom}
        </p>

        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={onGoHome}
            className="inline-flex items-center justify-center gap-1.5 rounded-md border border-slate-200 bg-white px-2.5 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100 transition-colors"
          >
            <Home className="h-3.5 w-3.5" />
            <span>Accueil</span>
          </button>
          <button
            type="button"
            onClick={onLogout}
            className="inline-flex items-center justify-center gap-1.5 rounded-md border border-slate-200 bg-white px-2.5 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100 transition-colors"
          >
            <LogOut className="h-3.5 w-3.5" />
            <span>Quitter</span>
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-slate-50 text-slate-900">
      <aside className="hidden lg:block w-[248px] shrink-0 no-print sticky top-0 h-screen">
        {sidebarContent}
      </aside>

      {mobileMenuOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden no-print">
          <div
            className="fixed inset-0 bg-slate-900/40"
            onClick={() => setMobileMenuOpen(false)}
            aria-hidden="true"
          />
          <div className="relative w-72 max-w-full h-full z-10">{sidebarContent}</div>
        </div>
      )}

      <div className="flex-1 flex flex-col min-w-0">
        <header className="sticky top-0 z-30 bg-white border-b border-slate-200 px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-3 sm:gap-8 no-print">
          <div className="flex items-center gap-2.5 sm:gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setMobileMenuOpen(true)}
              className="lg:hidden p-2 -ml-2 text-slate-600 hover:text-slate-900 rounded-md shrink-0"
              aria-label="Ouvrir le menu"
            >
              <Menu className="h-5 w-5" />
            </button>
            <div className="flex items-center gap-2 text-sm min-w-0">
              <span className="text-slate-500 hidden sm:inline whitespace-nowrap">
                {activeUser.mairieId ? activeUser.mairieNom : 'Supervision Nationale'}
              </span>
              <span className="text-slate-300 hidden sm:inline" aria-hidden="true">
                /
              </span>
              <h1 className="font-semibold text-slate-900 truncate text-sm sm:text-base">
                {currentMeta?.sectionTitle}
              </h1>
            </div>
          </div>

          <div className="flex items-center gap-3 shrink-0">
            <button
              type="button"
              onClick={onQuickAction}
              className="inline-flex items-center gap-2 rounded-md bg-blue-700 px-3 sm:px-4 py-2 text-xs sm:text-sm font-medium text-white hover:bg-blue-800 transition-colors whitespace-nowrap shrink-0"
            >
              <span>{primaryActionLabel}</span>
            </button>
          </div>
        </header>

        <main className="flex-1 px-4 sm:px-6 lg:px-8 py-5 sm:py-7 max-w-[1240px] w-full mx-auto min-w-0">
          {children}
        </main>
      </div>
    </div>
  );
};
