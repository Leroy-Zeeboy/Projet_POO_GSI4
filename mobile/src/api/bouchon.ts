// Bouchon en mémoire des contrats OpenAPI : l'application fonctionne sans backend (S0 à S6).
// Il reproduit les règles visibles côté client :
// - RG-01 : fiche détaillée, favoris, visites, dossiers réservés aux inscrits (403) ;
// - RG-09 : un paiement ne change d'état que par la « réponse de l'opérateur » simulée ;
//   un numéro qui finit par 00 échoue, et un échec ne réserve, ne débloque et ne crédite rien ;
// - Idempotency-Key : une même clé renvoie le même paiement ;
// - RG-05, RG-07 : pas de réservation sans caution, une seule réservation active par logement ;
// - RG-13 : seul un locataire à bail actif signale un incident.
// Code OTP de démonstration : 123456.
// RG-02 : aucune donnée de bailleur, ni téléphone ni identité, dans les réponses.
import type { ClientApi } from './client'
import { ErreurApi } from './erreurs'
import type {
  Alerte,
  Avis,
  Bail,
  Candidature,
  CarteInscrit,
  CartePublique,
  Dossier,
  Echeance,
  Echeancier,
  FiltresCatalogue,
  Incident,
  LogementDetail,
  Notification,
  PageResultats,
  Paiement,
  PreferencesNotifications,
  ProfilEtudiant,
  Quittance,
  Reservation,
  SessionCite,
  Visite,
} from './types'
import { aujourdhuiDouala, ajouterJours } from '../utils/dates'
import { loyerAnnuel } from '../utils/argent'
import { normaliserNumero } from '../utils/validation'

export type OptionsBouchon = {
  inscrit?: boolean
  /** Nombre de lectures « En attente » avant la réponse simulée de l'opérateur. */
  lecturesAvantReponse?: number
  maintenant?: () => Date
}

const MONTANT_INSCRIPTION_FCFA = 500
const CODE_OTP_DEMO = '123456'

function logement(
  id: string,
  titre: string,
  type: LogementDetail['type'],
  campus: string,
  distanceMinutes: number,
  loyerMensuelFcfa: number,
  cautionFcfa: number | null,
  equipements: LogementDetail['equipements'],
  placesRestantes = 1,
): LogementDetail {
  return {
    id,
    titre,
    type,
    campus,
    distanceMinutes,
    loyerMensuelFcfa,
    loyerAnnuelFcfa: loyerAnnuel(loyerMensuelFcfa),
    statut: 'PUBLIEE',
    verifie: true,
    visiteDisponible: true,
    placesRestantes,
    vignette: null,
    adresse: `Quartier ${titre.split(' ').pop()}, rue ${distanceMinutes + 10}`,
    nombrePieces: type === 'APPARTEMENT' ? 3 : 1,
    cautionFcfa,
    reservationEnLigne: cautionFcfa !== null,
    equipements,
    photos: [],
    latitude: null,
    longitude: null,
  }
}

function logementsInitiaux(): LogementDetail[] {
  return [
    logement('a1b2c3d4-0000-4000-8000-000000000001', 'Chambre moderne Bonamoussadi', 'CHAMBRE', 'DOUALA', 8, 25000, 50000, ['EAU_COURANTE', 'DOUCHE_INTERNE', 'GARDIEN']),
    logement('a1b2c3d4-0000-4000-8000-000000000002', 'Studio meublé Ngoa-Ekellé', 'STUDIO', 'YAOUNDE_1', 5, 45000, 90000, ['EAU_INCLUSE', 'ELECTRICITE_PREPAYEE', 'ESPACE_CUISINE', 'SECURITE_24H']),
    logement('a1b2c3d4-0000-4000-8000-000000000003', 'Mini-cité Bonas Melen', 'MINI_CITE', 'YAOUNDE_1', 12, 20000, null, ['FORAGE', 'COMPTEUR_INDIVIDUEL'], 4),
    logement('a1b2c3d4-0000-4000-8000-000000000004', 'Appartement Foto Dschang', 'APPARTEMENT', 'DSCHANG', 15, 60000, 120000, ['EAU_COURANTE', 'PARKING', 'GARDIEN']),
    logement('a1b2c3d4-0000-4000-8000-000000000005', 'Chambre calme Molyko', 'CHAMBRE', 'BUEA', 6, 18000, 36000, ['EAU_COURANTE']),
    logement('a1b2c3d4-0000-4000-8000-000000000006', 'Studio Soa Centre', 'STUDIO', 'SOA', 10, 30000, 60000, ['DOUCHE_INTERNE', 'ESPACE_CUISINE'], 2),
  ]
}

function cartePublique(l: LogementDetail): CartePublique {
  return {
    logementId: l.id,
    titre: l.titre,
    type: l.type,
    campus: l.campus,
    distanceMinutes: l.distanceMinutes,
    loyerMensuelFcfa: l.loyerMensuelFcfa,
    loyerAnnuelFcfa: l.loyerAnnuelFcfa,
    verifie: l.verifie,
    visiteDisponible: l.visiteDisponible ?? false,
    placesRestantes: l.placesRestantes,
  }
}

function masquer(numero: string): string {
  const n = normaliserNumero(numero).replace(/^237/, '')
  return `${n.slice(0, 2)}${'•'.repeat(Math.max(n.length - 4, 0))}${n.slice(-2)}`
}

const interdit = () => new ErreurApi(403, 'Réservé aux étudiants inscrits : payez l’inscription de 500 FCFA.')
const introuvable = () => new ErreurApi(404, 'Élément introuvable.')

export function creerClientBouchon(options: OptionsBouchon = {}): ClientApi & { simulerDecisionIncident(id: string, statut: Incident['statut'], reponse?: string): void; simulerAttribution(candidatureId: string, chambre: string): void } {
  const maintenant = options.maintenant ?? (() => new Date())
  const lecturesAvantReponse = options.lecturesAvantReponse ?? 2
  const horodatage = () => maintenant().toISOString()
  let compteurId = 0
  const nouvelId = () => `b0000000-0000-4000-8000-${String(++compteurId).padStart(12, '0')}`

  const logements = logementsInitiaux()
  const profil: ProfilEtudiant = {
    id: 'e0000000-0000-4000-8000-000000000001',
    nomComplet: 'Aïcha Ndongo',
    campus: 'YAOUNDE_1',
    typeLogementPrefere: null,
    budgetMaxFcfa: null,
    statutInscription: options.inscrit ? 'INSCRIT' : 'VISITEUR',
    recuNumero: options.inscrit ? 'Q-2026-000001' : null,
    inscritLe: options.inscrit ? horodatage() : null,
  }
  const favoris = new Set<string>()
  const paiements = new Map<string, Paiement>()
  const numerosPayeurs = new Map<string, string>()
  const lectures = new Map<string, number>()
  const clesIdempotence = new Map<string, string>()
  const quittances: Quittance[] = []
  let compteurQuittance = options.inscrit ? 1 : 0
  const visites: Visite[] = []
  const dossiers: Dossier[] = []
  const reservations: Reservation[] = []
  const otps = new Map<string, { bailId?: string; essais: number }>()
  const echeanciers = new Map<string, Echeancier>()
  const incidents: Incident[] = []
  const candidatures: Candidature[] = []
  const alertes: Alerte[] = []
  const emailsComptes = new Set(['deja@exemple.cm'])
  // EF-08 : avis connus ; l'auteur reste côté serveur.
  const avis: { avis: Avis; logementId: string; deMoi: boolean }[] = [
    { avis: { id: 'avis-1', note: 4, commentaire: 'Studio propre, bailleur réactif.', statut: 'VISIBLE', creeLe: '2026-11-20T10:00:00Z' }, logementId: 'a1b2c3d4-0000-4000-8000-000000000002', deMoi: false },
  ]

  const aujourdhui = () => aujourdhuiDouala(maintenant())
  const logementBail = logements[1]
  const baux: Bail[] = [
    {
      id: 'c0000000-0000-4000-8000-000000000001',
      logementId: logementBail.id,
      titreLogement: logementBail.titre,
      loyerMensuelFcfa: logementBail.loyerMensuelFcfa,
      loyerAnnuelFcfa: logementBail.loyerAnnuelFcfa,
      cautionFcfa: logementBail.cautionFcfa ?? 0,
      penaliteRetardFcfa: 2000,
      dureeMois: 12,
      dateDebut: ajouterJours(aujourdhui(), 10),
      statut: 'EN_ATTENTE_SIGNATURES',
      signeEtudiantLe: null,
      signeBailleurLe: horodatage(),
      dateSortie: null,
    },
  ]
  if (options.inscrit) {
    dossiers.push({
      id: 'd0000000-0000-4000-8000-000000000001',
      logementId: logementBail.id,
      titreLogement: logementBail.titre,
      statut: 'BAIL_PREPARE',
      etape: 3,
      motifDecision: null,
      dateEntreeSouhaitee: ajouterJours(aujourdhui(), 10),
      deposeLe: horodatage(),
    })
  }

  const sessionCite: SessionCite = {
    id: 'f0000000-0000-4000-8000-000000000001',
    residence: 'Cité universitaire de Ngoa-Ekellé',
    anneeAcademique: '2026-2027',
    chambresDisponibles: 120,
    cautionFcfa: 15000,
    etat: 'OUVERTE',
    criteres: { poidsInscriptionActive: 40, poidsEloignement: 30, poidsSituationSociale: 30, plafondEloignementKm: 500, publiesLe: horodatage() },
    ouverteLe: horodatage(),
    clotureeLe: null,
  }
  const notifications: Notification[] = [
    { id: 'n1', type: 'BAIL', titre: 'Bail à signer', message: 'Votre bail est prêt. Signez-le avec le code reçu.', date: horodatage(), lue: false },
    { id: 'n2', type: 'VISITE', titre: 'Rappel', message: 'Pensez à demander une visite avant de déposer un dossier.', date: horodatage(), lue: true },
  ]
  let preferences: PreferencesNotifications = { preferences: [{ type: 'CITE', canaux: ['PUSH', 'EMAIL'] }] }
  const trouverCandidature = (id: string) => {
    const c = candidatures.find((x) => x.id === id)
    if (!c) throw introuvable()
    return c
  }

  const estInscrit = () => profil.statutInscription === 'INSCRIT'
  const exigerInscrit = () => {
    if (!estInscrit()) throw interdit()
  }
  const trouverLogement = (id: string) => {
    const l = logements.find((x) => x.id === id)
    if (!l) throw introuvable()
    return l
  }
  const trouverBail = (id: string) => {
    const b = baux.find((x) => x.id === id)
    if (!b) throw introuvable()
    return b
  }

  function filtrer(f: FiltresCatalogue, avecEquipements: boolean): PageResultats<LogementDetail> {
    const annuel = f.periode === 'ANNEE'
    const resultat = logements.filter(
      (l) =>
        l.statut === 'PUBLIEE' &&
        (!f.campus || l.campus === f.campus) &&
        (!f.type || l.type === f.type) &&
        (f.budgetMax === undefined || (annuel ? l.loyerAnnuelFcfa : l.loyerMensuelFcfa) <= f.budgetMax) &&
        (f.distanceMax === undefined || l.distanceMinutes <= f.distanceMax) &&
        (!f.disponible || l.placesRestantes > 0) &&
        (!avecEquipements || !f.equipements || f.equipements.every((e) => l.equipements.includes(e))),
    )
    if (f.tri === 'PRIX_CROISSANT') resultat.sort((a, b) => a.loyerMensuelFcfa - b.loyerMensuelFcfa)
    if (f.tri === 'PRIX_DECROISSANT') resultat.sort((a, b) => b.loyerMensuelFcfa - a.loyerMensuelFcfa)
    if (f.tri === 'DISTANCE') resultat.sort((a, b) => a.distanceMinutes - b.distanceMinutes)
    const page = f.page ?? 0
    const taille = f.taille ?? 20
    const conseils: PageResultats<LogementDetail>['conseils'] = []
    if (resultat.length === 0) {
      if (f.budgetMax !== undefined) conseils.push('AUGMENTER_BUDGET')
      if (f.type) conseils.push('CHANGER_TYPE')
      if (f.distanceMax !== undefined) conseils.push('ELARGIR_DISTANCE')
      if (avecEquipements && f.equipements?.length) conseils.push('RETIRER_EQUIPEMENTS')
    }
    return { page, taille, total: resultat.length, conseils, elements: resultat.slice(page * taille, (page + 1) * taille) }
  }

  function emettreQuittance(p: Paiement): string {
    compteurQuittance += 1
    const numero = `Q-${maintenant().getUTCFullYear()}-${String(compteurQuittance).padStart(6, '0')}`
    quittances.unshift({
      numero,
      paiementId: p.id,
      type: p.type,
      montantFcfa: p.montantFcfa,
      referenceOperateur: p.referenceOperateur ?? undefined,
      logementId: p.logementId ?? null,
      bailId: p.bailId ?? null,
      moisCouverts: p.moisCouverts,
      emiseLe: horodatage(),
      pdfDisponible: true,
    })
    return numero
  }

  function creerEcheancier(bail: Bail) {
    const echeances: Echeance[] = Array.from({ length: bail.dureeMois }, (_, i) => {
      const debut = new Date(`${bail.dateDebut}T00:00:00Z`)
      debut.setUTCMonth(debut.getUTCMonth() + i)
      const iso = debut.toISOString().slice(0, 10)
      return { mois: iso.slice(0, 7), dateEcheance: iso, montantFcfa: bail.loyerMensuelFcfa, penaliteFcfa: 0, statut: 'A_PAYER', quittanceNumero: null }
    })
    echeanciers.set(bail.id, { bailId: bail.id, loyerMensuelFcfa: bail.loyerMensuelFcfa, loyerAnnuelFcfa: bail.loyerAnnuelFcfa, echeances })
  }

  function echeancier(bailId: string): Echeancier {
    const e = echeanciers.get(bailId)
    if (!e) throw introuvable()
    return { ...e, prochaineEcheance: e.echeances.find((x) => x.statut !== 'PAYE') ?? null, echeances: e.echeances.map((x) => ({ ...x })) }
  }

  /** Effets d'un paiement confirmé ; un échec n'en a aucun (RG-09). */
  function appliquerConfirmation(p: Paiement) {
    p.referenceOperateur = `OP-${p.id.slice(-6)}`
    p.quittanceNumero = emettreQuittance(p)
    if (p.type === 'INSCRIPTION') {
      profil.statutInscription = 'INSCRIT'
      profil.recuNumero = p.quittanceNumero
      profil.inscritLe = horodatage()
    }
    if (p.type === 'CAUTION') {
      const reservation = reservations.find((r) => r.paiementId === p.id || (r.logementId === p.logementId && r.statut === 'EN_ATTENTE_PAIEMENT'))
      if (reservation) reservation.statut = 'CONFIRMEE'
      const bail = p.bailId ? baux.find((b) => b.id === p.bailId) : undefined
      if (bail && bail.statut === 'SIGNE') {
        bail.statut = 'ACTIF'
        if (reservation) reservation.statut = 'CONVERTIE_EN_BAIL'
      }
    }
    if (p.type === 'LOYER' && p.bailId) {
      const e = echeanciers.get(p.bailId)
      e?.echeances
        .filter((x) => p.moisCouverts?.includes(x.mois))
        .forEach((x) => {
          x.statut = 'PAYE'
          x.quittanceNumero = p.quittanceNumero
        })
    }
  }

  function repondreOperateur(p: Paiement) {
    const numero = numerosPayeurs.get(p.id) ?? ''
    p.traiteLe = horodatage()
    if (normaliserNumero(numero).endsWith('00')) {
      p.statut = 'ECHEC'
      p.motifEchec = 'Solde insuffisant ou opération refusée par l’opérateur. Aucun montant n’a été encaissé.'
      if (p.type === 'INSCRIPTION') profil.statutInscription = 'VISITEUR'
      return
    }
    p.statut = 'CONFIRME'
    appliquerConfirmation(p)
  }

  return {
    async rechercherCatalogue(f) {
      const page = filtrer({ ...f, equipements: undefined }, false)
      return { ...page, elements: page.elements.map(cartePublique) }
    },
    async rechercherInscrit(f) {
      exigerInscrit()
      const page = filtrer(f, true)
      return {
        ...page,
        elements: page.elements.map((l): CarteInscrit => ({ ...cartePublique(l), equipements: l.equipements, position: null })),
      }
    },
    async lireCartePublique(id) {
      return cartePublique(trouverLogement(id))
    },
    async listerCampus() {
      return ['YAOUNDE_1', 'DOUALA', 'DSCHANG', 'BUEA', 'SOA'].map((code) => ({
        code,
        libelle: { YAOUNDE_1: 'Yaoundé I Ngoa-Ekellé', DOUALA: 'Douala', DSCHANG: 'Dschang', BUEA: 'Buéa', SOA: 'Soa' }[code] ?? code,
        nombreAnnonces: logements.filter((l) => l.campus === code).length,
      }))
    },

    async lireLogement(id) {
      exigerInscrit()
      return { ...trouverLogement(id) }
    },
    async creerCompte(d) {
      const champs: Record<string, string> = {}
      if (d.nomComplet.trim().length < 3) champs.nomComplet = 'Le nom complet est obligatoire.'
      if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(d.email)) champs.email = 'Adresse e-mail invalide.'
      if (!/^(\+?237)?6\d{8}$/.test(d.telephoneInscription.replace(/\s/g, ''))) champs.telephoneInscription = 'Numéro camerounais attendu (6XXXXXXXX).'
      if (d.motDePasse.length < 10 || d.motDePasse.toLowerCase() === d.email.toLowerCase()) champs.motDePasse = 'Le mot de passe compte au moins 10 caractères.'
      if (Object.keys(champs).length) throw new ErreurApi(400, 'Données invalides.', { champs })
      const email = d.email.trim().toLowerCase()
      if (emailsComptes.has(email)) throw new ErreurApi(409, 'Un compte existe déjà avec cet e-mail.')
      emailsComptes.add(email)
      return { utilisateurId: `compte-${emailsComptes.size}`, profil: d.profil }
    },
    async listerAvis(id) {
      exigerInscrit()
      trouverLogement(id)
      const affiches = avis.filter((a) => a.logementId === id && a.avis.statut !== 'MASQUE')
      const moyenne = affiches.length ? Math.round((affiches.reduce((s, a) => s + a.avis.note, 0) * 10) / affiches.length) / 10 : null
      // Bouchon : le bailleur n'a qu'un logement noté, ses moyennes sont celles du logement.
      return { avis: affiches.map((a) => ({ ...a.avis })), noteMoyenneLogement: moyenne, nombreAvisLogement: affiches.length, noteMoyenneBailleur: moyenne, nombreAvisBailleur: affiches.length }
    },
    async deposerAvis(id, note, commentaire) {
      exigerInscrit()
      trouverLogement(id)
      // RG-17 : l'étudiant de démonstration n'a de bail qu'avec le bailleur du logement de son bail.
      if (id !== logementBail.id) throw new ErreurApi(403, 'Seul un locataire ayant un bail avec ce bailleur peut donner son avis (RG-17).')
      if (avis.some((a) => a.logementId === id && a.deMoi)) throw new ErreurApi(409, 'Vous avez déjà donné votre avis sur ce logement.')
      const texte = commentaire.trim()
      if (!Number.isInteger(note) || note < 1 || note > 5 || !texte || texte.length > 500) {
        throw new ErreurApi(400, 'Données invalides.', { champs: { commentaire: 'Note de 1 à 5 et commentaire de 1 à 500 caractères.' } })
      }
      if (/(?:\d[\s.-]?){8,}/.test(texte)) throw new ErreurApi(400, 'Un avis ne peut pas contenir de numéro de téléphone.')
      const nouvel: Avis = { id: `avis-${avis.length + 1}`, note, commentaire: texte, statut: 'VISIBLE', creeLe: maintenant().toISOString() }
      avis.push({ avis: nouvel, logementId: id, deMoi: true })
      return { ...nouvel }
    },
    async signalerAvis(avisId) {
      const a = avis.find((x) => x.avis.id === avisId)
      if (!a) throw introuvable()
      a.avis.statut = 'SIGNALE'
    },
    async listerFavoris() {
      exigerInscrit()
      return logements.filter((l) => favoris.has(l.id)).map(({ id, titre, type, campus, distanceMinutes, loyerMensuelFcfa, loyerAnnuelFcfa, statut, verifie, visiteDisponible, placesRestantes, vignette }) => ({
        id, titre, type, campus, distanceMinutes, loyerMensuelFcfa, loyerAnnuelFcfa, statut, verifie, visiteDisponible, placesRestantes, vignette,
      }))
    },
    async ajouterFavori(id) {
      exigerInscrit()
      trouverLogement(id)
      favoris.add(id)
    },
    async retirerFavori(id) {
      exigerInscrit()
      favoris.delete(id)
    },

    async lireProfil() {
      return { ...profil }
    },
    async modifierProfil(m) {
      if (m.nomComplet.trim().length < 3) throw new ErreurApi(400, 'Données invalides.', { champs: { nomComplet: 'Nom trop court.' } })
      Object.assign(profil, { nomComplet: m.nomComplet, campus: m.campus ?? null, typeLogementPrefere: m.typeLogementPrefere ?? null, budgetMaxFcfa: m.budgetMaxFcfa ?? null })
      return { ...profil }
    },
    async demanderOtp(finalite, referenceObjet) {
      const otpId = nouvelId()
      otps.set(otpId, { bailId: finalite === 'SIGNATURE_BAIL' ? referenceObjet : undefined, essais: 3 })
      return { otpId, expireLe: new Date(maintenant().getTime() + 5 * 60_000).toISOString(), canaux: ['SMS', 'EMAIL'] }
    },

    async creerPaiement(demande, cle) {
      const dejaRecu = clesIdempotence.get(cle)
      if (dejaRecu) return { ...paiements.get(dejaRecu)! }
      let montantFcfa: number
      const p: Partial<Paiement> = {}
      if (demande.type === 'INSCRIPTION') {
        if (profil.statutInscription === 'INSCRIT') throw new ErreurApi(409, 'Votre inscription est déjà confirmée.')
        const enCours = [...paiements.values()].find((x) => x.type === 'INSCRIPTION' && x.statut === 'EN_ATTENTE')
        if (enCours) throw new ErreurApi(409, 'Un paiement d’inscription est déjà en attente.', { paiementId: enCours.id })
        montantFcfa = MONTANT_INSCRIPTION_FCFA
      } else if (demande.type === 'CAUTION') {
        exigerInscrit()
        const l = trouverLogement(demande.logementId)
        if (!l.cautionFcfa) throw new ErreurApi(409, 'Ce logement n’a pas de caution configurée : réservation en ligne impossible.')
        montantFcfa = l.cautionFcfa
        p.logementId = l.id
        p.bailId = demande.bailId ?? null
      } else {
        exigerInscrit()
        const bail = trouverBail(demande.bailId)
        if (bail.statut !== 'ACTIF' && bail.statut !== 'EN_RETARD') throw new ErreurApi(409, 'Le bail n’est pas actif.')
        const aPayer = echeancier(bail.id).echeances.filter((x) => x.statut !== 'PAYE').slice(0, demande.periode === 'ANNEE' ? 12 : 1)
        montantFcfa = aPayer.reduce((total, x) => total + x.montantFcfa + x.penaliteFcfa, 0)
        p.bailId = bail.id
        p.periode = demande.periode
        p.moisCouverts = aPayer.map((x) => x.mois)
        p.penaliteFcfa = aPayer.reduce((total, x) => total + x.penaliteFcfa, 0)
      }
      const paiement: Paiement = {
        id: nouvelId(),
        type: demande.type,
        statut: 'EN_ATTENTE',
        montantFcfa,
        operateur: demande.operateur,
        numeroPayeurMasque: masquer(demande.numeroPayeur),
        referenceOperateur: null,
        quittanceNumero: null,
        motifEchec: null,
        creeLe: horodatage(),
        traiteLe: null,
        ...p,
      }
      paiements.set(paiement.id, paiement)
      numerosPayeurs.set(paiement.id, demande.numeroPayeur)
      clesIdempotence.set(cle, paiement.id)
      if (demande.type === 'INSCRIPTION') profil.statutInscription = 'PAIEMENT_EN_ATTENTE'
      return { ...paiement }
    },
    async lirePaiement(id) {
      const p = paiements.get(id)
      if (!p) throw introuvable()
      if (p.statut === 'EN_ATTENTE') {
        const n = (lectures.get(id) ?? 0) + 1
        lectures.set(id, n)
        if (n >= lecturesAvantReponse) repondreOperateur(p)
      }
      return { ...p }
    },
    async listerPaiements(page, taille) {
      const tous = [...paiements.values()].reverse()
      return { page, taille, total: tous.length, elements: tous.slice(page * taille, (page + 1) * taille).map((x) => ({ ...x })) }
    },
    async listerQuittances(page, taille) {
      return { page, taille, total: quittances.length, elements: quittances.slice(page * taille, (page + 1) * taille) }
    },
    async lireEcheancier(bailId) {
      return echeancier(bailId)
    },
    async telechargerQuittance() {
      throw new ErreurApi(501, 'Document indisponible en mode démonstration.')
    },

    async demanderVisite(d) {
      exigerInscrit()
      const l = trouverLogement(d.logementId)
      if (d.date < aujourdhui()) throw new ErreurApi(400, 'Données invalides.', { champs: { date: 'La date doit être aujourd’hui ou plus tard.' } })
      const visite: Visite = { id: nouvelId(), logementId: l.id, titreLogement: l.titre, date: d.date, creneau: d.creneau, statut: 'EN_ATTENTE' }
      visites.push(visite)
      return { ...visite }
    },
    async listerVisites() {
      exigerInscrit()
      return [...visites].sort((a, b) => a.date.localeCompare(b.date)).map((v) => ({ ...v }))
    },
    async deposerDossier(d) {
      exigerInscrit()
      const l = trouverLogement(d.logementId)
      if (!/^(237)?6\d{8}$/.test(d.contactEtudiant)) throw new ErreurApi(400, 'Données invalides.', { champs: { contactEtudiant: 'Numéro invalide.' } })
      const dossier: Dossier = {
        id: nouvelId(),
        logementId: l.id,
        titreLogement: l.titre,
        statut: 'DEPOSE',
        etape: 1,
        motifDecision: null,
        dateEntreeSouhaitee: d.dateEntreeSouhaitee,
        deposeLe: horodatage(),
      }
      dossiers.push(dossier)
      return { ...dossier }
    },
    async listerDossiers() {
      exigerInscrit()
      return dossiers.map((d) => ({ ...d }))
    },
    async ouvrirReservation(logementId) {
      exigerInscrit()
      const l = trouverLogement(logementId)
      if (!l.cautionFcfa) throw new ErreurApi(409, 'Ce logement n’a pas de caution configurée : réservation en ligne impossible.')
      const active = reservations.find((r) => r.logementId === logementId && (r.statut === 'CONFIRMEE' || r.statut === 'CONVERTIE_EN_BAIL'))
      if (active) throw new ErreurApi(409, 'Ce logement est déjà réservé.')
      const enAttente = reservations.find((r) => r.logementId === logementId && r.statut === 'EN_ATTENTE_PAIEMENT')
      if (enAttente) return { ...enAttente }
      const reservation: Reservation = {
        id: nouvelId(),
        logementId,
        titreLogement: l.titre,
        cautionFcfa: l.cautionFcfa,
        statut: 'EN_ATTENTE_PAIEMENT',
        paiementId: null,
        expireLe: null,
        creeLe: horodatage(),
      }
      reservations.push(reservation)
      return { ...reservation }
    },
    async listerReservations() {
      exigerInscrit()
      return reservations.map((r) => ({ ...r }))
    },
    async listerBaux() {
      exigerInscrit()
      return baux.map((b) => ({ ...b }))
    },
    async lireBail(id) {
      exigerInscrit()
      return { ...trouverBail(id) }
    },
    async signerBail(id, otpId, code) {
      exigerInscrit()
      const bail = trouverBail(id)
      if (bail.statut !== 'EN_ATTENTE_SIGNATURES' || bail.signeEtudiantLe) throw new ErreurApi(409, 'Ce bail n’est pas à signer.')
      const otp = otps.get(otpId)
      if (!otp || otp.bailId !== id || otp.essais <= 0) throw new ErreurApi(422, 'Code expiré. Demandez un nouveau code.')
      if (code !== CODE_OTP_DEMO) {
        otp.essais -= 1
        throw new ErreurApi(422, 'Code incorrect.', { essaisRestants: otp.essais })
      }
      otps.delete(otpId)
      bail.signeEtudiantLe = horodatage()
      if (bail.signeBailleurLe) {
        bail.statut = 'SIGNE'
        creerEcheancier(bail)
      }
      return { ...bail }
    },
    async telechargerBail() {
      throw new ErreurApi(501, 'Document indisponible en mode démonstration.')
    },
    async listerEtatsDesLieux(bailId) {
      exigerInscrit()
      trouverBail(bailId)
      return []
    },

    async listerIncidents() {
      return incidents.map((i) => ({ ...i, historique: [...i.historique] }))
    },
    async signalerIncident(d) {
      const bail = baux.find((b) => b.statut === 'ACTIF' || b.statut === 'EN_RETARD')
      if (!bail) throw new ErreurApi(403, 'Seul un locataire à bail actif peut signaler un incident.')
      if (d.description.trim().length < 5) throw new ErreurApi(400, 'Données invalides.', { champs: { description: 'Décrivez le problème (5 caractères au moins).' } })
      const incident: Incident = {
        id: nouvelId(),
        bailId: bail.id,
        logementId: bail.logementId,
        type: d.type,
        description: d.description,
        statut: 'RECU',
        avecPhoto: !!d.photo,
        reponseBailleur: null,
        dateSignalement: horodatage(),
        historique: [{ statut: 'RECU', date: horodatage() }],
      }
      incidents.unshift(incident)
      return { ...incident }
    },
    async confirmerResolution(id) {
      const incident = incidents.find((i) => i.id === id)
      if (!incident) throw introuvable()
      if (incident.statut !== 'RESOLU') throw new ErreurApi(409, 'L’incident n’est pas encore résolu.')
      incident.statut = 'CONFIRME'
      incident.dateConfirmation = horodatage()
      incident.historique.push({ statut: 'CONFIRME', date: horodatage() })
      return { ...incident }
    },
    async rouvrirIncident(id, motif) {
      const incident = incidents.find((i) => i.id === id)
      if (!incident) throw introuvable()
      if (motif.trim().length < 2) throw new ErreurApi(400, 'Données invalides.', { champs: { motif: 'Indiquez ce qui ne va pas.' } })
      if (incident.statut !== 'RESOLU') throw new ErreurApi(409, 'Seul un incident résolu peut être rouvert.')
      incident.statut = 'ROUVERT'
      incident.historique.push({ statut: 'ROUVERT', date: horodatage(), commentaire: motif })
      return { ...incident }
    },
    simulerDecisionIncident(id, statut, reponse) {
      const incident = incidents.find((i) => i.id === id)
      if (incident) {
        incident.statut = statut
        incident.reponseBailleur = reponse ?? incident.reponseBailleur
        incident.historique.push({ statut, date: horodatage(), commentaire: reponse })
      }
    },

    simulerAttribution(candidatureId, chambre) {
      const c = candidatures.find((x) => x.id === candidatureId)
      if (c) Object.assign(c, { etat: 'ATTRIBUEE', chambre, dateLimiteAcceptation: new Date(maintenant().getTime() + 72 * 3_600_000).toISOString() })
    },
    async listerSessionsCite() {
      exigerInscrit()
      return [{ ...sessionCite }]
    },
    async listerMesCandidatures() {
      exigerInscrit()
      return candidatures.map((c) => ({ ...c }))
    },
    async creerCandidature(sessionId, creation) {
      exigerInscrit()
      if (sessionId !== sessionCite.id || sessionCite.etat !== 'OUVERTE') throw new ErreurApi(409, 'La session n’est pas ouverte.')
      if (candidatures.some((c) => c.sessionId === sessionId)) throw new ErreurApi(409, 'Vous avez déjà une candidature pour cette session.')
      if (!creation.matricule.trim() || creation.matricule.length > 30) throw new ErreurApi(400, 'Données invalides.', { champs: { matricule: 'Matricule invalide.' } })
      const candidature: Candidature = { ...creation, id: nouvelId(), sessionId, nombrePieces: 0, etat: 'A_COMPLETER', rangIndicatif: null, nombreCandidats: null }
      candidatures.push(candidature)
      return { ...candidature }
    },
    async ajouterPieceCandidature(id) {
      const c = trouverCandidature(id)
      if (c.etat !== 'A_COMPLETER') throw new ErreurApi(409, 'La candidature est déjà déposée.')
      c.nombrePieces += 1
      return { ...c }
    },
    async deposerCandidature(id) {
      const c = trouverCandidature(id)
      if (c.etat !== 'A_COMPLETER' || c.nombrePieces === 0) throw new ErreurApi(409, 'Ajoutez au moins une pièce justificative.')
      c.etat = 'EN_ETUDE'
      c.deposeeLe = horodatage()
      c.rangIndicatif = 12
      c.nombreCandidats = 80
      return { ...c }
    },
    async accepterChambre(id) {
      const c = trouverCandidature(id)
      if (c.etat !== 'ATTRIBUEE') throw new ErreurApi(409, 'Aucune chambre attribuée.')
      c.accepteeLe = horodatage()
      return { ...c }
    },
    async desisterCandidature(id) {
      const c = trouverCandidature(id)
      c.etat = 'DESISTEE'
      return { ...c }
    },

    async listerNotifications() {
      return notifications.map((n) => ({ ...n }))
    },
    async marquerNotificationLue(id) {
      const n = notifications.find((x) => x.id === id)
      if (n) n.lue = true
    },
    async toutMarquerLu() {
      notifications.forEach((n) => (n.lue = true))
    },
    async lirePreferencesNotifications() {
      return JSON.parse(JSON.stringify(preferences)) as PreferencesNotifications
    },
    async modifierPreferencesNotifications(p) {
      preferences = JSON.parse(JSON.stringify(p)) as PreferencesNotifications
      return p
    },
    async listerAlertes() {
      return alertes.map((a) => ({ ...a }))
    },
    async creerAlerte(d) {
      if (!d.campus && !d.type && d.loyerMaxFcfa === undefined) throw new ErreurApi(400, 'Une alerte précise au moins un campus, un type ou un loyer maximal.')
      if (d.loyerMaxFcfa !== undefined && (!Number.isInteger(d.loyerMaxFcfa) || d.loyerMaxFcfa < 1000)) throw new ErreurApi(400, 'Le loyer maximal est d’au moins 1 000 FCFA.')
      if (alertes.length >= 5) throw new ErreurApi(409, 'Vous avez déjà 5 alertes. Supprimez-en une pour en créer une autre.')
      const alerte: Alerte = { id: `alerte-${alertes.length + 1}-${Date.now()}`, campus: d.campus ?? null, type: d.type ?? null, loyerMaxFcfa: d.loyerMaxFcfa ?? null, creeLe: horodatage() }
      alertes.push(alerte)
      return { ...alerte }
    },
    async supprimerAlerte(id) {
      const i = alertes.findIndex((a) => a.id === id)
      if (i < 0) throw introuvable()
      alertes.splice(i, 1)
    },
  }
}
