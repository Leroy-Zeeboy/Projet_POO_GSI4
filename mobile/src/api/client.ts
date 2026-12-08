// Client de l'API LogeCampus, une méthode par opération des contrats OpenAPI.
// Deux implémentations : HTTP (http.ts) et bouchon en mémoire (bouchon.ts).
import type {
  Alerte,
  Avis,
  Bail,
  CampusResume,
  Candidature,
  CarteInscrit,
  CartePublique,
  CompteCree,
  CreationCandidature,
  DemandeInscription,
  DemandeAlerte,
  DemandeDossier,
  DemandeIncident,
  DemandePaiement,
  DemandeVisite,
  Dossier,
  Echeancier,
  EtatDesLieux,
  FiltresCatalogue,
  FinaliteOtp,
  Incident,
  PhotoLocale,
  LogementDetail,
  ModificationProfilEtudiant,
  Notification,
  OtpEnvoye,
  PageResultats,
  Pagination,
  Paiement,
  PreferencesNotifications,
  ProfilEtudiant,
  Quittance,
  Reservation,
  ResultatPdf,
  ResumeAnnonce,
  SyntheseAvis,
  SessionCite,
  Visite,
} from './types'

export interface ClientApi {
  // recherche-service
  rechercherCatalogue(filtres: FiltresCatalogue): Promise<PageResultats<CartePublique>>
  rechercherInscrit(filtres: FiltresCatalogue): Promise<PageResultats<CarteInscrit>>
  lireCartePublique(logementId: string): Promise<CartePublique>
  listerCampus(): Promise<CampusResume[]>
  // logement-service
  lireLogement(logementId: string): Promise<LogementDetail>
  listerFavoris(): Promise<ResumeAnnonce[]>
  ajouterFavori(logementId: string): Promise<void>
  retirerFavori(logementId: string): Promise<void>
  // EF-08, RG-17 : avis des locataires
  listerAvis(logementId: string): Promise<SyntheseAvis>
  deposerAvis(logementId: string, note: number, commentaire: string): Promise<Avis>
  signalerAvis(avisId: string, motif: string): Promise<void>
  // utilisateur-service
  creerCompte(demande: DemandeInscription): Promise<CompteCree>
  lireProfil(): Promise<ProfilEtudiant>
  modifierProfil(modification: ModificationProfilEtudiant): Promise<ProfilEtudiant>
  demanderOtp(finalite: FinaliteOtp, referenceObjet?: string): Promise<OtpEnvoye>
  // paiement-service
  creerPaiement(demande: DemandePaiement, cleIdempotence: string): Promise<Paiement>
  lirePaiement(paiementId: string): Promise<Paiement>
  listerPaiements(page: number, taille: number): Promise<Pagination<Paiement>>
  listerQuittances(page: number, taille: number): Promise<Pagination<Quittance>>
  lireEcheancier(bailId: string): Promise<Echeancier>
  telechargerQuittance(numero: string): Promise<ResultatPdf>
  // bail-service
  demanderVisite(demande: DemandeVisite): Promise<Visite>
  listerVisites(): Promise<Visite[]>
  deposerDossier(demande: DemandeDossier): Promise<Dossier>
  listerDossiers(): Promise<Dossier[]>
  ouvrirReservation(logementId: string): Promise<Reservation>
  listerReservations(): Promise<Reservation[]>
  listerBaux(): Promise<Bail[]>
  lireBail(bailId: string): Promise<Bail>
  signerBail(bailId: string, otpId: string, code: string): Promise<Bail>
  telechargerBail(bailId: string): Promise<ResultatPdf>
  /** PROVISOIRE : aucune lecture des états des lieux dans le contrat bail-service (question ouverte). */
  listerEtatsDesLieux(bailId: string): Promise<EtatDesLieux[]>
  // maintenance-service
  listerIncidents(): Promise<Incident[]>
  signalerIncident(demande: DemandeIncident): Promise<Incident>
  confirmerResolution(incidentId: string): Promise<Incident>
  rouvrirIncident(incidentId: string, motif: string): Promise<Incident>
  // cite-service
  listerSessionsCite(): Promise<SessionCite[]>
  listerMesCandidatures(): Promise<Candidature[]>
  creerCandidature(sessionId: string, creation: CreationCandidature): Promise<Candidature>
  ajouterPieceCandidature(candidatureId: string, piece: PhotoLocale): Promise<Candidature>
  deposerCandidature(candidatureId: string): Promise<Candidature>
  accepterChambre(candidatureId: string): Promise<Candidature>
  desisterCandidature(candidatureId: string): Promise<Candidature>
  // notification-service
  listerNotifications(): Promise<Notification[]>
  marquerNotificationLue(notificationId: string): Promise<void>
  toutMarquerLu(): Promise<void>
  lirePreferencesNotifications(): Promise<PreferencesNotifications>
  modifierPreferencesNotifications(preferences: PreferencesNotifications): Promise<PreferencesNotifications>
  // EF-24 : alertes sur les nouvelles annonces
  listerAlertes(): Promise<Alerte[]>
  creerAlerte(demande: DemandeAlerte): Promise<Alerte>
  supprimerAlerte(alerteId: string): Promise<void>
}
