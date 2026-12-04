import React, { useEffect, useRef, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  ShieldCheck,
} from 'lucide-react';
import type { MairieTenant, UtilisateurSysteme } from '../types/etatCivil';

interface AuthPortalViewProps {
  users: UtilisateurSysteme[];
  mairies: MairieTenant[];
  activeUser?: UtilisateurSysteme | null;
  screen?: 'LOGIN' | 'HOME';
  onScreenChange?: (screen: 'LOGIN' | 'HOME') => void;
  onReturnToWorkspace?: () => void;
  onLoginSuccess: (user: UtilisateurSysteme) => void;
  onSetupSuperAdmin: (payload: {
    nomComplet: string;
    email: string;
    telephone: string;
    identifiant: string;
    motDePasse: string;
  }) => { ok: true; user: UtilisateurSysteme } | { ok: false; error: string };
  onRegisterMaire: (payload: {
    codeMairieOuIdentifiant: string;
    codeActivation: string;
    nomComplet: string;
    email: string;
    telephone: string;
    identifiant: string;
    motDePasse: string;
  }) => { ok: true; user: UtilisateurSysteme } | { ok: false; error: string };
}

type AuthTab = 'LOGIN' | 'SIGNUP' | 'FORGOT';

function deriveIdentifiant(nomComplet: string, email: string): string {
  const fromEmail = email.split('@')[0]?.replace(/[^a-zA-Z0-9]/g, '').toUpperCase();
  if (fromEmail && fromEmail.length >= 3) return fromEmail;
  const fromName = nomComplet.replace(/[^a-zA-Z0-9]/g, '').toUpperCase().slice(0, 12);
  return fromName || `USR${Date.now().toString().slice(-4)}`;
}

function parseSignupPoste(value: string): 'SUPER_ADMIN' | 'MAIRIE' | null {
  const cleaned = value
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/[\s_-]+/g, ' ')
    .trim();
  if (cleaned === 'super admin' || cleaned === 'superadmin') {
    return 'SUPER_ADMIN';
  }
  if (cleaned === 'mairie' || cleaned === 'maire') {
    return 'MAIRIE';
  }
  return null;
}

export const AuthPortalView: React.FC<AuthPortalViewProps> = ({
  users,
  mairies,
  activeUser,
  screen,
  onScreenChange,
  onReturnToWorkspace,
  onLoginSuccess,
  onSetupSuperAdmin,
  onRegisterMaire,
}) => {
  const [internalScreen, setInternalScreen] = useState<'HOME' | 'LOGIN'>('HOME');
  const viewScreen = screen ?? internalScreen;
  const setViewScreen = (next: 'HOME' | 'LOGIN') => {
    setInternalScreen(next);
    onScreenChange?.(next);
  };

  const [loginTab, setLoginTab] = useState<AuthTab>('LOGIN');

  // Connexion classique (Nom, identifiant ou e-mail + mot de passe)
  const [loginIdentity, setLoginIdentity] = useState('');
  const [motDePasse, setMotDePasse] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [signupSuccessMsg, setSignupSuccessMsg] = useState<string | null>(null);

  // Création de compte
  const [signupPoste, setSignupPoste] = useState('');
  const [signupCodeMairie, setSignupCodeMairie] = useState('');
  const [signupCodeActivation, setSignupCodeActivation] = useState('');
  const [signupNom, setSignupNom] = useState('');
  const [signupEmail, setSignupEmail] = useState('');
  const [signupTel, setSignupTel] = useState('');
  const [signupPassword, setSignupPassword] = useState('');
  const [signupConfirm, setSignupConfirm] = useState('');
  const [showSignupPass, setShowSignupPass] = useState(false);

  const parsedSignupPoste = parseSignupPoste(signupPoste);

  // Mot de passe oublié
  const [recoveryIdentity, setRecoveryIdentity] = useState('');
  const [recoverySentMsg, setRecoverySentMsg] = useState<string | null>(null);
  const [recoveryErrorMsg, setRecoveryErrorMsg] = useState<string | null>(null);

  const redirectTimerRef = useRef<number | null>(null);

  const clearRedirectTimer = () => {
    if (redirectTimerRef.current !== null) {
      window.clearTimeout(redirectTimerRef.current);
      redirectTimerRef.current = null;
    }
  };

  useEffect(() => {
    return () => {
      if (redirectTimerRef.current !== null) {
        window.clearTimeout(redirectTimerRef.current);
      }
    };
  }, []);

  const openLoginScreen = () => {
    clearRedirectTimer();
    setErrorMsg(null);
    setSignupSuccessMsg(null);
    setRecoveryErrorMsg(null);
    setRecoverySentMsg(null);
    setLoginTab('LOGIN');
    setViewScreen('LOGIN');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleLoginSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const rawId = loginIdentity.trim();
    const cleanedUpper = rawId.toUpperCase();
    const cleanedLower = rawId.toLowerCase();
    const cleanedCode = motDePasse.trim();

    if (!rawId || !cleanedCode) {
      setErrorMsg('Veuillez saisir votre nom (ou e-mail) et votre mot de passe.');
      return;
    }

    const matched = users.find(
      (u) =>
        (u.email.toLowerCase() === cleanedLower ||
          u.nomComplet.toLowerCase() === cleanedLower ||
          u.identifiant.toUpperCase() === cleanedUpper) &&
        u.codeAcces === cleanedCode
    );

    if (!matched) {
      const pendingMairie = mairies.find(
        (m) =>
          !m.maireInscrit &&
          (m.codeMairie.toUpperCase() === cleanedUpper ||
            m.identifiantConnexion.toUpperCase() === cleanedUpper) &&
          m.codeAcces === cleanedCode
      );
      if (pendingMairie) {
        setErrorMsg(
          'Mairie enregistrée : finalisez d’abord la création de votre compte dans « Créer un compte ».'
        );
        return;
      }
      setErrorMsg('Nom, e-mail ou mot de passe incorrect.');
      return;
    }

    if (!matched.actif) {
      setErrorMsg('Votre compte a été désactivé par l’administration.');
      return;
    }

    if (matched.mairieId) {
      const mairie = mairies.find((m) => m.id === matched.mairieId);
      if (mairie && mairie.statut === 'SUSPENDUE') {
        setErrorMsg(`Accès suspendu pour ${mairie.nom}.`);
        return;
      }
    }

    setErrorMsg(null);
    setSignupSuccessMsg(null);
    setLoginIdentity('');
    setMotDePasse('');
    onLoginSuccess(matched);
  };

  const handleSignupSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!signupPoste.trim()) {
      setErrorMsg('Veuillez saisir votre poste.');
      return;
    }
    const resolvedPoste = parseSignupPoste(signupPoste);
    if (!resolvedPoste) {
      setErrorMsg('Poste non reconnu ou non autorisé pour la création de compte.');
      return;
    }
    if (signupPassword.trim().length < 6) {
      setErrorMsg('Le mot de passe doit contenir au moins 6 caractères.');
      return;
    }
    if (signupPassword !== signupConfirm) {
      setErrorMsg('Les deux mots de passe ne correspondent pas.');
      return;
    }

    const baseIdentifiant = deriveIdentifiant(signupNom, signupEmail);
    let generatedIdentifiant = baseIdentifiant;
    let suffix = 2;
    while (users.some((u) => u.identifiant.toUpperCase() === generatedIdentifiant)) {
      generatedIdentifiant = `${baseIdentifiant}${suffix}`;
      suffix += 1;
    }

    const res =
      resolvedPoste === 'SUPER_ADMIN'
        ? onSetupSuperAdmin({
            nomComplet: signupNom.trim(),
            email: signupEmail.trim(),
            telephone: signupTel.trim(),
            identifiant: generatedIdentifiant,
            motDePasse: signupPassword.trim(),
          })
        : onRegisterMaire({
            codeMairieOuIdentifiant: signupCodeMairie.trim(),
            codeActivation: signupCodeActivation.trim(),
            nomComplet: signupNom.trim(),
            email: signupEmail.trim(),
            telephone: signupTel.trim(),
            identifiant: generatedIdentifiant,
            motDePasse: signupPassword.trim(),
          });

    if (!res.ok) {
      setErrorMsg(res.error);
      return;
    }

    setErrorMsg(null);
    setSignupPoste('');
    setSignupCodeMairie('');
    setSignupCodeActivation('');
    setSignupNom('');
    setSignupEmail('');
    setSignupTel('');
    setSignupPassword('');
    setSignupConfirm('');
    setSignupSuccessMsg(
      'Compte créé avec succès. Connectez-vous maintenant avec votre nom ou e-mail et votre mot de passe.'
    );
    clearRedirectTimer();
    redirectTimerRef.current = window.setTimeout(() => {
      setSignupSuccessMsg(null);
      setLoginTab('LOGIN');
      redirectTimerRef.current = null;
    }, 1500);
  };

  const handleForgotSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!recoveryIdentity.trim()) {
      setRecoveryErrorMsg('Veuillez renseigner votre nom ou votre adresse e-mail.');
      setRecoverySentMsg(null);
      return;
    }
    setRecoveryErrorMsg(null);
    setRecoverySentMsg(
      'Votre demande a été enregistrée. Si un compte actif correspond à ces informations, des instructions de réinitialisation vous seront envoyées.'
    );
    setRecoveryIdentity('');
  };

  if (viewScreen === 'LOGIN') {
    const headerTitle =
      loginTab === 'SIGNUP'
        ? 'Créer un compte'
        : loginTab === 'FORGOT'
        ? 'Mot de passe oublié'
        : 'Connexion';

    const headerSubtitle =
      loginTab === 'SIGNUP'
        ? 'Renseignez vos informations personnelles'
        : loginTab === 'FORGOT'
        ? 'Saisissez votre nom ou votre e-mail pour récupérer votre accès'
        : 'Saisissez votre nom ou e-mail et votre mot de passe';

    return (
      <div className="min-h-screen bg-[#F3F4F6] text-slate-900 font-sans flex flex-col relative overflow-hidden">
        <header className="relative z-20 bg-white/90 backdrop-blur border-b border-slate-200/80 px-4 sm:px-6 lg:px-10 h-14 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={() => setViewScreen('HOME')}
            className="inline-flex items-center gap-1.5 sm:gap-2 text-xs sm:text-sm font-medium text-slate-600 hover:text-slate-900 whitespace-nowrap shrink-0"
          >
            <ArrowLeft className="h-4 w-4 shrink-0" />
            <span>Accueil</span>
          </button>

          <span className="text-xs font-medium text-slate-500 whitespace-nowrap">
            Authentification
          </span>
        </header>

        <main className="relative flex-1 flex items-center justify-center px-3 sm:px-6 py-4 sm:py-8 lg:py-10">
          {/* Décor de fond : 5 petits ronds bleus animés répartis sur toute la surface */}
          <div aria-hidden="true" className="pointer-events-none absolute inset-0 overflow-hidden">
            <span className="absolute top-8 left-[6%] w-16 h-16 sm:w-20 sm:h-20 rounded-full bg-gradient-to-br from-[#2563EB]/30 to-[#1D4ED8]/15 ring-1 ring-[#1D4ED8]/25 animate-orb-1" />
            <span className="absolute top-12 right-[8%] w-12 h-12 sm:w-14 sm:h-14 rounded-full bg-gradient-to-br from-[#3B82F6]/30 to-[#1D4ED8]/20 ring-1 ring-blue-400/30 animate-orb-2" />
            <span className="absolute top-1/2 -translate-y-1/2 left-[3%] w-10 h-10 sm:w-12 sm:h-12 rounded-full bg-gradient-to-br from-blue-400/30 to-blue-600/15 ring-1 ring-blue-400/25 animate-orb-3" />
            <span className="absolute bottom-10 left-[12%] w-14 h-14 sm:w-16 sm:h-16 rounded-full bg-gradient-to-br from-[#1D4ED8]/28 to-blue-400/15 ring-1 ring-[#1D4ED8]/25 animate-orb-2" />
            <span className="absolute bottom-8 right-[7%] w-20 h-20 sm:w-24 sm:h-24 rounded-full bg-gradient-to-br from-[#1D4ED8]/25 to-blue-500/12 ring-1 ring-blue-500/25 animate-orb-3" />
          </div>

          <div className="relative z-10 w-full max-w-[1040px] bg-white rounded-[22px] sm:rounded-[28px] shadow-xl shadow-slate-200/80 border border-slate-100 p-3 sm:p-5 grid grid-cols-1 lg:grid-cols-12 gap-4 lg:gap-6 items-stretch">
            {/* Panneau gauche : Vraie photo naturelle immobile sans voile bleu */}
            <div className="lg:col-span-6 rounded-[18px] sm:rounded-[22px] bg-slate-900 px-5 sm:px-9 py-6 sm:py-9 text-white relative overflow-hidden flex flex-col justify-between min-h-[260px] sm:min-h-[360px] lg:min-h-[560px]">
              <img
                src="/src/assets/images/login_mairie_cameroun_real_1796067456463.jpg"
                alt="Officiers d’état civil dans une mairie camerounaise"
                referrerPolicy="no-referrer"
                className="absolute inset-0 w-full h-full object-cover object-center"
              />

              <div
                aria-hidden="true"
                className="pointer-events-none absolute inset-x-0 top-0 h-44 bg-gradient-to-b from-black/65 via-black/25 to-transparent"
              />

              <div className="relative z-10 max-w-[320px]">
                <h2 className="font-display text-2xl sm:text-3xl lg:text-[34px] font-bold tracking-tight leading-[1.14] text-balance drop-shadow">
                  Simplifiez la gestion de{' '}
                  <span className="relative inline-block">
                    l’état civil.
                    <svg
                      viewBox="0 0 220 14"
                      fill="none"
                      aria-hidden="true"
                      className="absolute -bottom-1.5 sm:-bottom-2 left-0 w-full h-2.5 sm:h-3 text-white"
                    >
                      <path
                        d="M3 10.5C62 3.2 146 2.2 217 8.5"
                        stroke="currentColor"
                        strokeWidth="3.2"
                        strokeLinecap="round"
                      />
                    </svg>
                  </span>
                </h2>
              </div>
            </div>

            {/* Panneau droit blanc : Connexion classique / Créer un compte / Mot de passe oublié */}
            <div className="lg:col-span-6 flex flex-col justify-center px-3 sm:px-8 lg:px-10 py-4 sm:py-6">
              <div className="max-w-[390px] w-full mx-auto">
                {/* Logo centré */}
                <div className="flex items-center justify-center gap-2.5">
                  <span className="flex h-9 w-9 items-center justify-center rounded-full bg-[#1D4ED8] text-white shadow-sm shadow-blue-700/30">
                    <ShieldCheck className="h-4 w-4" />
                  </span>
                  <span className="font-display text-lg font-bold tracking-tight text-slate-900">
                    EtatCivil+
                  </span>
                </div>

                {/* Titre centré */}
                <div className="text-center mt-4">
                  <h1 className="font-display text-2xl sm:text-[26px] font-bold tracking-tight text-slate-900">
                    {headerTitle}
                  </h1>
                  <p className="font-sans text-xs text-slate-500 mt-1">{headerSubtitle}</p>
                </div>

                {loginTab === 'LOGIN' && (
                  <form onSubmit={handleLoginSubmit} className="mt-6 space-y-3.5">

                    <div>
                      <label htmlFor="login-identifiant" className="sr-only">
                        Nom ou adresse e-mail
                      </label>
                      <input
                        id="login-identifiant"
                        type="text"
                        required
                        autoComplete="username"
                        value={loginIdentity}
                        onChange={(e) => setLoginIdentity(e.target.value)}
                        placeholder="Nom ou adresse e-mail"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3.5 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60 transition-all"
                      />
                    </div>

                    <div className="relative">
                      <label htmlFor="login-code" className="sr-only">
                        Mot de passe
                      </label>
                      <input
                        id="login-code"
                        type={showPassword ? 'text' : 'password'}
                        required
                        autoComplete="current-password"
                        value={motDePasse}
                        onChange={(e) => setMotDePasse(e.target.value)}
                        placeholder="Mot de passe"
                        className="w-full rounded-xl bg-[#F4F5F7] pl-4 pr-11 py-3.5 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60 transition-all"
                      />
                      <button
                        type="button"
                        onClick={() => setShowPassword((prev) => !prev)}
                        aria-label={
                          showPassword ? 'Masquer le mot de passe' : 'Afficher le mot de passe'
                        }
                        className="absolute right-3.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700 p-1"
                      >
                        {showPassword ? (
                          <EyeOff className="h-4 w-4" />
                        ) : (
                          <Eye className="h-4 w-4" />
                        )}
                      </button>
                    </div>

                    <div className="flex items-center justify-between gap-2 pt-0.5">
                      <button
                        type="button"
                        onClick={() => {
                          setErrorMsg(null);
                          setSignupSuccessMsg(null);
                          setLoginTab('SIGNUP');
                        }}
                        className="text-xs font-medium text-[#1D4ED8] hover:underline"
                      >
                        Créer un compte
                      </button>

                      <button
                        type="button"
                        onClick={() => {
                          setErrorMsg(null);
                          setSignupSuccessMsg(null);
                          setRecoveryErrorMsg(null);
                          setRecoverySentMsg(null);
                          setLoginTab('FORGOT');
                        }}
                        className="text-xs font-medium text-slate-500 hover:text-[#1D4ED8] hover:underline"
                      >
                        Mot de passe oublié ?
                      </button>
                    </div>

                    {errorMsg && (
                      <div className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-800">
                        {errorMsg}
                      </div>
                    )}

                    <button
                      type="submit"
                      className="w-full rounded-xl bg-[#1D4ED8] hover:bg-[#1E40AF] px-4 py-3.5 text-sm font-semibold text-white transition-colors shadow-md shadow-blue-700/20"
                    >
                      Se connecter
                    </button>
                  </form>
                )}

                {loginTab === 'SIGNUP' && (
                  <form onSubmit={handleSignupSubmit} className="mt-6 space-y-3">
                    <div>
                      <input
                        type="text"
                        required
                        value={signupNom}
                        onChange={(e) => setSignupNom(e.target.value)}
                        placeholder="Nom complet"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                      />
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      <input
                        type="email"
                        required
                        value={signupEmail}
                        onChange={(e) => setSignupEmail(e.target.value)}
                        placeholder="Adresse e-mail"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                      />
                      <input
                        type="tel"
                        required
                        value={signupTel}
                        onChange={(e) => setSignupTel(e.target.value)}
                        placeholder="Téléphone"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3 text-sm font-mono text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                      />
                    </div>

                    <div>
                      <label htmlFor="signup-poste" className="sr-only">
                        Poste
                      </label>
                      <input
                        id="signup-poste"
                        type="text"
                        required
                        value={signupPoste}
                        onChange={(e) => {
                          setSignupPoste(e.target.value);
                          setErrorMsg(null);
                        }}
                        placeholder="Poste"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                      />
                    </div>

                    {parsedSignupPoste === 'MAIRIE' && (
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                        <input
                          type="text"
                          required
                          value={signupCodeMairie}
                          onChange={(e) => setSignupCodeMairie(e.target.value)}
                          placeholder="Code mairie"
                          className="w-full rounded-xl bg-[#F4F5F7] px-3.5 py-3 text-sm font-mono text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                        />
                        <input
                          type="text"
                          required
                          value={signupCodeActivation}
                          onChange={(e) => setSignupCodeActivation(e.target.value)}
                          placeholder="Code d’activation"
                          className="w-full rounded-xl bg-[#F4F5F7] px-3.5 py-3 text-sm font-mono text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                        />
                      </div>
                    )}

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      <div className="relative">
                        <input
                          type={showSignupPass ? 'text' : 'password'}
                          required
                          minLength={6}
                          value={signupPassword}
                          onChange={(e) => setSignupPassword(e.target.value)}
                          placeholder="Mot de passe"
                          className="w-full rounded-xl bg-[#F4F5F7] pl-4 pr-10 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                        />
                        <button
                          type="button"
                          onClick={() => setShowSignupPass((p) => !p)}
                          aria-label="Afficher ou masquer le mot de passe"
                          className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700"
                        >
                          {showSignupPass ? (
                            <EyeOff className="h-4 w-4" />
                          ) : (
                            <Eye className="h-4 w-4" />
                          )}
                        </button>
                      </div>
                      <input
                        type={showSignupPass ? 'text' : 'password'}
                        required
                        minLength={6}
                        value={signupConfirm}
                        onChange={(e) => setSignupConfirm(e.target.value)}
                        placeholder="Confirmer"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60"
                      />
                    </div>

                    {signupSuccessMsg && (
                      <div className="p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-xs text-emerald-900 flex items-start gap-2 leading-relaxed">
                        <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0 mt-0.5" />
                        <span>{signupSuccessMsg}</span>
                      </div>
                    )}

                    {errorMsg && (
                      <div className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-800">
                        {errorMsg}
                      </div>
                    )}

                    <button
                      type="submit"
                      disabled={Boolean(signupSuccessMsg)}
                      className="w-full rounded-xl bg-[#1D4ED8] hover:bg-[#1E40AF] disabled:opacity-60 px-4 py-3.5 text-sm font-semibold text-white transition-colors shadow-md shadow-blue-700/20"
                    >
                      Valider et créer le compte
                    </button>

                    <div className="text-center pt-1">
                      <button
                        type="button"
                        onClick={() => {
                          clearRedirectTimer();
                          setErrorMsg(null);
                          setSignupSuccessMsg(null);
                          setLoginTab('LOGIN');
                        }}
                        className="text-xs font-medium text-slate-500 hover:text-[#1D4ED8] transition-colors"
                      >
                        Retour à la connexion
                      </button>
                    </div>
                  </form>
                )}

                {loginTab === 'FORGOT' && (
                  <form onSubmit={handleForgotSubmit} className="mt-5 space-y-3.5">
                    <div>
                      <label htmlFor="recovery-identifiant" className="sr-only">
                        Nom ou adresse e-mail
                      </label>
                      <input
                        id="recovery-identifiant"
                        type="text"
                        required
                        value={recoveryIdentity}
                        onChange={(e) => setRecoveryIdentity(e.target.value)}
                        placeholder="Nom ou adresse e-mail"
                        className="w-full rounded-xl bg-[#F4F5F7] px-4 py-3.5 text-sm text-slate-900 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#1D4ED8]/60 transition-all"
                      />
                    </div>

                    {recoveryErrorMsg && (
                      <div className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-800">
                        {recoveryErrorMsg}
                      </div>
                    )}

                    {recoverySentMsg && (
                      <div className="p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-xs text-emerald-900 flex items-start gap-2 leading-relaxed">
                        <CheckCircle2 className="h-4 w-4 text-emerald-700 shrink-0 mt-0.5" />
                        <span>{recoverySentMsg}</span>
                      </div>
                    )}

                    <button
                      type="submit"
                      className="w-full rounded-xl bg-[#1D4ED8] hover:bg-[#1E40AF] px-4 py-3.5 text-sm font-semibold text-white transition-colors shadow-md shadow-blue-700/20"
                    >
                      Réinitialiser le mot de passe
                    </button>

                    <div className="text-center pt-1">
                      <button
                        type="button"
                        onClick={() => {
                          setRecoverySentMsg(null);
                          setRecoveryErrorMsg(null);
                          setLoginTab('LOGIN');
                        }}
                        className="text-xs font-medium text-slate-500 hover:text-[#1D4ED8] transition-colors"
                      >
                        Retour à la connexion
                      </button>
                    </div>
                  </form>
                )}
              </div>
            </div>
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-white text-slate-900 font-sans flex flex-col">
      {/* Top Bar sobre */}
      <header className="sticky top-0 z-40 bg-white/95 backdrop-blur border-b border-slate-200/80">
        <div className="w-full px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <a
            href="#accueil"
            className="flex items-center gap-2.5 whitespace-nowrap shrink-0 text-slate-900"
          >
            <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#1D4ED8] text-white">
              <ShieldCheck className="h-4 w-4" />
            </span>
            <span className="font-display text-base sm:text-lg font-bold tracking-tight">
              EtatCivil+
            </span>
          </a>

          <div className="flex items-center gap-3 shrink-0">
            {activeUser && onReturnToWorkspace ? (
              <button
                type="button"
                onClick={onReturnToWorkspace}
                className="inline-flex items-center gap-2 rounded-xl bg-[#1D4ED8] px-4 py-2 text-xs sm:text-sm font-medium text-white hover:bg-[#1E40AF] transition-colors whitespace-nowrap shrink-0 shadow-sm shadow-blue-700/20"
              >
                <span>Mon espace</span>
                <ArrowRight className="h-3.5 w-3.5 shrink-0" />
              </button>
            ) : (
              <button
                type="button"
                onClick={openLoginScreen}
                className="inline-flex items-center gap-2 rounded-xl bg-[#1D4ED8] px-4 py-2 text-xs sm:text-sm font-medium text-white hover:bg-[#1E40AF] transition-colors whitespace-nowrap shrink-0 shadow-sm shadow-blue-700/20"
              >
                <span>Connexion</span>
              </button>
            )}
          </div>
        </div>
      </header>

      {/* Split 50/50 pleine hauteur en gardant l'emplacement actuel (texte à gauche, visuel à droite) */}
      <main id="accueil" className="flex-1 grid grid-cols-1 lg:grid-cols-2">
        {/* Moitié gauche blanche : contenu actuel centré verticalement */}
        <section className="bg-white flex flex-col justify-between px-6 sm:px-12 lg:px-16 py-10 sm:py-14">
          <div className="flex-1 flex items-center">
            <div className="max-w-[560px] w-full mx-auto space-y-7">
              <p className="text-sm font-semibold tracking-wide text-[#1D4ED8]">
                République du Cameroun · État civil numérique
              </p>

              <h1
                className="font-display font-bold tracking-tight text-slate-900 leading-[1.1] text-balance"
                style={{ fontSize: 'clamp(2.4rem, 4.2vw, 3.6rem)' }}
              >
                L’état civil numérique, simple et fiable.
              </h1>

              <ul className="space-y-3 text-base sm:text-lg text-slate-700 pt-1">
                <li>– Déclarations</li>
                <li>– Gestion par mairie</li>
                <li>– Suivi du Conseil</li>
                <li>– Signature électronique</li>
              </ul>

              <div className="pt-2">
                <button
                  type="button"
                  onClick={() =>
                    activeUser && onReturnToWorkspace
                      ? onReturnToWorkspace()
                      : openLoginScreen()
                  }
                  className="inline-flex items-center justify-center gap-2.5 rounded-xl bg-[#1D4ED8] px-8 py-4 text-base font-semibold text-white hover:bg-[#1E40AF] transition-colors whitespace-nowrap shadow-md shadow-blue-700/20 w-full sm:w-auto"
                >
                  <span>{activeUser ? 'Mon espace' : 'Se connecter'}</span>
                  <ArrowRight className="h-4 w-4 shrink-0" />
                </button>
              </div>
            </div>
          </div>

          
        </section>

        {/* Moitié droite : grande photo animée pleine hauteur et pleine largeur sans fond bleu */}
        <section className="relative overflow-hidden bg-slate-900 min-h-[340px] sm:min-h-[440px] lg:min-h-full">
          <img
            src="/src/assets/images/hero_mairie_numerique_1796060598542.jpg"
            alt="Mairie numérique au Cameroun"
            referrerPolicy="no-referrer"
            className="absolute inset-0 w-full h-full object-cover object-center animate-photo-kenburns"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-y-0 w-1/3 bg-gradient-to-r from-transparent via-white/25 to-transparent animate-login-sweep"
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-x-0 bottom-0 h-36 bg-gradient-to-t from-black/70 via-black/25 to-transparent"
          />
          <div className="relative z-10 h-full flex items-end p-6 sm:p-10">
            <p className="text-sm sm:text-base font-medium text-white drop-shadow">
              Gestion communale numérique et suivi des actes en temps réel.
            </p>
          </div>
        </section>
      </main>

      <footer className="border-t border-slate-200 bg-slate-50">
        <div className="w-full px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-3 text-sm text-slate-500">
          <div className="flex items-center gap-2">
            <span className="flex h-6 w-6 items-center justify-center rounded-md bg-[#1D4ED8] text-white">
              <ShieldCheck className="h-3.5 w-3.5" />
            </span>
            <span className="font-display font-semibold text-slate-700">EtatCivil+</span>
            <span>· République du Cameroun</span>
          </div>
          <p className="text-center">Déclaration et délivrance numériques des actes d’état civil</p>
          <p>© {new Date().getFullYear()} EtatCivil+</p>
        </div>
      </footer>
    </div>
  );
};
