/**
 * Bouchons en mémoire de cite-service, conformes à son openapi.yaml : le web avance sans le backend.
 * Mêmes règles que le service : critères publiés à la création (RG-14), score pondéré entier et classement
 * reproductible (EF-52), délai d'acceptation (EF-53), liste d'attente (EF-55), caution restituée (EF-54).
 */
import type {
  Candidature,
  ChambreRemise,
  Constat,
  EtatDesLieux,
  LigneClassement,
  Session,
  SituationSociale,
  TypeEtatDesLieux,
} from './cite'

interface Reponse {
  statut: number
  corps?: unknown
}

const NOTE_SOCIALE: Record<SituationSociale, number> = { AUCUNE_DIFFICULTE: 0, DIFFICULTE_MODEREE: 50, GRANDE_DIFFICULTE: 100 }
const DELAI_ACCEPTATION_MS = 72 * 3600 * 1000
const PHOTOS_MAX = 6
const CHECKLIST = [
  ['PORTE', 'Porte et serrure'],
  ['FENETRES', 'Fenêtres et volets'],
  ['MURS', 'Murs et plafond'],
  ['SOL', 'Sol'],
  ['LIT', 'Lit et matelas'],
  ['MOBILIER', 'Bureau, chaise et placard'],
  ['ELECTRICITE', 'Prises, interrupteurs et éclairage'],
  ['PLOMBERIE', 'Lavabo, robinetterie et douche'],
  ['CLES', 'Clés remises'],
] as const

interface Etat {
  sessions: Session[]
  candidatures: Candidature[]
  etatsDesLieux: EtatDesLieux[]
  suivant: number
}

let etat: Etat = initial()

function identifiant(prefixe: string): string {
  etat.suivant += 1
  return `${prefixe}-${String(etat.suivant).padStart(4, '0')}`
}

function criteres(publiesLe: string) {
  return { poidsInscriptionActive: 40, poidsEloignement: 35, poidsSituationSociale: 25, plafondEloignementKm: 300, publiesLe }
}

function session(id: string, residence: string, chambres: number, caution: number, etatSession: Session['etat']): Session {
  return {
    id,
    residence,
    anneeAcademique: '2026-2027',
    chambresDisponibles: chambres,
    cautionFcfa: caution,
    etat: etatSession,
    criteres: criteres('2026-11-20T08:00:00Z'),
    ouverteLe: etatSession === 'FERMEE' ? null : '2026-11-21T08:00:00Z',
    clotureeLe: etatSession === 'CLOTUREE' || etatSession === 'LISTE_VALIDEE' ? '2026-12-01T17:00:00Z' : null,
    listeValideeLe: etatSession === 'LISTE_VALIDEE' ? '2026-12-02T09:00:00Z' : null,
  }
}

function candidature(
  id: string,
  sessionId: string,
  matricule: string,
  km: number,
  situation: SituationSociale,
  etatCandidature: Candidature['etat'],
  extra: Partial<Candidature> = {},
): Candidature {
  return {
    id,
    sessionId,
    matricule,
    niveau: 'LICENCE_2',
    inscriptionActive: true,
    eloignementKm: km,
    situationSociale: situation,
    nombrePieces: 2,
    etat: etatCandidature,
    deposeeLe: `2026-11-2${id.slice(-1)}T10:00:00Z`,
    rangIndicatif: null,
    nombreCandidats: null,
    chambre: null,
    dateLimiteAcceptation: null,
    accepteeLe: null,
    motifRejet: null,
    ...extra,
  }
}

function initial(): Etat {
  return {
    suivant: 100,
    sessions: [
      session('session-ngoa', 'Cité universitaire de Ngoa-Ekellé (Yaoundé I)', 2, 15000, 'CLOTUREE'),
      session('session-dschang', 'Résidence universitaire de Dschang', 2, 12000, 'LISTE_VALIDEE'),
      session('session-douala', 'Cité universitaire de Douala', 30, 15000, 'FERMEE'),
    ],
    candidatures: [
      candidature('cand-1', 'session-ngoa', '21Y1001', 250, 'GRANDE_DIFFICULTE', 'EN_ETUDE'),
      candidature('cand-2', 'session-ngoa', '21Y1002', 40, 'AUCUNE_DIFFICULTE', 'EN_ETUDE'),
      candidature('cand-3', 'session-ngoa', '21Y1003', 300, 'DIFFICULTE_MODEREE', 'EN_ETUDE'),
      candidature('cand-4', 'session-ngoa', '21Y1004', 120, 'DIFFICULTE_MODEREE', 'EN_ETUDE'),
      candidature('cand-5', 'session-dschang', '22D2001', 280, 'GRANDE_DIFFICULTE', 'ATTRIBUEE', {
        rangIndicatif: 1, chambre: 'D-12', dateLimiteAcceptation: '2026-12-05T09:00:00Z', accepteeLe: '2026-12-03T14:00:00Z',
      }),
      candidature('cand-6', 'session-dschang', '22D2002', 150, 'DIFFICULTE_MODEREE', 'ATTRIBUEE', {
        rangIndicatif: 2, chambre: 'D-14', dateLimiteAcceptation: '2026-12-09T09:00:00Z',
      }),
      candidature('cand-7', 'session-dschang', '22D2003', 60, 'AUCUNE_DIFFICULTE', 'LISTE_ATTENTE', { rangIndicatif: 3 }),
    ],
    etatsDesLieux: [],
  }
}

export function reinitialiserBouchonsCite() {
  etat = initial()
}

/** Score entier : somme des pondérations × notes sur 100 (même calcul que cite-service). */
export function score(c: Candidature, s: Session): number {
  const k = s.criteres
  const noteEloignement = Math.floor((Math.min(c.eloignementKm, k.plafondEloignementKm) * 100) / k.plafondEloignementKm)
  return k.poidsInscriptionActive * (c.inscriptionActive ? 100 : 0) + k.poidsEloignement * noteEloignement
    + k.poidsSituationSociale * NOTE_SOCIALE[c.situationSociale]
}

function classer(s: Session, liste: Candidature[]): LigneClassement[] {
  return liste
    .map((c) => ({ c, score: score(c, s) }))
    .sort((a, b) => b.score - a.score || (a.c.deposeeLe ?? '').localeCompare(b.c.deposeeLe ?? '') || a.c.id.localeCompare(b.c.id))
    .map(({ c, score: points }, i) => ligne(c, i + 1, points, i + 1 <= s.chambresDisponibles))
}

function ligne(c: Candidature, rang: number, points: number, retenue: boolean): LigneClassement {
  return {
    rang, score: points, retenue, candidatureId: c.id, matricule: c.matricule, niveau: c.niveau,
    inscriptionActive: c.inscriptionActive, eloignementKm: c.eloignementKm, situationSociale: c.situationSociale,
    etat: c.etat, chambre: c.chambre, dateLimiteAcceptation: c.dateLimiteAcceptation, accepteeLe: c.accepteeLe,
  }
}

function classement(s: Session): LigneClassement[] {
  const deSession = etat.candidatures.filter((c) => c.sessionId === s.id)
  if (s.etat === 'LISTE_VALIDEE') {
    return deSession
      .filter((c) => c.rangIndicatif !== null)
      .sort((a, b) => (a.rangIndicatif ?? 0) - (b.rangIndicatif ?? 0))
      .map((c) => ligne(c, c.rangIndicatif ?? 0, score(c, s), (c.rangIndicatif ?? 0) <= s.chambresDisponibles))
  }
  return classer(s, deSession.filter((c) => c.etat === 'DEPOSEE' || c.etat === 'EN_ETUDE'))
}

const ok = (corps: unknown, statut = 200): Reponse => ({ statut, corps: structuredClone(corps) })
const probleme = (statut: number, detail: string): Reponse => ({ statut, corps: { status: statut, detail } })
const transition = (action: string, etatCourant: string) => probleme(409, `Action « ${action} » impossible dans l’état « ${etatCourant} »`)

function edlVierge(candidatureId: string, type: TypeEtatDesLieux): EtatDesLieux {
  return {
    id: identifiant('edl'), candidatureId, type, statut: 'A_FAIRE', nombrePhotos: 0, signeLe: null, cautionRestitueeFcfa: null,
    elements: CHECKLIST.map(([code, libelle]) => ({ code, libelle, etat: null, commentaire: null, retenueFcfa: 0 })),
  }
}

type Gestionnaire = (m: RegExpExecArray, corps: unknown) => Reponse

const routes: [string, RegExp, Gestionnaire][] = [
  ['GET', /^\/api\/cite\/sessions$/, () => ok([...etat.sessions].reverse())],
  ['POST', /^\/api\/cite\/sessions$/, (_, corps) => {
    const c = corps as Omit<Session, 'id'>
    const nouvelle: Session = {
      id: identifiant('session'), residence: c.residence, anneeAcademique: c.anneeAcademique,
      chambresDisponibles: c.chambresDisponibles, cautionFcfa: c.cautionFcfa, etat: 'FERMEE',
      criteres: criteres(new Date().toISOString()), ouverteLe: null, clotureeLe: null, listeValideeLe: null,
    }
    etat.sessions.push(nouvelle)
    return ok(nouvelle, 201)
  }],
  ['POST', /^\/api\/cite\/sessions\/([^/]+)\/ouverture$/, ([, id]) => changerSession(id, 'FERMEE', 'OUVERTE', 'ouvrir la session')],
  ['POST', /^\/api\/cite\/sessions\/([^/]+)\/cloture$/, ([, id]) => {
    const r = changerSession(id, 'OUVERTE', 'CLOTUREE', 'clôturer la session')
    if (r.statut === 200) etat.candidatures.filter((c) => c.sessionId === id && c.etat === 'DEPOSEE').forEach((c) => { c.etat = 'EN_ETUDE' })
    return r
  }],
  ['GET', /^\/api\/cite\/sessions\/([^/]+)\/classement$/, ([, id]) => {
    const s = etat.sessions.find((x) => x.id === id)
    return s ? ok(classement(s)) : probleme(404, 'Session de candidatures introuvable.')
  }],
  ['POST', /^\/api\/cite\/sessions\/([^/]+)\/classement\/validation$/, ([, id]) => {
    const s = etat.sessions.find((x) => x.id === id)
    if (!s) return probleme(404, 'Session de candidatures introuvable.')
    if (s.etat !== 'CLOTUREE') return transition('valider la liste', s.etat)
    for (const l of classer(s, etat.candidatures.filter((c) => c.sessionId === id && c.etat === 'EN_ETUDE'))) {
      const c = etat.candidatures.find((x) => x.id === l.candidatureId)!
      c.rangIndicatif = l.rang
      if (!l.retenue) c.etat = 'LISTE_ATTENTE'
    }
    s.etat = 'LISTE_VALIDEE'
    s.listeValideeLe = new Date().toISOString()
    return ok(classement(s))
  }],
  ['GET', /^\/api\/cite\/sessions\/([^/]+)\/liste-attente$/, ([, id]) => ok(listeAttente(id))],
  ['GET', /^\/api\/cite\/sessions\/([^/]+)\/etats-des-lieux$/, ([, id]) => {
    const s = etat.sessions.find((x) => x.id === id)
    if (!s) return probleme(404, 'Session de candidatures introuvable.')
    const remises: ChambreRemise[] = etat.candidatures
      .filter((c) => c.sessionId === id && c.etat === 'ATTRIBUEE' && c.accepteeLe)
      .map((c) => ({
        candidatureId: c.id, matricule: c.matricule, chambre: c.chambre!, accepteeLe: c.accepteeLe!, cautionFcfa: s.cautionFcfa,
        entree: etat.etatsDesLieux.find((e) => e.candidatureId === c.id && e.type === 'ENTREE') ?? null,
        sortie: etat.etatsDesLieux.find((e) => e.candidatureId === c.id && e.type === 'SORTIE') ?? null,
      }))
    return ok(remises)
  }],
  ['POST', /^\/api\/cite\/candidatures\/([^/]+)\/attribution$/, ([, id], corps) => {
    const c = etat.candidatures.find((x) => x.id === id)
    if (!c) return probleme(404, 'Candidature introuvable.')
    const s = etat.sessions.find((x) => x.id === c.sessionId)!
    if (s.etat !== 'LISTE_VALIDEE') return transition('attribuer une chambre', s.etat)
    if (c.etat !== 'EN_ETUDE' && c.etat !== 'LISTE_ATTENTE') return transition('attribuer une chambre', c.etat)
    const attribuees = etat.candidatures.filter((x) => x.sessionId === s.id && x.etat === 'ATTRIBUEE')
    if (attribuees.length >= s.chambresDisponibles) return probleme(409, 'Toutes les chambres de la session sont déjà attribuées.')
    const chambre = String((corps as { chambre: string }).chambre).trim()
    if (attribuees.some((x) => x.chambre === chambre)) return probleme(409, `La chambre ${chambre} est déjà attribuée.`)
    attribuer(c, chambre)
    return ok(c)
  }],
  ['POST', /^\/api\/cite\/candidatures\/([^/]+)\/rejet$/, ([, id], corps) => {
    const c = etat.candidatures.find((x) => x.id === id)
    if (!c) return probleme(404, 'Candidature introuvable.')
    if (!['DEPOSEE', 'EN_ETUDE', 'LISTE_ATTENTE'].includes(c.etat)) return transition('rejeter', c.etat)
    c.etat = 'REJETEE'
    c.motifRejet = (corps as { motif: string }).motif
    return ok(c)
  }],
  ['POST', /^\/api\/cite\/candidatures\/([^/]+)\/etats-des-lieux$/, ([, id], corps) => {
    const c = etat.candidatures.find((x) => x.id === id)
    if (!c) return probleme(404, 'Candidature introuvable.')
    if (c.etat !== 'ATTRIBUEE' || !c.accepteeLe) return probleme(409, 'L’état des lieux suppose une chambre attribuée et acceptée.')
    const type = (corps as { type: TypeEtatDesLieux }).type
    if (etat.etatsDesLieux.some((e) => e.candidatureId === id && e.type === type)) return probleme(409, 'Cet état des lieux existe déjà.')
    const entree = etat.etatsDesLieux.find((e) => e.candidatureId === id && e.type === 'ENTREE')
    if (type === 'SORTIE' && entree?.statut !== 'SIGNE') return probleme(409, 'L’état des lieux d’entrée doit être signé avant celui de sortie.')
    const edl = edlVierge(id, type)
    etat.etatsDesLieux.push(edl)
    return ok(edl, 201)
  }],
  ['PUT', /^\/api\/cite\/etats-des-lieux\/([^/]+)\/elements$/, ([, id], corps) => {
    const edl = etat.etatsDesLieux.find((e) => e.id === id)
    if (!edl) return probleme(404, 'État des lieux introuvable.')
    if (edl.statut === 'SIGNE') return transition('modifier l’état des lieux', 'SIGNE')
    for (const constat of (corps as { elements: Constat[] }).elements) {
      const element = edl.elements.find((e) => e.code === constat.code)
      if (!element) return probleme(400, `Élément inconnu dans la checklist : ${constat.code}`)
      element.etat = constat.etat
      element.commentaire = constat.commentaire ?? null
      element.retenueFcfa = edl.type === 'SORTIE' ? (constat.retenueFcfa ?? 0) : 0
    }
    return ok(edl)
  }],
  ['POST', /^\/api\/cite\/etats-des-lieux\/([^/]+)\/photos$/, ([, id]) => {
    const edl = etat.etatsDesLieux.find((e) => e.id === id)
    if (!edl) return probleme(404, 'État des lieux introuvable.')
    if (edl.statut === 'SIGNE') return transition('modifier l’état des lieux', 'SIGNE')
    if (edl.nombrePhotos >= PHOTOS_MAX) return probleme(409, `Un état des lieux compte au plus ${PHOTOS_MAX} photos.`)
    edl.nombrePhotos += 1
    return ok(edl)
  }],
  ['POST', /^\/api\/cite\/etats-des-lieux\/([^/]+)\/signature$/, ([, id]) => {
    const edl = etat.etatsDesLieux.find((e) => e.id === id)
    if (!edl) return probleme(404, 'État des lieux introuvable.')
    if (edl.statut === 'SIGNE') return transition('signer l’état des lieux', 'SIGNE')
    if (edl.elements.some((e) => e.etat === null)) return probleme(409, 'Tous les éléments de la checklist doivent être renseignés avant la signature.')
    if (edl.type === 'SORTIE') {
      const entree = etat.etatsDesLieux.find((e) => e.candidatureId === edl.candidatureId && e.type === 'ENTREE')!
      const c = etat.candidatures.find((x) => x.id === edl.candidatureId)!
      const caution = etat.sessions.find((s) => s.id === c.sessionId)!.cautionFcfa
      const retenues = edl.elements
        .filter((e) => e.etat === 'DEGRADE' && entree.elements.find((x) => x.code === e.code)?.etat !== 'DEGRADE')
        .reduce((total, e) => total + e.retenueFcfa, 0)
      edl.cautionRestitueeFcfa = Math.max(0, caution - retenues)
    }
    edl.statut = 'SIGNE'
    edl.signeLe = new Date().toISOString()
    return ok(edl)
  }],
]

function changerSession(id: string, depuis: Session['etat'], vers: Session['etat'], action: string): Reponse {
  const s = etat.sessions.find((x) => x.id === id)
  if (!s) return probleme(404, 'Session de candidatures introuvable.')
  if (s.etat !== depuis) return transition(action, s.etat)
  s.etat = vers
  const maintenant = new Date().toISOString()
  if (vers === 'OUVERTE') s.ouverteLe = maintenant
  if (vers === 'CLOTUREE') s.clotureeLe = maintenant
  return ok(s)
}

function listeAttente(sessionId: string): Candidature[] {
  return etat.candidatures
    .filter((c) => c.sessionId === sessionId && c.etat === 'LISTE_ATTENTE')
    .sort((a, b) => (a.rangIndicatif ?? 0) - (b.rangIndicatif ?? 0))
}

function attribuer(c: Candidature, chambre: string) {
  c.etat = 'ATTRIBUEE'
  c.chambre = chambre
  c.dateLimiteAcceptation = new Date(Date.now() + DELAI_ACCEPTATION_MS).toISOString()
  c.accepteeLe = null
}

export function repondreCite(methode: string, chemin: string, corps: unknown): Reponse {
  const adresse = chemin.split('?')[0]
  for (const [verbe, motif, gestionnaire] of routes) {
    const correspondance = verbe === methode ? motif.exec(adresse) : null
    if (correspondance) return gestionnaire(correspondance, corps)
  }
  return probleme(404, `Aucun bouchon pour ${methode} ${adresse}.`)
}
