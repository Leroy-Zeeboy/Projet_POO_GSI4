/**
 * Bouchons en mémoire des contrats OpenAPI (VITE_BOUCHONS=true) : le web avance sans le backend.
 * Ils reproduisent les règles visibles côté client : montant calculé par le serveur, paiement confirmé
 * seulement par l'« opérateur » (numéro finissant par 99 = échec, 98 = pas de rappel, comme le simulateur),
 * paiement en échec sans effet (RG-09), retrait ≤ solde et ≤ liquidités (RG-10), une seule réservation
 * par logement (RG-07), aucun téléphone de bailleur dans une réponse (RG-02).
 *
 * En mode bouchons, le jeton vaut « bouchon:ROLE1,ROLE2 » (voir stores/session.ts).
 */
import type { ReponseBrute, Transport } from './client'
import type {
  Alerte,
  AnnonceSignalee,
  Avis,
  Bail,
  CartePublique,
  CompteBailleur,
  Creneau,
  DossierBailleur,
  DossierRecu,
  Echeance,
  EtatDesLieux,
  Incident,
  LogementDetail,
  Mouvement,
  Operateur,
  Paiement,
  Photo,
  ProfilEtudiant,
  Reservation,
  ResumeAnnonce,
  Retrait,
  Transaction,
  Visite,
} from './types'

const BAILLEUR_DEMO = '6c1f6a2e-0000-4000-8000-00000000b001'
const AUTRE_BAILLEUR = '6c1f6a2e-0000-4000-8000-00000000b002'
const CODE_OTP_BOUCHON = '123456'

interface LogementStocke {
  detail: LogementDetail
  bailleurId: string
}

/** L'auteur et le bailleur restent côté serveur ; seuls les champs d'Avis sont renvoyés. */
interface AvisStocke {
  avis: Avis
  logementId: string
  bailleurId: string
  auteur: 'DEMO' | 'AUTRE'
  motifSignalement?: string
  signaleLe?: string
}

interface PaiementStocke {
  paiement: Paiement
  numero: string
}

interface RetraitStocke {
  retrait: Retrait
}

interface Etat {
  logements: LogementStocke[]
  compteBailleur: CompteBailleur | null
  dossiersBailleurs: DossierBailleur[]
  bailleursSuspendus: Set<string>
  profil: ProfilEtudiant
  favoris: Set<string>
  visites: Visite[]
  dossiers: DossierRecu[]
  reservations: Reservation[]
  baux: Bail[]
  etatsDesLieux: EtatDesLieux[]
  paiements: PaiementStocke[]
  clesPaiement: Map<string, string>
  echeances: Map<string, Echeance[]>
  solde: number
  liquidites: number
  mouvements: Mouvement[]
  retraits: RetraitStocke[]
  clesRetrait: Map<string, string>
  transactions: Transaction[]
  incidents: Incident[]
  signalees: AnnonceSignalee[]
  avis: AvisStocke[]
  alertes: Alerte[]
  emailsComptes: Set<string>
  otps: Map<string, number>
  compteur: number
}

let etat: Etat
let delaiMs = 0

function id(prefixe: number): string {
  etat.compteur += 1
  return `${prefixe.toString(16).padStart(8, '0')}-0000-4000-8000-${etat.compteur.toString().padStart(12, '0')}`
}

function maintenant(): string {
  return new Date().toISOString()
}

function jour(decalage: number): string {
  const d = new Date()
  d.setUTCDate(d.getUTCDate() + decalage)
  return d.toISOString().slice(0, 10)
}

const PHOTO_EXEMPLE =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" width="320" height="200"><rect width="100%" height="100%" fill="#d3f0df"/><text x="50%" y="50%" text-anchor="middle" fill="#0d573a" font-family="sans-serif">Photo</text></svg>')

/** Seuls les 2 premiers et 2 derniers chiffres restent visibles (NumeroMasque des contrats). */
function masquer(numero: string): string {
  const local = numero.replace(/\s/g, '').replace(/^237/, '')
  return `${local.slice(0, 2)}•••••${local.slice(-2)}`
}

function logement(
  n: number,
  titre: string,
  campus: LogementDetail['campus'],
  type: LogementDetail['type'],
  loyer: number,
  caution: number | null,
  bailleurId: string,
  options: Partial<LogementDetail> = {},
): LogementStocke {
  return {
    bailleurId,
    detail: {
      id: `3f0b8a52-6a8e-4f7a-9d61-${n.toString().padStart(12, '0')}`,
      titre,
      type,
      campus,
      distanceMinutes: 5 + n * 2,
      loyerMensuelFcfa: loyer,
      loyerAnnuelFcfa: loyer * 12,
      statut: 'PUBLIEE',
      verifie: true,
      visiteDisponible: n % 3 !== 0,
      placesRestantes: type === 'MINI_CITE' ? 3 : 1,
      vignette: PHOTO_EXEMPLE,
      adresse: `Rue ${n}, quartier universitaire`,
      nombrePieces: type === 'APPARTEMENT' ? 3 : 1,
      cautionFcfa: caution,
      reservationEnLigne: caution !== null,
      equipements: ['EAU_COURANTE', 'ELECTRICITE_PREPAYEE', ...(n % 2 ? (['DOUCHE_INTERNE', 'GARDIEN'] as const) : (['FORAGE'] as const))],
      photos: [{ id: `p-${n}`, ordre: 1, url: PHOTO_EXEMPLE, urlVignette: PHOTO_EXEMPLE }],
      latitude: null,
      longitude: null,
      ...options,
    },
  }
}

function etatInitial(): Etat {
  const logements = [
    logement(1, 'Studio meublé Ngoa-Ekellé', 'YAOUNDE_1', 'STUDIO', 35000, 70000, BAILLEUR_DEMO),
    logement(2, 'Chambre calme près de l’amphi 700', 'YAOUNDE_1', 'CHAMBRE', 18000, 36000, BAILLEUR_DEMO),
    logement(3, 'Mini-cité Les Manguiers', 'SOA', 'MINI_CITE', 15000, null, BAILLEUR_DEMO),
    logement(4, 'Appartement 2 chambres Bonamoussadi', 'DOUALA', 'APPARTEMENT', 60000, 120000, BAILLEUR_DEMO, { statut: 'LOUEE', placesRestantes: 0 }),
    logement(5, 'Chambre Foto, vue sur le campus', 'DSCHANG', 'CHAMBRE', 12000, 24000, AUTRE_BAILLEUR),
    logement(6, 'Studio Molyko', 'BUEA', 'STUDIO', 30000, 60000, AUTRE_BAILLEUR),
    logement(7, 'Studio Bonamoussadi', 'DOUALA', 'STUDIO', 40000, 80000, AUTRE_BAILLEUR, { verifie: true }),
  ]
  const [l1, l2, , l4] = logements.map((l) => l.detail)
  const e: Etat = {
    logements,
    compteBailleur: null,
    dossiersBailleurs: [
      {
        id: AUTRE_BAILLEUR,
        nomComplet: 'Jeanne Mballa',
        typePiece: 'CNI',
        numeroPiece: '998877665',
        adresse: 'Bonapriso, Douala',
        statut: 'VALIDE',
        numeroRetraitMasque: '69•••••34',
        pieces: [],
        soumisLe: '2026-11-20T08:15:00Z',
      },
      {
        id: '6c1f6a2e-0000-4000-8000-00000000b003',
        nomComplet: 'Samuel Tchoua',
        typePiece: 'CNI',
        numeroPiece: '112233445',
        adresse: 'Bastos, Yaoundé',
        statut: 'EN_ATTENTE',
        numeroRetraitMasque: '69•••••12',
        pieces: [
          { id: 'a1b2c3d4-0000-4000-8000-000000000001', nature: 'IDENTITE', typeMime: 'image/jpeg', deposeeLe: maintenant() },
          { id: 'a1b2c3d4-0000-4000-8000-000000000002', nature: 'PROPRIETE_OU_MANDAT', typeMime: 'application/pdf', deposeeLe: maintenant() },
        ],
        soumisLe: '2026-12-02T08:15:00Z',
      },
    ],
    bailleursSuspendus: new Set(),
    profil: { id: 'e-demo', nomComplet: 'Aïcha Ndongo', statutInscription: 'VISITEUR', campus: 'YAOUNDE_1' },
    favoris: new Set(),
    visites: [
      { id: 'v-1', logementId: l1.id, titreLogement: l1.titre, date: jour(2), creneau: 'H09_11', statut: 'EN_ATTENTE' },
      { id: 'v-2', logementId: l2.id, titreLogement: l2.titre, date: jour(3), creneau: 'H14_16', statut: 'CONFIRMEE' },
    ],
    dossiers: [
      {
        id: 'd-1',
        logementId: l1.id,
        titreLogement: l1.titre,
        statut: 'DEPOSE',
        etape: 2,
        deposeLe: '2026-12-03T09:00:00Z',
        dateEntreeSouhaitee: jour(20),
        nomEtudiant: 'Paul Essomba',
        contactEtudiant: '677000111',
        message: 'Étudiant en master, je cherche un logement calme.',
      },
      {
        id: 'd-2',
        logementId: l2.id,
        titreLogement: l2.titre,
        statut: 'ACCEPTE',
        etape: 3,
        deposeLe: '2026-12-02T10:00:00Z',
        dateEntreeSouhaitee: jour(10),
        nomEtudiant: 'Aïcha Ndongo',
        contactEtudiant: '691222333',
        message: null,
      },
    ],
    reservations: [],
    baux: [
      {
        id: 'bail-1',
        logementId: l4.id,
        titreLogement: l4.titre,
        loyerMensuelFcfa: l4.loyerMensuelFcfa,
        loyerAnnuelFcfa: l4.loyerAnnuelFcfa,
        cautionFcfa: 120000,
        penaliteRetardFcfa: 2000,
        dureeMois: 12,
        dateDebut: '2026-11-01',
        statut: 'ACTIF',
        signeEtudiantLe: '2026-10-28T10:00:00Z',
        signeBailleurLe: '2026-10-28T11:00:00Z',
      },
    ],
    etatsDesLieux: [],
    paiements: [],
    clesPaiement: new Map(),
    echeances: new Map([
      [
        'bail-1',
        [
          { mois: '2026-11', dateEcheance: '2026-11-05', montantFcfa: 60000, penaliteFcfa: 0, statut: 'PAYE', quittanceNumero: 'Q-2026-000101' },
          { mois: '2026-12', dateEcheance: '2026-12-05', montantFcfa: 60000, penaliteFcfa: 0, statut: 'A_PAYER' },
          { mois: '2027-01', dateEcheance: '2027-01-05', montantFcfa: 60000, penaliteFcfa: 0, statut: 'A_PAYER' },
        ],
      ],
    ]),
    solde: 185000,
    liquidites: 1250000,
    mouvements: [
      { id: 'm-1', sens: 'CREDIT', nature: 'CAUTION', montantFcfa: 120000, logementId: l4.id, reference: 'Q-2026-000100', le: '2026-10-28T12:00:00Z' },
      { id: 'm-2', sens: 'CREDIT', nature: 'LOYER', montantFcfa: 60000, logementId: l4.id, reference: 'Q-2026-000101', le: '2026-11-04T09:00:00Z' },
      { id: 'm-3', sens: 'CREDIT', nature: 'LOYER', montantFcfa: 5000, logementId: l1.id, reference: 'Q-2026-000102', le: '2026-11-20T09:00:00Z' },
    ],
    retraits: [],
    clesRetrait: new Map(),
    transactions: [
      { id: 't-1', nature: 'INSCRIPTION', montantFcfa: 500, referenceOperateur: 'MTN-0001', operateur: 'MTN', statut: 'CONFIRME', le: '2026-12-02T08:00:00Z' },
      { id: 't-2', nature: 'CAUTION', montantFcfa: 120000, referenceOperateur: 'OM-0002', operateur: 'ORANGE', logementId: l4.id, bailleurId: BAILLEUR_DEMO, statut: 'CONFIRME', le: '2026-10-28T12:00:00Z' },
      { id: 't-3', nature: 'LOYER', montantFcfa: 60000, referenceOperateur: 'MTN-0003', operateur: 'MTN', logementId: l4.id, bailleurId: BAILLEUR_DEMO, statut: 'CONFIRME', le: '2026-11-04T09:00:00Z' },
      { id: 't-4', nature: 'LOYER', montantFcfa: 60000, referenceOperateur: null, operateur: 'ORANGE', logementId: l4.id, bailleurId: BAILLEUR_DEMO, statut: 'ECHEC', le: '2026-11-03T09:00:00Z' },
    ],
    incidents: [
      {
        id: 'i-1',
        bailId: 'bail-1',
        logementId: l4.id,
        type: 'PLOMBERIE',
        description: 'Fuite sous l’évier de la cuisine.',
        statut: 'RECU',
        avecPhoto: true,
        dateSignalement: '2026-12-05T07:30:00Z',
        historique: [{ statut: 'RECU', date: '2026-12-05T07:30:00Z' }],
      },
      {
        id: 'i-2',
        bailId: 'bail-1',
        logementId: l4.id,
        type: 'ELECTRICITE',
        description: 'Prise de la chambre hors service.',
        statut: 'PLANIFIE',
        avecPhoto: false,
        reponseBailleur: 'Électricien prévu demain matin.',
        dateIntervention: '2026-12-08T08:00:00Z',
        dateSignalement: '2026-12-04T18:00:00Z',
        historique: [{ statut: 'RECU', date: '2026-12-04T18:00:00Z' }, { statut: 'PLANIFIE', date: '2026-12-05T09:00:00Z', commentaire: 'Électricien prévu demain matin.' }],
      },
    ],
    alertes: [],
    emailsComptes: new Set(['deja@exemple.cm']),
    avis: [
      { avis: { id: 'avis-1', note: 4, commentaire: 'Studio propre et calme, bailleur réactif.', statut: 'VISIBLE', creeLe: '2026-11-20T10:00:00Z' }, logementId: l1.id, bailleurId: BAILLEUR_DEMO, auteur: 'AUTRE' },
      { avis: { id: 'avis-2', note: 1, commentaire: 'Le bailleur est un voleur.', statut: 'SIGNALE', creeLe: '2026-11-28T10:00:00Z' }, logementId: logements[5].detail.id, bailleurId: AUTRE_BAILLEUR, auteur: 'AUTRE', motifSignalement: 'Propos insultants', signaleLe: '2026-11-29T08:00:00Z' },
    ],
    signalees: [
      {
        logementId: logements[6].detail.id,
        titre: logements[6].detail.titre,
        bailleurId: AUTRE_BAILLEUR,
        nomBailleur: 'Jeanne Mballa',
        motif: 'Photos ne correspondant pas au logement visité.',
        nombreSignalements: 2,
        signaleeLe: '2026-12-05T15:00:00Z',
      },
    ],
    otps: new Map(),
    compteur: 0,
  }
  return e
}

export function reinitialiserBouchons() {
  etat = etatInitial()
}

/** Délai simulé de chaque réponse (0 dans les tests). */
export function definirDelaiBouchons(ms: number) {
  delaiMs = ms
}

reinitialiserBouchons()

// ---------- aides ----------

const ok = (corps?: unknown, statut = 200): ReponseBrute => ({ statut, corps: corps === undefined ? undefined : structuredClone(corps) })
const probleme = (statut: number, detail: string, extra: Record<string, unknown> = {}): ReponseBrute => ({ statut, corps: { status: statut, detail, ...extra } })
const invalide = (champs: Record<string, string>) => probleme(400, 'Certains champs sont invalides.', { champs })

function roles(entetes: Record<string, string>): string[] {
  const jeton = entetes.Authorization?.replace('Bearer ', '') ?? ''
  return jeton.startsWith('bouchon:') ? jeton.slice('bouchon:'.length).split(',') : []
}

function lireChamp(corps: unknown, cle: string): unknown {
  if (corps instanceof FormData) return corps.get(cle)
  return (corps as Record<string, unknown> | undefined)?.[cle]
}

function resume(d: LogementDetail): ResumeAnnonce {
  const { id, titre, type, campus, distanceMinutes, loyerMensuelFcfa, loyerAnnuelFcfa, statut, verifie, visiteDisponible, placesRestantes, vignette } = d
  return { id, titre, type, campus, distanceMinutes, loyerMensuelFcfa, loyerAnnuelFcfa, statut, verifie, visiteDisponible, placesRestantes, vignette }
}

/** Champs publics d'EF-01 seulement : ni adresse, ni caution, ni équipements, ni bailleur. */
function cartePublique(d: LogementDetail): CartePublique {
  return {
    logementId: d.id,
    titre: d.titre,
    type: d.type,
    campus: d.campus,
    distanceMinutes: d.distanceMinutes,
    loyerMensuelFcfa: d.loyerMensuelFcfa,
    loyerAnnuelFcfa: d.loyerAnnuelFcfa,
    verifie: d.verifie,
    visiteDisponible: d.visiteDisponible ?? false,
    placesRestantes: d.placesRestantes,
  }
}

function trouverLogement(logementId: string) {
  return etat.logements.find((l) => l.detail.id === logementId)
}

function auCatalogue(l: LogementStocke) {
  return l.detail.statut === 'PUBLIEE' && !etat.bailleursSuspendus.has(l.bailleurId) && l.detail.photos.length > 0
}

function crediterBailleur(bailleurId: string, nature: Mouvement['nature'], montant: number, logementId: string, reference: string) {
  if (bailleurId !== BAILLEUR_DEMO) return
  etat.solde += montant
  etat.mouvements.unshift({ id: id(0xb8), sens: 'CREDIT', nature, montantFcfa: montant, logementId, reference, le: maintenant() })
}

/** Rappel de l'« opérateur » : seul moment où un paiement change de statut (RG-09). */
function traiterRappel(stocke: PaiementStocke) {
  const p = stocke.paiement
  if (p.statut !== 'EN_ATTENTE' || stocke.numero.endsWith('98')) return
  p.traiteLe = maintenant()
  const bailleurId = p.logementId ? trouverLogement(p.logementId)?.bailleurId : undefined
  etat.transactions.unshift({
    id: id(0x7a),
    nature: p.type,
    montantFcfa: p.montantFcfa,
    referenceOperateur: null,
    operateur: p.operateur,
    logementId: p.logementId,
    bailleurId,
    statut: 'ECHEC',
    le: p.traiteLe,
  })
  if (stocke.numero.endsWith('99')) {
    // Paiement en échec : rien n'est réservé, débloqué, crédité ni reçu.
    p.statut = 'ECHEC'
    p.motifEchec = 'Le paiement a été refusé par l’opérateur. Aucun montant n’a été encaissé.'
    return
  }
  p.statut = 'CONFIRME'
  p.referenceOperateur = `${p.operateur}-${etat.compteur.toString().padStart(6, '0')}`
  p.quittanceNumero = `Q-2026-${(200 + etat.compteur).toString().padStart(6, '0')}`
  etat.transactions[0].statut = 'CONFIRME'
  etat.transactions[0].referenceOperateur = p.referenceOperateur
  etat.liquidites += p.montantFcfa
  if (p.type === 'INSCRIPTION') {
    etat.profil.statutInscription = 'INSCRIT'
    etat.profil.recuNumero = p.quittanceNumero
    etat.profil.inscritLe = p.traiteLe
  } else if (p.type === 'CAUTION' && p.logementId) {
    const reservation = etat.reservations.find((r) => r.logementId === p.logementId && r.statut === 'EN_ATTENTE_PAIEMENT')
    if (reservation) reservation.statut = 'CONFIRMEE'
    const l = trouverLogement(p.logementId)
    if (l) {
      l.detail.statut = 'RESERVEE'
      crediterBailleur(l.bailleurId, 'CAUTION', p.montantFcfa, l.detail.id, p.quittanceNumero)
    }
  } else if (p.type === 'LOYER' && p.bailId) {
    const echeances = etat.echeances.get(p.bailId) ?? []
    for (const mois of p.moisCouverts ?? []) {
      const e = echeances.find((x) => x.mois === mois)
      if (e) Object.assign(e, { statut: 'PAYE', quittanceNumero: p.quittanceNumero })
    }
    const bail = etat.baux.find((b) => b.id === p.bailId)
    const l = bail && trouverLogement(bail.logementId)
    if (l) crediterBailleur(l.bailleurId, 'LOYER', p.montantFcfa, l.detail.id, p.quittanceNumero)
  }
}

// ---------- routes ----------

type Gestionnaire = (p: { params: string[]; corps: unknown; requete: URLSearchParams; entetes: Record<string, string> }) => ReponseBrute

const routes: [string, RegExp, Gestionnaire][] = [
  // utilisateur-service
  [
    'POST',
    /^\/api\/comptes\/bailleurs$/,
    ({ corps }) => {
      if (etat.compteBailleur) return probleme(409, 'Un compte bailleur existe déjà pour cet utilisateur.')
      return enregistrerCompteBailleur(corps, 201)
    },
  ],
  ['GET', /^\/api\/comptes\/bailleurs\/moi$/, () => (etat.compteBailleur ? ok(etat.compteBailleur) : probleme(404, 'Aucun compte bailleur.'))],
  [
    'PUT',
    /^\/api\/comptes\/bailleurs\/moi$/,
    ({ corps }) => {
      if (etat.compteBailleur?.statut !== 'CORRECTION_DEMANDEE') return probleme(409, 'Nouvelle soumission possible seulement après une demande de correction.')
      return enregistrerCompteBailleur(corps, 200)
    },
  ],
  [
    'GET',
    /^\/api\/comptes\/bailleurs$/,
    ({ requete }) => {
      const statut = requete.get('statut')
      const contenu = etat.dossiersBailleurs.filter((d) => !statut || d.statut === statut)
      return ok({ contenu, page: 0, taille: 20, total: contenu.length })
    },
  ],
  ['GET', /^\/api\/comptes\/bailleurs\/([^/]+)$/, ({ params }) => {
    const d = etat.dossiersBailleurs.find((x) => x.id === params[0])
    return d ? ok(d) : probleme(404, 'Dossier introuvable.')
  }],
  ['GET', /^\/api\/comptes\/bailleurs\/([^/]+)\/pieces\/([^/]+)\/url$/, () => ok({ url: PHOTO_EXEMPLE, expireLe: new Date(Date.now() + 300000).toISOString() })],
  ['POST', /^\/api\/comptes\/bailleurs\/([^/]+)\/decision$/, ({ params, corps }) => {
    const d = etat.dossiersBailleurs.find((x) => x.id === params[0])
    if (!d) return probleme(404, 'Dossier introuvable.')
    if (d.statut !== 'EN_ATTENTE') return probleme(409, 'Ce dossier a déjà été traité.')
    const decision = lireChamp(corps, 'decision') as string
    const motif = (lireChamp(corps, 'motif') as string | undefined)?.trim()
    if (decision !== 'VALIDER' && !motif) return invalide({ motif: 'Le motif est obligatoire.' })
    d.statut = decision === 'VALIDER' ? 'VALIDE' : decision === 'REFUSER' ? 'REFUSE' : 'CORRECTION_DEMANDEE'
    const compte: CompteBailleur = { id: d.id, nomComplet: d.nomComplet, statut: d.statut, motifDecision: motif ?? null, numeroRetraitMasque: d.numeroRetraitMasque, operateurRetrait: 'MTN', soumisLe: d.soumisLe, decideLe: maintenant() }
    if (etat.compteBailleur?.id === d.id) Object.assign(etat.compteBailleur, compte)
    return ok(compte)
  }],
  ['POST', /^\/api\/comptes\/bailleurs\/([^/]+)\/suspension$/, ({ params }) => {
    const d = etat.dossiersBailleurs.find((x) => x.id === params[0])
    if (!d) return probleme(404, 'Bailleur introuvable.')
    if (d.statut !== 'VALIDE') return probleme(409, 'Seul un bailleur validé peut être suspendu.')
    d.statut = 'SUSPENDU'
    etat.bailleursSuspendus.add(d.id)
    return ok({ id: d.id, nomComplet: d.nomComplet, statut: d.statut, numeroRetraitMasque: d.numeroRetraitMasque, operateurRetrait: 'MTN', soumisLe: d.soumisLe, decideLe: maintenant() })
  }],
  ['GET', /^\/api\/comptes\/etudiants\/moi$/, () => ok(etat.profil)],
  ['POST', /^\/api\/comptes\/otp$/, () => {
    const otpId = id(0x07)
    etat.otps.set(otpId, 3)
    return ok({ otpId, expireLe: new Date(Date.now() + 600000).toISOString(), canaux: ['SMS', 'EMAIL'] }, 202)
  }],

  // logement-service
  ['POST', /^\/api\/logements$/, ({ corps }) => {
    if (etat.compteBailleur?.statut !== 'VALIDE') return probleme(403, 'Votre compte doit être validé avant de publier (RG-03).')
    const c = corps as Record<string, unknown>
    const champs: Record<string, string> = {}
    if (!c.titre || String(c.titre).length < 3) champs.titre = 'Le titre doit compter au moins 3 caractères.'
    if (!Number.isInteger(c.loyerMensuelFcfa) || (c.loyerMensuelFcfa as number) < 1000) champs.loyerMensuelFcfa = 'Le loyer mensuel est d’au moins 1 000 FCFA.'
    if (Object.keys(champs).length) return invalide(champs)
    const n = etat.logements.length + 1
    const nouveau = logement(n, String(c.titre), c.campus as LogementDetail['campus'], c.type as LogementDetail['type'], c.loyerMensuelFcfa as number, (c.cautionFcfa as number | undefined) ?? null, BAILLEUR_DEMO, {
      adresse: String(c.adresse),
      distanceMinutes: Number(c.distanceMinutes),
      nombrePieces: Number(c.nombrePieces ?? 1),
      placesRestantes: Number(c.placesTotal ?? 1),
      visiteDisponible: Boolean(c.visiteDisponible ?? true),
      equipements: (c.equipements as LogementDetail['equipements']) ?? [],
      photos: [],
      vignette: null,
    })
    nouveau.detail.id = id(0x3f)
    etat.logements.push(nouveau)
    return ok(nouveau.detail, 201)
  }],
  ['GET', /^\/api\/logements\/miens$/, ({ requete }) => {
    const statut = requete.get('statut')
    return ok(etat.logements.filter((l) => l.bailleurId === BAILLEUR_DEMO && (!statut || l.detail.statut === statut)).map((l) => resume(l.detail)))
  }],
  ['POST', /^\/api\/logements\/loyers$/, ({ corps }) => {
    const { loyers } = corps as { loyers: { logementId: string; loyerMensuelFcfa: number }[] }
    if (!loyers?.length || loyers.some((l) => !Number.isInteger(l.loyerMensuelFcfa) || l.loyerMensuelFcfa < 1000)) {
      return invalide({ loyers: 'Chaque loyer mensuel est d’au moins 1 000 FCFA.' })
    }
    const cibles = loyers.map((l) => trouverLogement(l.logementId))
    if (cibles.some((l) => !l || l.bailleurId !== BAILLEUR_DEMO)) return probleme(404, 'Logement introuvable.')
    return ok(cibles.map((l, i) => {
      l!.detail.loyerMensuelFcfa = loyers[i].loyerMensuelFcfa
      l!.detail.loyerAnnuelFcfa = loyers[i].loyerMensuelFcfa * 12
      return resume(l!.detail)
    }))
  }],
  ['POST', /^\/api\/logements\/([^/]+)\/duplication$/, ({ params }) => {
    if (etat.compteBailleur?.statut !== 'VALIDE') return probleme(403, 'Votre compte doit être validé avant de publier (RG-03).')
    const modele = trouverLogement(params[0])
    if (!modele || modele.bailleurId !== BAILLEUR_DEMO) return probleme(404, 'Logement introuvable.')
    const copie = { ...modele, detail: { ...modele.detail, id: id(0x40), titre: `${modele.detail.titre} (copie)`, statut: 'PUBLIEE' as const, photos: [], vignette: null, placesRestantes: modele.detail.placesRestantes } }
    etat.logements.push(copie)
    return ok(copie.detail, 201)
  }],
  // utilisateur-service : création de compte (C01)
  ['POST', /^\/api\/comptes\/inscription$/, ({ corps }) => {
    const d = corps as { profil?: string; nomComplet?: string; email?: string; telephoneInscription?: string; motDePasse?: string }
    const champs: Record<string, string> = {}
    if (d.profil !== 'ETUDIANT' && d.profil !== 'BAILLEUR') champs.profil = 'Profil inconnu.'
    if (!d.nomComplet || d.nomComplet.trim().length < 3) champs.nomComplet = 'Le nom complet est obligatoire.'
    if (!d.email || !/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(d.email)) champs.email = 'Adresse e-mail invalide.'
    if (!d.telephoneInscription || !/^(\+?237)?6\d{8}$/.test(d.telephoneInscription.replace(/\s/g, ''))) champs.telephoneInscription = 'Numéro camerounais attendu (6XXXXXXXX).'
    if (!d.motDePasse || d.motDePasse.length < 10 || d.motDePasse.toLowerCase() === d.email?.toLowerCase()) champs.motDePasse = 'Le mot de passe compte au moins 10 caractères.'
    if (Object.keys(champs).length) return invalide(champs)
    const email = d.email!.trim().toLowerCase()
    if (etat.emailsComptes.has(email)) return probleme(409, 'Un compte existe déjà avec cet e-mail.')
    etat.emailsComptes.add(email)
    return ok({ utilisateurId: id(0xc1), profil: d.profil }, 201)
  }],
  // notification-service : alertes (EF-24)
  ['GET', /^\/api\/notifications\/alertes$/, () => ok(etat.alertes)],
  ['POST', /^\/api\/notifications\/alertes$/, ({ corps }) => {
    const d = corps as { campus?: string; type?: Alerte['type']; loyerMaxFcfa?: number }
    if (!d.campus && !d.type && d.loyerMaxFcfa === undefined) return probleme(400, 'Une alerte précise au moins un campus, un type ou un loyer maximal.')
    if (d.loyerMaxFcfa !== undefined && (!Number.isInteger(d.loyerMaxFcfa) || d.loyerMaxFcfa < 1000)) return invalide({ loyerMaxFcfa: 'Le loyer maximal est d’au moins 1 000 FCFA.' })
    if (etat.alertes.length >= 5) return probleme(409, 'Vous avez déjà 5 alertes. Supprimez-en une pour en créer une autre.')
    const alerte: Alerte = { id: id(0xa2), campus: d.campus ?? null, type: d.type ?? null, loyerMaxFcfa: d.loyerMaxFcfa ?? null, creeLe: maintenant() }
    etat.alertes.push(alerte)
    return ok(alerte, 201)
  }],
  ['DELETE', /^\/api\/notifications\/alertes\/([^/]+)$/, ({ params }) => {
    const avant = etat.alertes.length
    etat.alertes = etat.alertes.filter((a) => a.id !== params[0])
    return etat.alertes.length < avant ? ok(undefined, 204) : probleme(404, 'Alerte introuvable.')
  }],
  ['GET', /^\/api\/logements\/avis\/signales$/, () =>
    ok(etat.avis.filter((a) => a.avis.statut === 'SIGNALE').map((a) => ({
      id: a.avis.id, logementId: a.logementId, titreLogement: trouverLogement(a.logementId)?.detail.titre ?? '',
      note: a.avis.note, commentaire: a.avis.commentaire, motifSignalement: a.motifSignalement ?? '', signaleLe: a.signaleLe ?? a.avis.creeLe,
    })))],
  ['POST', /^\/api\/logements\/avis\/([^/]+)\/moderation$/, ({ params, corps }) => {
    const a = etat.avis.find((x) => x.avis.id === params[0])
    if (!a) return probleme(404, 'Avis introuvable.')
    if (a.avis.statut !== 'SIGNALE') return probleme(409, 'Seul un avis signalé peut être modéré.')
    a.avis.statut = (corps as { decision: string }).decision === 'MASQUER' ? 'MASQUE' : 'VISIBLE'
    return ok(a.avis)
  }],
  ['POST', /^\/api\/logements\/avis\/([^/]+)\/signalement$/, ({ params, corps }) => {
    const a = etat.avis.find((x) => x.avis.id === params[0])
    if (!a) return probleme(404, 'Avis introuvable.')
    if (a.avis.statut === 'MASQUE') return probleme(409, 'Cet avis est déjà masqué.')
    Object.assign(a, { motifSignalement: (corps as { motif: string }).motif, signaleLe: maintenant() })
    a.avis.statut = 'SIGNALE'
    return ok(undefined, 204)
  }],
  ['GET', /^\/api\/logements\/([^/]+)\/avis$/, ({ params }) => {
    const l = trouverLogement(params[0])
    if (!l) return probleme(404, 'Logement introuvable.')
    const affiches = (filtre: (a: AvisStocke) => boolean) => etat.avis.filter((a) => a.avis.statut !== 'MASQUE' && filtre(a))
    const moyenne = (liste: AvisStocke[]) => (liste.length ? Math.round((liste.reduce((s, a) => s + a.avis.note, 0) * 10) / liste.length) / 10 : null)
    const duLogement = affiches((a) => a.logementId === l.detail.id)
    const duBailleur = affiches((a) => a.bailleurId === l.bailleurId)
    return ok({
      avis: [...duLogement].sort((x, y) => y.avis.creeLe.localeCompare(x.avis.creeLe)).map((a) => a.avis),
      noteMoyenneLogement: moyenne(duLogement), nombreAvisLogement: duLogement.length,
      noteMoyenneBailleur: moyenne(duBailleur), nombreAvisBailleur: duBailleur.length,
    })
  }],
  ['POST', /^\/api\/logements\/([^/]+)\/avis$/, ({ params, corps }) => {
    const l = trouverLogement(params[0])
    if (!l) return probleme(404, 'Logement introuvable.')
    // RG-17 : l'étudiant de démonstration a un bail avec BAILLEUR_DEMO seulement.
    if (l.bailleurId !== BAILLEUR_DEMO) return probleme(403, 'Seul un locataire ayant un bail avec ce bailleur peut donner son avis (RG-17).')
    if (etat.avis.some((a) => a.logementId === l.detail.id && a.auteur === 'DEMO')) return probleme(409, 'Vous avez déjà donné votre avis sur ce logement.')
    const { note, commentaire } = corps as { note: number; commentaire: string }
    if (!Number.isInteger(note) || note < 1 || note > 5) return invalide({ note: 'La note va de 1 à 5.' })
    const texte = String(commentaire ?? '').trim()
    if (!texte || texte.length > 500) return invalide({ commentaire: 'Le commentaire compte de 1 à 500 caractères.' })
    if (/(?:\d[\s.-]?){8,}/.test(texte)) return probleme(400, 'Un avis ne peut pas contenir de numéro de téléphone.')
    const nouvel: Avis = { id: id(0xa1), note, commentaire: texte, statut: 'VISIBLE', creeLe: maintenant() }
    etat.avis.push({ avis: nouvel, logementId: l.detail.id, bailleurId: l.bailleurId, auteur: 'DEMO' })
    return ok(nouvel, 201)
  }],
  ['GET', /^\/api\/logements\/signalees$/, () => ok(etat.signalees)],
  ['GET', /^\/api\/logements\/stats$/, () => {
    const actifs = etat.logements.filter((l) => l.detail.statut !== 'ARCHIVEE')
    const occupes = actifs.filter((l) => l.detail.statut === 'LOUEE' || l.detail.statut === 'RESERVEE').length
    const parCampus = new Map<string, number[]>()
    for (const l of actifs) parCampus.set(l.detail.campus, [...(parCampus.get(l.detail.campus) ?? []), l.detail.loyerMensuelFcfa])
    return ok({
      tauxOccupationPourcent: actifs.length ? Math.round((occupes * 100) / actifs.length) : 0,
      loyersMoyensParCampus: [...parCampus].map(([campus, loyers]) => ({ campus, loyerMoyenFcfa: Math.round(loyers.reduce((a, b) => a + b, 0) / loyers.length) })),
    })
  }],
  ['GET', /^\/api\/logements\/([^/]+)$/, ({ params, entetes }) => {
    const r = roles(entetes)
    if (!r.includes('ETUDIANT_INSCRIT') && !r.includes('BAILLEUR')) return probleme(403, 'Inscrivez-vous (500 FCFA) pour voir la fiche complète.')
    const l = trouverLogement(params[0])
    return l ? ok(l.detail) : probleme(404, 'Logement introuvable.')
  }],
  ['POST', /^\/api\/logements\/([^/]+)\/archivage$/, ({ params }) => {
    const l = trouverLogement(params[0])
    if (!l) return probleme(404, 'Logement introuvable.')
    if (l.detail.statut === 'RESERVEE' || l.detail.statut === 'LOUEE') return probleme(409, 'Une annonce réservée ou louée ne peut pas être archivée.')
    l.detail.statut = 'ARCHIVEE'
    return ok(resume(l.detail))
  }],
  ['POST', /^\/api\/logements\/([^/]+)\/suspension$/, ({ params }) => {
    const l = trouverLogement(params[0])
    if (!l) return probleme(404, 'Logement introuvable.')
    l.detail.statut = 'SUSPENDUE'
    etat.signalees = etat.signalees.filter((s) => s.logementId !== l.detail.id)
    return ok(resume(l.detail))
  }],
  ['POST', /^\/api\/logements\/([^/]+)\/photos$/, ({ params, corps }) => {
    const l = trouverLogement(params[0])
    if (!l) return probleme(404, 'Logement introuvable.')
    if (l.detail.photos.length >= 6) return probleme(409, 'Six photos au maximum.')
    const fichier = lireChamp(corps, 'fichier')
    if (!(fichier instanceof Blob) || !fichier.type.startsWith('image/')) return probleme(415, 'Seules les images sont acceptées.')
    const photo: Photo = { id: id(0x9f), ordre: l.detail.photos.length + 1, url: PHOTO_EXEMPLE, urlVignette: PHOTO_EXEMPLE }
    l.detail.photos.push(photo)
    l.detail.vignette ??= PHOTO_EXEMPLE
    return ok(photo, 201)
  }],
  ['GET', /^\/api\/favoris$/, () => ok(etat.logements.filter((l) => etat.favoris.has(l.detail.id)).map((l) => resume(l.detail)))],
  ['PUT', /^\/api\/favoris\/([^/]+)$/, ({ params }) => (etat.favoris.add(params[0]), ok(undefined, 204))],
  ['DELETE', /^\/api\/favoris\/([^/]+)$/, ({ params }) => (etat.favoris.delete(params[0]), ok(undefined, 204))],

  // recherche-service
  ['GET', /^\/api\/catalogue\/campus$/, () => {
    const codes = ['YAOUNDE_1', 'DOUALA', 'DSCHANG', 'BUEA', 'SOA'] as const
    const libelles = { YAOUNDE_1: 'Yaoundé I Ngoa-Ekellé', DOUALA: 'Douala', DSCHANG: 'Dschang', BUEA: 'Buéa', SOA: 'Soa' }
    return ok(codes.map((code) => ({ code, libelle: libelles[code], nombreAnnonces: etat.logements.filter((l) => auCatalogue(l) && l.detail.campus === code).length })))
  }],
  ['GET', /^\/api\/catalogue\/logements$/, ({ requete }) => {
    const campus = requete.get('campus')
    const type = requete.get('type')
    const budget = requete.get('budgetMax') ? Number(requete.get('budgetMax')) : null
    const annuel = requete.get('periode') === 'ANNEE'
    const distance = requete.get('distanceMax') ? Number(requete.get('distanceMax')) : null
    const disponible = requete.get('disponible') === 'true'
    const tri = requete.get('tri') ?? 'PERTINENCE'
    const page = Number(requete.get('page') ?? 0)
    const taille = Number(requete.get('taille') ?? 20)
    let elements = etat.logements
      .filter(auCatalogue)
      .map((l) => l.detail)
      .filter((d) => (!campus || d.campus === campus) && (!type || d.type === type))
      .filter((d) => budget === null || (annuel ? d.loyerAnnuelFcfa : d.loyerMensuelFcfa) <= budget)
      .filter((d) => (distance === null || d.distanceMinutes <= distance) && (!disponible || d.placesRestantes > 0))
    if (tri === 'PRIX_CROISSANT') elements = [...elements].sort((a, b) => a.loyerMensuelFcfa - b.loyerMensuelFcfa)
    if (tri === 'PRIX_DECROISSANT') elements = [...elements].sort((a, b) => b.loyerMensuelFcfa - a.loyerMensuelFcfa)
    if (tri === 'DISTANCE') elements = [...elements].sort((a, b) => a.distanceMinutes - b.distanceMinutes)
    const conseils = elements.length
      ? []
      : [...(budget !== null ? ['AUGMENTER_BUDGET'] : []), ...(type ? ['CHANGER_TYPE'] : []), ...(distance !== null ? ['ELARGIR_DISTANCE'] : [])]
    return ok({ page, taille, total: elements.length, conseils, elements: elements.slice(page * taille, (page + 1) * taille).map(cartePublique) })
  }],
  ['GET', /^\/api\/catalogue\/inscrits\/logements$/, (p) => {
    const equipements = p.requete.get('equipements')?.split(',').filter(Boolean) ?? []
    const page = routes.find(([, motif]) => motif.source === '^\\/api\\/catalogue\\/logements$')![2](p)
    const corps = page.corps as { elements: CartePublique[]; total: number }
    const elements = corps.elements
      .map((c) => ({ ...c, equipements: trouverLogement(c.logementId)!.detail.equipements, position: null }))
      .filter((c) => equipements.every((e) => (c.equipements as string[]).includes(e)))
    return ok({ ...corps, total: elements.length, conseils: elements.length ? [] : ['RETIRER_EQUIPEMENTS'], elements })
  }],
  ['GET', /^\/api\/catalogue\/logements\/([^/]+)$/, ({ params }) => {
    const l = trouverLogement(params[0])
    return l && auCatalogue(l) ? ok(cartePublique(l.detail)) : probleme(404, 'Logement absent du catalogue.')
  }],

  // bail-service
  ['POST', /^\/api\/visites$/, ({ corps }) => {
    const c = corps as { logementId: string; date: string; creneau: Creneau }
    const l = trouverLogement(c.logementId)
    if (!l) return probleme(404, 'Logement introuvable.')
    if (!c.date || c.date < jour(0)) return invalide({ date: 'Choisissez une date à partir d’aujourd’hui.' })
    const visite: Visite = { id: id(0x71), logementId: l.detail.id, titreLogement: l.detail.titre, date: c.date, creneau: c.creneau, statut: 'EN_ATTENTE' }
    etat.visites.push(visite)
    return ok(visite, 201)
  }],
  ['POST', /^\/api\/dossiers$/, ({ corps }) => {
    const c = corps as { logementId: string; contactEtudiant: string; dateEntreeSouhaitee: string; message?: string }
    const l = trouverLogement(c.logementId)
    if (!l) return probleme(404, 'Logement introuvable.')
    if (!/^(237)?6\d{8}$/.test(c.contactEtudiant ?? '')) return invalide({ contactEtudiant: 'Numéro de téléphone invalide.' })
    const dossier: DossierRecu = { id: id(0xd0), logementId: l.detail.id, titreLogement: l.detail.titre, statut: 'DEPOSE', etape: 2, deposeLe: maintenant(), dateEntreeSouhaitee: c.dateEntreeSouhaitee, nomEtudiant: etat.profil.nomComplet, contactEtudiant: c.contactEtudiant, message: c.message ?? null }
    etat.dossiers.push(dossier)
    const { id: dossierId, logementId, titreLogement, statut, etape, deposeLe, dateEntreeSouhaitee } = dossier
    return ok({ id: dossierId, logementId, titreLogement, statut, etape, deposeLe, dateEntreeSouhaitee }, 201)
  }],
  ['GET', /^\/api\/visites\/recues$/, ({ requete }) => ok(etat.visites.filter((v) => !requete.get('statut') || v.statut === requete.get('statut')))],
  ['POST', /^\/api\/visites\/([^/]+)\/decision$/, ({ params, corps }) => {
    const v = etat.visites.find((x) => x.id === params[0])
    if (!v) return probleme(404, 'Visite introuvable.')
    if (v.statut !== 'EN_ATTENTE' && v.statut !== 'REPORTEE') return probleme(409, 'Cette visite a déjà été traitée.')
    const c = corps as { decision: string; nouvelleDate?: string; nouveauCreneau?: Creneau }
    if (c.decision === 'REPORTER') {
      if (!c.nouvelleDate || !c.nouveauCreneau) return invalide({ nouvelleDate: 'Choisissez une nouvelle date et un créneau.' })
      Object.assign(v, { statut: 'REPORTEE', dateReportee: c.nouvelleDate, creneauReporte: c.nouveauCreneau })
    } else {
      v.statut = c.decision === 'CONFIRMER' ? 'CONFIRMEE' : 'REFUSEE'
    }
    return ok(v)
  }],
  ['GET', /^\/api\/dossiers\/recus$/, ({ requete }) => ok(etat.dossiers.filter((d) => !requete.get('statut') || d.statut === requete.get('statut')))],
  ['POST', /^\/api\/dossiers\/([^/]+)\/decision$/, ({ params, corps }) => {
    const d = etat.dossiers.find((x) => x.id === params[0])
    if (!d) return probleme(404, 'Dossier introuvable.')
    if (d.statut !== 'DEPOSE' && d.statut !== 'PIECES_DEMANDEES') return probleme(409, 'Ce dossier a déjà été traité.')
    const c = corps as { decision: string; motif?: string }
    d.statut = c.decision === 'ACCEPTER' ? 'ACCEPTE' : c.decision === 'REFUSER' ? 'REFUSE' : 'PIECES_DEMANDEES'
    d.etape = c.decision === 'ACCEPTER' ? 3 : 2
    d.motifDecision = c.motif ?? null
    return ok(d)
  }],
  ['POST', /^\/api\/reservations$/, ({ corps }) => {
    const logementId = lireChamp(corps, 'logementId') as string
    const l = trouverLogement(logementId)
    if (!l) return probleme(404, 'Logement introuvable.')
    if (!l.detail.cautionFcfa) return probleme(409, 'Ce logement n’a pas de caution configurée : réservation en ligne impossible (RG-05).')
    if (l.detail.statut !== 'PUBLIEE' || etat.reservations.some((r) => r.logementId === logementId && r.statut === 'CONFIRMEE'))
      return probleme(409, 'Ce logement est déjà réservé ou loué (RG-07).')
    const r: Reservation = { id: id(0x2e), logementId, titreLogement: l.detail.titre, cautionFcfa: l.detail.cautionFcfa, statut: 'EN_ATTENTE_PAIEMENT', creeLe: maintenant() }
    etat.reservations.push(r)
    return ok(r, 201)
  }],
  ['POST', /^\/api\/baux$/, ({ corps }) => {
    const c = corps as { dossierId: string; dureeMois: number; dateDebut: string; penaliteRetardFcfa?: number }
    const d = etat.dossiers.find((x) => x.id === c.dossierId)
    if (!d) return probleme(404, 'Dossier introuvable.')
    if (d.statut !== 'ACCEPTE') return probleme(409, 'Le bail se prépare seulement après acceptation du dossier.')
    const l = trouverLogement(d.logementId)!.detail
    const bail: Bail = {
      id: id(0xba),
      logementId: l.id,
      titreLogement: l.titre,
      loyerMensuelFcfa: l.loyerMensuelFcfa,
      loyerAnnuelFcfa: l.loyerAnnuelFcfa,
      cautionFcfa: l.cautionFcfa ?? 0,
      penaliteRetardFcfa: c.penaliteRetardFcfa ?? 0,
      dureeMois: c.dureeMois,
      dateDebut: c.dateDebut,
      statut: 'BROUILLON',
    }
    d.statut = 'BAIL_PREPARE'
    etat.baux.unshift(bail)
    return ok(bail, 201)
  }],
  ['GET', /^\/api\/baux\/miens$/, () => ok(etat.baux)],
  ['GET', /^\/api\/baux\/([^/]+)\/pdf$/, () => ({ statut: 200, corps: new Blob(['%PDF-1.4 bail de démonstration'], { type: 'application/pdf' }) })],
  ['GET', /^\/api\/baux\/([^/]+)$/, ({ params }) => {
    const b = etat.baux.find((x) => x.id === params[0])
    return b ? ok(b) : probleme(404, 'Bail introuvable.')
  }],
  ['POST', /^\/api\/baux\/([^/]+)\/envoi-signature$/, ({ params }) => {
    const b = etat.baux.find((x) => x.id === params[0])
    if (!b) return probleme(404, 'Bail introuvable.')
    if (b.statut !== 'BROUILLON') return probleme(409, 'Seul un brouillon peut être envoyé en signature.')
    b.statut = 'EN_ATTENTE_SIGNATURES'
    return ok(b)
  }],
  ['POST', /^\/api\/baux\/([^/]+)\/signature$/, ({ params, corps }) => {
    const b = etat.baux.find((x) => x.id === params[0])
    if (!b) return probleme(404, 'Bail introuvable.')
    if (b.statut !== 'EN_ATTENTE_SIGNATURES') return probleme(409, 'Ce bail n’est pas à signer.')
    const { otpId, code } = corps as { otpId: string; code: string }
    const essais = etat.otps.get(otpId)
    if (essais === undefined || essais <= 0) return probleme(422, 'Code expiré ou épuisé. Demandez un nouveau code.')
    if (code !== CODE_OTP_BOUCHON) {
      etat.otps.set(otpId, essais - 1)
      return probleme(422, 'Code incorrect.', { essaisRestants: essais - 1 })
    }
    etat.otps.delete(otpId)
    b.signeBailleurLe = maintenant()
    if (b.signeEtudiantLe) b.statut = 'SIGNE'
    return ok(b)
  }],
  ['POST', /^\/api\/baux\/([^/]+)\/etats-des-lieux$/, ({ params, corps }) => {
    const b = etat.baux.find((x) => x.id === params[0])
    if (!b) return probleme(404, 'Bail introuvable.')
    const edl: EtatDesLieux = {
      id: id(0xed),
      bailId: b.id,
      nature: lireChamp(corps, 'nature') as EtatDesLieux['nature'],
      observations: (lireChamp(corps, 'observations') as string) || null,
      degradationsFcfa: Number(lireChamp(corps, 'degradationsFcfa') ?? 0),
      realiseLe: String(lireChamp(corps, 'realiseLe') ?? maintenant()),
      photos: corps instanceof FormData ? corps.getAll('photos').map(() => PHOTO_EXEMPLE) : [],
    }
    etat.etatsDesLieux.push(edl)
    return ok(edl, 201)
  }],
  ['POST', /^\/api\/baux\/([^/]+)\/fin$/, ({ params, corps }) => {
    const b = etat.baux.find((x) => x.id === params[0])
    if (!b) return probleme(404, 'Bail introuvable.')
    if (!etat.etatsDesLieux.some((e) => e.bailId === b.id && e.nature === 'SORTIE')) return probleme(409, 'Enregistrez d’abord l’état des lieux de sortie.')
    b.statut = 'TERMINE'
    b.dateSortie = (corps as { dateSortie: string }).dateSortie
    return ok(b)
  }],

  // paiement-service
  ['POST', /^\/api\/paiements$/, ({ corps, entetes }) => {
    const cle = entetes['Idempotency-Key']
    if (!cle) return probleme(400, 'En-tête Idempotency-Key obligatoire.')
    const existant = etat.clesPaiement.get(cle)
    if (existant) return ok(etat.paiements.find((p) => p.paiement.id === existant)!.paiement, 200)
    const c = corps as { type: Paiement['type']; operateur: Operateur; numeroPayeur: string; logementId?: string; bailId?: string; periode?: 'MOIS' | 'ANNEE' }
    if (!/^(237)?6\d{8}$/.test(c.numeroPayeur ?? '')) return invalide({ numeroPayeur: 'Numéro Mobile Money invalide.' })
    let montant = 0
    let moisCouverts: string[] | undefined
    if (c.type === 'INSCRIPTION') {
      if (etat.profil.statutInscription === 'INSCRIT') return probleme(409, 'Votre inscription est déjà confirmée.')
      montant = 500
    } else if (c.type === 'CAUTION') {
      const l = c.logementId ? trouverLogement(c.logementId) : undefined
      if (!l?.detail.cautionFcfa) return probleme(409, 'Aucune caution n’est configurée pour ce logement.')
      montant = l.detail.cautionFcfa
    } else {
      const bail = etat.baux.find((b) => b.id === c.bailId)
      if (!bail || (bail.statut !== 'ACTIF' && bail.statut !== 'EN_RETARD')) return probleme(409, 'Le loyer se paie seulement sur un bail actif.')
      const aPayer = (etat.echeances.get(bail.id) ?? []).filter((e) => e.statut !== 'PAYE')
      const nombre = c.periode === 'ANNEE' ? 12 : 1
      montant = bail.loyerMensuelFcfa * nombre
      moisCouverts = aPayer.slice(0, nombre).map((e) => e.mois)
    }
    const paiement: Paiement = {
      id: id(0x9a),
      type: c.type,
      statut: 'EN_ATTENTE',
      montantFcfa: montant,
      operateur: c.operateur,
      numeroPayeurMasque: masquer(c.numeroPayeur),
      logementId: c.logementId ?? null,
      bailId: c.bailId ?? null,
      periode: c.periode ?? null,
      moisCouverts,
      creeLe: maintenant(),
    }
    etat.paiements.push({ paiement, numero: c.numeroPayeur })
    etat.clesPaiement.set(cle, paiement.id)
    return ok(paiement, 202)
  }],
  ['GET', /^\/api\/paiements\/echeances$/, ({ requete }) => {
    const bail = etat.baux.find((b) => b.id === requete.get('bailId'))
    if (!bail) return probleme(404, 'Bail introuvable.')
    const echeances = etat.echeances.get(bail.id) ?? []
    return ok({ bailId: bail.id, loyerMensuelFcfa: bail.loyerMensuelFcfa, loyerAnnuelFcfa: bail.loyerAnnuelFcfa, prochaineEcheance: echeances.find((e) => e.statut !== 'PAYE') ?? null, echeances })
  }],
  ['GET', /^\/api\/paiements\/([^/]+)$/, ({ params }) => {
    const stocke = etat.paiements.find((p) => p.paiement.id === params[0])
    if (!stocke) return probleme(404, 'Paiement introuvable.')
    traiterRappel(stocke)
    return ok(stocke.paiement)
  }],
  ['GET', /^\/api\/soldes\/moi$/, () =>
    ok({ soldeFcfa: etat.solde, numeroRetraitMasque: etat.compteBailleur?.numeroRetraitMasque ?? '67•••••56', operateurRetrait: etat.compteBailleur?.operateurRetrait ?? 'MTN', misAJourLe: maintenant() }),
  ],
  ['GET', /^\/api\/soldes\/moi\/mouvements$/, () => ok({ page: 0, taille: 20, total: etat.mouvements.length, elements: etat.mouvements })],
  ['GET', /^\/api\/soldes\/collecte$/, () => {
    const soldesDus = etat.solde
    return ok({ liquiditesFcfa: etat.liquidites, soldesDusBailleursFcfa: soldesDus, encaissementsNetsFcfa: etat.liquidites - soldesDus, misAJourLe: maintenant() })
  }],
  ['GET', /^\/api\/soldes\/collecte\/transactions$/, ({ requete }) => {
    const elements = etat.transactions.filter((t) => (!requete.get('nature') || t.nature === requete.get('nature')) && (!requete.get('statut') || t.statut === requete.get('statut')))
    return ok({ page: 0, taille: 20, total: elements.length, elements })
  }],
  ['POST', /^\/api\/retraits$/, ({ corps, entetes }) => {
    const cle = entetes['Idempotency-Key']
    if (!cle) return probleme(400, 'En-tête Idempotency-Key obligatoire.')
    const existant = etat.clesRetrait.get(cle)
    if (existant) return ok(etat.retraits.find((r) => r.retrait.id === existant)!.retrait, 200)
    if (etat.compteBailleur?.statut !== 'VALIDE') return probleme(403, 'Votre compte doit être validé pour retirer (RG-10).')
    const montant = (corps as { montantFcfa: number }).montantFcfa
    if (!Number.isInteger(montant) || montant < 1) return invalide({ montantFcfa: 'Montant invalide.' })
    if (montant > etat.solde) return probleme(422, 'Solde insuffisant.', { type: 'https://logecampus.cm/erreurs/solde-insuffisant' })
    if (montant > etat.liquidites) return probleme(422, 'Liquidités du compte de collecte insuffisantes. Réessayez plus tard.', { type: 'https://logecampus.cm/erreurs/liquidites-insuffisantes' })
    etat.solde -= montant
    const retrait: Retrait = { id: id(0x4e), montantFcfa: montant, statut: 'EN_ATTENTE', numeroRetraitMasque: etat.compteBailleur.numeroRetraitMasque, operateur: etat.compteBailleur.operateurRetrait, demandeLe: maintenant() }
    etat.mouvements.unshift({ id: id(0xb8), sens: 'DEBIT', nature: 'RETRAIT', montantFcfa: montant, reference: null, le: retrait.demandeLe })
    etat.retraits.unshift({ retrait })
    etat.clesRetrait.set(cle, retrait.id)
    return ok(retrait, 202)
  }],
  ['GET', /^\/api\/retraits$/, () => ok({ page: 0, taille: 20, total: etat.retraits.length, elements: etat.retraits.map((r) => r.retrait) })],
  ['GET', /^\/api\/retraits\/([^/]+)$/, ({ params }) => {
    const r = etat.retraits.find((x) => x.retrait.id === params[0])
    if (!r) return probleme(404, 'Retrait introuvable.')
    if (r.retrait.statut === 'EN_ATTENTE') {
      Object.assign(r.retrait, { statut: 'CONFIRME', referenceOperateur: `${r.retrait.operateur}-R${etat.compteur}`, traiteLe: maintenant() })
      etat.liquidites -= r.retrait.montantFcfa
    }
    return ok(r.retrait)
  }],

  // maintenance-service
  ['GET', /^\/api\/incidents\/recus$/, ({ requete }) => ok(etat.incidents.filter((i) => !requete.get('statut') || i.statut === requete.get('statut')))],
  ['GET', /^\/api\/incidents\/indicateurs$/, () => ok({ incidentsOuverts: etat.incidents.filter((i) => i.statut !== 'CONFIRME').length, delaiMoyenResolutionMinutes: 1800 })],
  ['POST', /^\/api\/incidents\/([^/]+)\/planification$/, ({ params, corps }) => {
    const i = etat.incidents.find((x) => x.id === params[0])
    if (!i) return probleme(404, 'Incident introuvable.')
    if (i.statut !== 'RECU' && i.statut !== 'ROUVERT') return probleme(409, 'Intervention déjà planifiée ou incident résolu.')
    const c = corps as { reponse?: string; dateIntervention?: string }
    if (!c.reponse || c.reponse.trim().length < 2) return invalide({ reponse: 'La réponse au locataire est obligatoire.' })
    Object.assign(i, { statut: 'PLANIFIE', reponseBailleur: c.reponse, dateIntervention: c.dateIntervention })
    i.historique.push({ statut: 'PLANIFIE', date: maintenant(), commentaire: c.reponse })
    return ok(i)
  }],
  ['POST', /^\/api\/incidents\/([^/]+)\/resolution$/, ({ params, corps }) => {
    const i = etat.incidents.find((x) => x.id === params[0])
    if (!i) return probleme(404, 'Incident introuvable.')
    if (i.statut !== 'PLANIFIE') return probleme(409, 'Planifiez d’abord l’intervention (RG-13).')
    const reponse = (corps as { reponse?: string } | undefined)?.reponse
    Object.assign(i, { statut: 'RESOLU', dateResolution: maintenant() }, reponse ? { reponseBailleur: reponse } : {})
    i.historique.push({ statut: 'RESOLU', date: maintenant(), commentaire: reponse })
    return ok(i)
  }],
]

function enregistrerCompteBailleur(corps: unknown, statut: number): ReponseBrute {
  const champs: Record<string, string> = {}
  const texte = (cle: string) => String(lireChamp(corps, cle) ?? '').trim()
  if (texte('nomComplet').length < 3) champs.nomComplet = 'Le nom complet est obligatoire.'
  if (!/^(237)?6\d{8}$/.test(texte('telephoneRetrait'))) champs.telephoneRetrait = 'Numéro Mobile Money invalide.'
  if (!texte('numeroPiece')) champs.numeroPiece = 'Le numéro de pièce est obligatoire.'
  if (!texte('adresse')) champs.adresse = 'L’adresse est obligatoire.'
  if (!(lireChamp(corps, 'pieceIdentite') instanceof Blob)) champs.pieceIdentite = 'La pièce d’identité est obligatoire.'
  if (!(lireChamp(corps, 'preuvePropriete') instanceof Blob)) champs.preuvePropriete = 'La preuve de propriété ou le mandat est obligatoire.'
  if (Object.keys(champs).length) return invalide(champs)
  // RG-02 : seul le numéro masqué est conservé et renvoyé.
  const compte: CompteBailleur = {
    id: BAILLEUR_DEMO,
    nomComplet: texte('nomComplet'),
    statut: 'EN_ATTENTE',
    motifDecision: null,
    numeroRetraitMasque: masquer(texte('telephoneRetrait')),
    operateurRetrait: texte('operateurRetrait') as Operateur,
    soumisLe: maintenant(),
    decideLe: null,
  }
  etat.compteBailleur = compte
  const dossier: DossierBailleur = {
    id: BAILLEUR_DEMO,
    nomComplet: compte.nomComplet,
    typePiece: texte('typePiece') as DossierBailleur['typePiece'],
    numeroPiece: texte('numeroPiece'),
    adresse: texte('adresse'),
    statut: 'EN_ATTENTE',
    numeroRetraitMasque: compte.numeroRetraitMasque,
    pieces: [
      { id: id(0xa1), nature: 'IDENTITE', typeMime: (lireChamp(corps, 'pieceIdentite') as Blob).type, deposeeLe: compte.soumisLe },
      { id: id(0xa1), nature: 'PROPRIETE_OU_MANDAT', typeMime: (lireChamp(corps, 'preuvePropriete') as Blob).type, deposeeLe: compte.soumisLe },
    ],
    soumisLe: compte.soumisLe,
  }
  etat.dossiersBailleurs = [dossier, ...etat.dossiersBailleurs.filter((d) => d.id !== dossier.id)]
  return ok(compte, statut)
}

export const transportBouchons: Transport = async (methode, url, corps, entetes) => {
  if (delaiMs > 0) await new Promise((resolve) => setTimeout(resolve, delaiMs))
  const adresse = new URL(url, 'http://bouchons.local')
  for (const [verbe, motif, gestionnaire] of routes) {
    const correspondance = verbe === methode ? motif.exec(adresse.pathname) : null
    if (correspondance) {
      // Comme sur le réseau, le corps JSON est sérialisé : le bouchon ne garde aucune référence au client.
      const copie = corps === undefined || corps instanceof FormData ? corps : JSON.parse(JSON.stringify(corps))
      return gestionnaire({ params: correspondance.slice(1), corps: copie, requete: adresse.searchParams, entetes })
    }
  }
  return probleme(404, `Aucun bouchon pour ${methode} ${adresse.pathname}.`)
}

/** Pour les tests : prépare un compte bailleur dans l'état voulu. */
export function bouchonCompteBailleur(statut: CompteBailleur['statut'] | null) {
  etat.compteBailleur = statut
    ? { id: BAILLEUR_DEMO, nomComplet: 'Bailleur Démo', statut, motifDecision: statut === 'CORRECTION_DEMANDEE' ? 'La preuve de propriété est illisible.' : null, numeroRetraitMasque: '67•••••56', operateurRetrait: 'MTN', soumisLe: maintenant(), decideLe: null }
    : null
}

/** Pour les tests : fixe le solde virtuel et les liquidités. */
export function bouchonSolde(soldeFcfa: number, liquiditesFcfa = etat.liquidites) {
  etat.solde = soldeFcfa
  etat.liquidites = liquiditesFcfa
}
