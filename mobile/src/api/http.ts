// Implémentation HTTP du client, derrière la passerelle (documentation/architecture.md, section 2.1).
import * as FileSystem from 'expo-file-system'
import type { Cache } from '../cache/cache'
import type { ClientApi } from './client'
import { ErreurApi, ErreurReseau, erreurDepuisReponse } from './erreurs'
import type { FiltresCatalogue, PhotoLocale, ResultatPdf } from './types'

type Options = {
  baseUrl: string
  obtenirJeton: () => Promise<string | null>
  cache: Cache
  /** Durée de vie du cache du catalogue public (plus longue en mode économie de données). */
  dureeCacheCatalogueMs: () => number
  fetch?: typeof fetch
}

type Requete = { methode?: string; corps?: unknown; formulaire?: FormData; entetes?: Record<string, string>; public?: boolean }

export function chaineRequete(parametres: Record<string, unknown>): string {
  const morceaux = Object.entries(parametres)
    .filter(([, valeur]) => valeur !== undefined && valeur !== null && valeur !== '' && !(Array.isArray(valeur) && valeur.length === 0))
    .map(([cle, valeur]) => `${encodeURIComponent(cle)}=${encodeURIComponent(Array.isArray(valeur) ? valeur.join(',') : String(valeur))}`)
  return morceaux.length ? `?${morceaux.join('&')}` : ''
}

function parametresCatalogue(f: FiltresCatalogue) {
  return {
    campus: f.campus,
    type: f.type,
    budgetMax: f.budgetMax,
    periode: f.periode,
    distanceMax: f.distanceMax,
    disponible: f.disponible,
    equipements: f.equipements,
    tri: f.tri,
    page: f.page,
    taille: f.taille,
  }
}

function joindrePhoto(formulaire: FormData, champ: string, photo: PhotoLocale) {
  // React Native accepte un objet { uri, name, type } comme fichier.
  formulaire.append(champ, { uri: photo.uri, name: photo.nom, type: photo.typeMime } as unknown as Blob)
}

export function creerClientHttp(options: Options): ClientApi {
  const executer = options.fetch ?? fetch

  async function appeler<T>(chemin: string, requete: Requete = {}): Promise<T> {
    const entetes: Record<string, string> = { Accept: 'application/json', ...requete.entetes }
    if (!requete.public) {
      const jeton = await options.obtenirJeton()
      if (jeton) entetes.Authorization = `Bearer ${jeton}`
    }
    if (requete.corps !== undefined) entetes['Content-Type'] = 'application/json'
    let reponse: Response
    try {
      reponse = await executer(options.baseUrl + chemin, {
        method: requete.methode ?? 'GET',
        headers: entetes,
        body: requete.formulaire ?? (requete.corps !== undefined ? JSON.stringify(requete.corps) : undefined),
      })
    } catch {
      throw new ErreurReseau()
    }
    if (!reponse.ok) throw await erreurDepuisReponse(reponse)
    if (reponse.status === 204) return undefined as T
    const texte = await reponse.text()
    return (texte ? JSON.parse(texte) : undefined) as T
  }

  /** Lecture avec cache : frais → cache ; sinon réseau ; réseau coupé → dernière copie connue. */
  async function lire<T>(chemin: string, ttlMs: number, requete: Requete = {}): Promise<T> {
    const enCache = await options.cache.lire<T>(chemin)
    if (enCache && !enCache.perime) return enCache.valeur
    try {
      const valeur = await appeler<T>(chemin, requete)
      await options.cache.ecrire(chemin, valeur, ttlMs)
      return valeur
    } catch (erreur) {
      if (erreur instanceof ErreurReseau && enCache) return enCache.valeur
      throw erreur
    }
  }

  async function telecharger(chemin: string, nomFichier: string): Promise<ResultatPdf> {
    const jeton = await options.obtenirJeton()
    const destination = `${FileSystem.cacheDirectory ?? ''}${nomFichier}`
    let resultat: FileSystem.FileSystemDownloadResult
    try {
      resultat = await FileSystem.downloadAsync(options.baseUrl + chemin, destination, {
        headers: jeton ? { Authorization: `Bearer ${jeton}` } : {},
      })
    } catch {
      throw new ErreurReseau()
    }
    if (resultat.status === 202) return { etat: 'en-cours', reessayerDansS: Number(resultat.headers['Retry-After'] ?? 5) }
    if (resultat.status >= 400) throw new ErreurApi(resultat.status, 'Le document n’a pas pu être téléchargé.')
    return { etat: 'pret', uri: resultat.uri }
  }

  const SANS_CACHE = 0

  return {
    rechercherCatalogue: (f) =>
      lire(`/api/catalogue/logements${chaineRequete(parametresCatalogue(f))}`, options.dureeCacheCatalogueMs(), { public: true }),
    rechercherInscrit: (f) => lire(`/api/catalogue/inscrits/logements${chaineRequete(parametresCatalogue(f))}`, options.dureeCacheCatalogueMs()),
    lireCartePublique: (id) => lire(`/api/catalogue/logements/${id}`, options.dureeCacheCatalogueMs(), { public: true }),
    listerCampus: () => lire('/api/catalogue/campus', 24 * 3_600_000, { public: true }),

    lireLogement: (id) => lire(`/api/logements/${id}`, SANS_CACHE),
    listerFavoris: () => lire('/api/favoris', SANS_CACHE),
    ajouterFavori: (id) => appeler(`/api/favoris/${id}`, { methode: 'PUT' }),
    retirerFavori: (id) => appeler(`/api/favoris/${id}`, { methode: 'DELETE' }),
    listerAvis: (id) => lire(`/api/logements/${id}/avis`, SANS_CACHE),
    deposerAvis: (id, note, commentaire) => appeler(`/api/logements/${id}/avis`, { methode: 'POST', corps: { note, commentaire } }),
    signalerAvis: (avisId, motif) => appeler(`/api/logements/avis/${avisId}/signalement`, { methode: 'POST', corps: { motif } }),

    creerCompte: (d) => appeler('/api/comptes/inscription', { methode: 'POST', corps: d, public: true }),
    lireProfil: () => lire('/api/comptes/etudiants/moi', SANS_CACHE),
    modifierProfil: (m) => appeler('/api/comptes/etudiants/moi', { methode: 'PUT', corps: m }),
    demanderOtp: (finalite, referenceObjet) => appeler('/api/comptes/otp', { methode: 'POST', corps: { finalite, referenceObjet } }),

    creerPaiement: (demande, cle) =>
      appeler('/api/paiements', { methode: 'POST', corps: demande, entetes: { 'Idempotency-Key': cle } }),
    lirePaiement: (id) => appeler(`/api/paiements/${id}`),
    listerPaiements: (page, taille) => lire(`/api/paiements${chaineRequete({ page, taille })}`, SANS_CACHE),
    listerQuittances: (page, taille) => lire(`/api/quittances${chaineRequete({ page, taille })}`, SANS_CACHE),
    lireEcheancier: (bailId) => lire(`/api/paiements/echeances${chaineRequete({ bailId })}`, SANS_CACHE),
    telechargerQuittance: (numero) => telecharger(`/api/quittances/${encodeURIComponent(numero)}/pdf`, `quittance-${numero}.pdf`),

    demanderVisite: (d) => appeler('/api/visites', { methode: 'POST', corps: d }),
    listerVisites: () => lire('/api/visites/miennes', SANS_CACHE),
    deposerDossier: (d) => appeler('/api/dossiers', { methode: 'POST', corps: d }),
    listerDossiers: () => lire('/api/dossiers/miens', SANS_CACHE),
    ouvrirReservation: (logementId) => appeler('/api/reservations', { methode: 'POST', corps: { logementId } }),
    listerReservations: () => lire('/api/reservations/miennes', SANS_CACHE),
    listerBaux: () => lire('/api/baux/miens', SANS_CACHE),
    lireBail: (id) => lire(`/api/baux/${id}`, SANS_CACHE),
    signerBail: (id, otpId, code) => appeler(`/api/baux/${id}/signature`, { methode: 'POST', corps: { otpId, code } }),
    telechargerBail: (id) => telecharger(`/api/baux/${id}/pdf`, `bail-${id}.pdf`),
    listerEtatsDesLieux: (id) => lire(`/api/baux/${id}/etats-des-lieux`, SANS_CACHE),

    listerIncidents: () => lire('/api/incidents/miens', SANS_CACHE),
    signalerIncident: (d) => {
      const formulaire = new FormData()
      formulaire.append('type', d.type)
      formulaire.append('description', d.description)
      if (d.photo) joindrePhoto(formulaire, 'photo', d.photo)
      return appeler('/api/incidents', { methode: 'POST', formulaire })
    },
    confirmerResolution: (id) => appeler(`/api/incidents/${id}/confirmation`, { methode: 'POST' }),
    rouvrirIncident: (id, motif) => appeler(`/api/incidents/${id}/reouverture`, { methode: 'POST', corps: { motif } }),

    listerSessionsCite: () => lire('/api/cite/sessions', SANS_CACHE),
    listerMesCandidatures: () => lire('/api/cite/candidatures/moi', SANS_CACHE),
    creerCandidature: (sessionId, creation) => appeler(`/api/cite/sessions/${sessionId}/candidatures`, { methode: 'POST', corps: creation }),
    ajouterPieceCandidature: (id, piece) => {
      const formulaire = new FormData()
      joindrePhoto(formulaire, 'fichier', piece)
      return appeler(`/api/cite/candidatures/${id}/pieces`, { methode: 'POST', formulaire })
    },
    deposerCandidature: (id) => appeler(`/api/cite/candidatures/${id}/depot`, { methode: 'POST' }),
    accepterChambre: (id) => appeler(`/api/cite/candidatures/${id}/acceptation`, { methode: 'POST' }),
    desisterCandidature: (id) => appeler(`/api/cite/candidatures/${id}/desistement`, { methode: 'POST' }),

    listerNotifications: () => lire('/api/notifications', SANS_CACHE),
    marquerNotificationLue: (id) => appeler(`/api/notifications/${encodeURIComponent(id)}/lecture`, { methode: 'POST' }),
    toutMarquerLu: () => appeler('/api/notifications/lecture', { methode: 'POST' }),
    lirePreferencesNotifications: () => lire('/api/notifications/preferences', SANS_CACHE),
    modifierPreferencesNotifications: (p) => appeler('/api/notifications/preferences', { methode: 'PUT', corps: p }),
    listerAlertes: () => lire('/api/notifications/alertes', SANS_CACHE),
    creerAlerte: (d) => appeler('/api/notifications/alertes', { methode: 'POST', corps: d }),
    supprimerAlerte: (id) => appeler(`/api/notifications/alertes/${encodeURIComponent(id)}`, { methode: 'DELETE' }),
  }
}
