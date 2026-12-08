import { fireEvent, screen, waitFor } from '@testing-library/react-native'
import { creerClientBouchon } from '../api/bouchon'
import { definirParametres, navigation, rendreEcran } from '../test/rendu'
import E01Catalogue from './E01Catalogue'
import E02Inscription from './E02Inscription'
import E03FicheLogement from './E03FicheLogement'
import E06DemandeVisite from './E06DemandeVisite'
import E09MonDossier from './E09MonDossier'
import E10MonBail from './E10MonBail'
import E14CiteUniversitaire from './E14CiteUniversitaire'
import C01CreerCompte from './C01CreerCompte'
import E16ProfilNotifications from './E16ProfilNotifications'

jest.mock('../paiement/suivi', () => {
  const reel = jest.requireActual('../paiement/suivi')
  return { ...reel, suivrePaiement: (lire: never, p: never, o: object) => reel.suivrePaiement(lire, p, { ...o, attendre: async () => undefined }) }
})

beforeEach(() => jest.clearAllMocks())

test('E01 visiteur : compteur, bandeau 500 FCFA, aucune adresse ni cœur', async () => {
  rendreEcran(<E01Catalogue />, { connecte: false })
  expect(await screen.findByText('6 logements')).toBeTruthy()
  expect(screen.getByText('S’inscrire pour 500 FCFA')).toBeTruthy()
  expect(screen.queryByLabelText('Ajouter aux favoris')).toBeNull()
  expect(screen.queryByText(/Quartier/)).toBeNull()
  fireEvent.press(screen.getByText('S’inscrire pour 500 FCFA'))
  expect(navigation.navigate).toHaveBeenCalledWith('E02')
})

test('E01 : bascule annuelle et aucun résultat avec conseil (EF-18, EF-19)', async () => {
  rendreEcran(<E01Catalogue />, { inscrit: true })
  await screen.findByText('6 logements')
  expect(screen.getAllByLabelText('Ajouter aux favoris')).toHaveLength(6)
  fireEvent.press(screen.getByLabelText('Annuel'))
  expect(screen.getByText('Budget maximum par an (FCFA)')).toBeTruthy()
  expect(await screen.findByText(/540 000|540 000/)).toBeTruthy()
  fireEvent.changeText(screen.getByLabelText('Budget maximum par an (FCFA)'), '1000')
  expect(await screen.findByText('Aucun logement ne correspond.', {}, { timeout: 3000 })).toBeTruthy()
  expect(screen.getByText(/Augmentez votre budget/)).toBeTruthy()
})

test('E02 : échec non encaissé avec Réessayer, puis confirmation avec reçu', async () => {
  const { api, auth } = rendreEcran(<E02Inscription />)
  fireEvent.changeText(await screen.findByLabelText('Numéro Mobile Money'), '677123400')
  fireEvent.press(screen.getByText('Payer 500 FCFA'))
  fireEvent.press(screen.getByText('Confirmer le paiement'))
  expect(await screen.findByText(/Aucun montant n’a été encaissé/)).toBeTruthy()
  expect((await api.lireProfil()).statutInscription).toBe('VISITEUR')
  expect(screen.getByText('Réessayer')).toBeTruthy()

  fireEvent.press(screen.getByText('Fermer'))
  fireEvent.changeText(screen.getByLabelText('Numéro Mobile Money'), '677123456')
  fireEvent.press(screen.getByText('Payer 500 FCFA'))
  fireEvent.press(screen.getByText('Confirmer le paiement'))
  expect(await screen.findByText('Paiement confirmé. Vous êtes inscrit.')).toBeTruthy()
  expect(screen.getByText(/Reçu n° Q-/)).toBeTruthy()
  await waitFor(() => expect(auth.rafraichir).toHaveBeenCalled())
})

test('E02 : saisie invalide signalée sans lancer de paiement', async () => {
  const { api } = rendreEcran(<E02Inscription />)
  fireEvent.changeText(await screen.findByLabelText('Numéro Mobile Money'), '12')
  fireEvent.press(screen.getByText('Payer 500 FCFA'))
  expect(screen.getByText(/Numéro Mobile Money invalide/)).toBeTruthy()
  expect((await api.listerPaiements(0, 10)).total).toBe(0)
})

test('E03 : fiche verrouillée pour le visiteur, complète pour l’inscrit, sans contact du bailleur', async () => {
  definirParametres({ logementId: 'a1b2c3d4-0000-4000-8000-000000000001' })
  rendreEcran(<E03FicheLogement />, { connecte: false })
  expect(await screen.findByText('Chambre moderne Bonamoussadi')).toBeTruthy()
  expect(screen.queryByText(/Adresse :/)).toBeNull()
  expect(screen.getByText(/verrouillés/)).toBeTruthy()

  rendreEcran(<E03FicheLogement />, { inscrit: true })
  expect(await screen.findByText(/Adresse :/)).toBeTruthy()
  expect(screen.getByText('Caution de réservation')).toBeTruthy()
  expect(screen.queryByText(/appeler|téléphone du bailleur/i)).toBeNull()
  fireEvent.press(screen.getByText('Réserver (payer la caution)'))
  await waitFor(() => expect(navigation.navigate).toHaveBeenCalledWith('E04', expect.objectContaining({ type: 'CAUTION', montantFcfa: 50000 })))
})

test('E03 : sans caution configurée, pas de réservation en ligne (RG-05)', async () => {
  definirParametres({ logementId: 'a1b2c3d4-0000-4000-8000-000000000003' })
  rendreEcran(<E03FicheLogement />, { inscrit: true })
  expect(await screen.findByText(/Pas de caution configurée/)).toBeTruthy()
  expect(screen.queryByText('Réserver (payer la caution)')).toBeNull()
})

test('E03 : avis des locataires, dépôt réservé au locataire du bailleur (EF-08, RG-17, RG-02)', async () => {
  definirParametres({ logementId: 'a1b2c3d4-0000-4000-8000-000000000002' })
  rendreEcran(<E03FicheLogement />, { inscrit: true })
  expect(await screen.findByText('Avis des locataires')).toBeTruthy()
  expect(await screen.findByText(/Logement : 4,0 \/ 5 \(1 avis\)/)).toBeTruthy()
  fireEvent.changeText(screen.getByLabelText('Commentaire'), 'Joignable au 677 12 34 56')
  fireEvent.press(screen.getByText('Publier mon avis'))
  expect(await screen.findByText(/numéro de téléphone/)).toBeTruthy()
  fireEvent.changeText(screen.getByLabelText('Commentaire'), 'Studio calme et propre.')
  fireEvent.press(screen.getByText('Publier mon avis'))
  expect(await screen.findByText('Merci, votre avis est publié.')).toBeTruthy()
  expect(await screen.findByText(/Logement : 4,0 \/ 5 \(2 avis\)/)).toBeTruthy()

  definirParametres({ logementId: 'a1b2c3d4-0000-4000-8000-000000000005' })
  rendreEcran(<E03FicheLogement />, { inscrit: true })
  await screen.findByText('Avis des locataires')
  fireEvent.changeText(screen.getByLabelText('Commentaire'), 'Bien.')
  fireEvent.press(screen.getByText('Publier mon avis'))
  expect(await screen.findByText(/locataire ayant un bail avec ce bailleur/)).toBeTruthy()
})

test('E06 : visite demandée sur un créneau', async () => {
  definirParametres({ logementId: 'a1b2c3d4-0000-4000-8000-000000000001', titre: 'Chambre' })
  const { api } = rendreEcran(<E06DemandeVisite />, { inscrit: true })
  fireEvent.press(await screen.findByText('Demander la visite'))
  expect(screen.getByText('Choisissez un créneau.')).toBeTruthy()
  fireEvent.press(screen.getAllByRole('radio')[0])
  fireEvent.press(screen.getByLabelText('14 h-16 h'))
  fireEvent.press(screen.getByText('Demander la visite'))
  expect(await screen.findByText(/Demande envoyée/)).toBeTruthy()
  expect(await api.listerVisites()).toHaveLength(1)
})

test('écrans réservés : invitation à l’inscription pour un non-inscrit', async () => {
  rendreEcran(<E09MonDossier />)
  expect(await screen.findByText(/réservé aux étudiants inscrits/)).toBeTruthy()
})

test('E09 : suivi en trois étapes', async () => {
  rendreEcran(<E09MonDossier />, { inscrit: true })
  expect(await screen.findByText('Bail préparé')).toBeTruthy()
  expect(screen.getByLabelText('Étape 3, Bail, caution et état des lieux : en cours')).toBeTruthy()
})

test('E10 : signature OTP horodatée puis caution à payer', async () => {
  const api = creerClientBouchon({ inscrit: true })
  rendreEcran(<E10MonBail />, { api })
  fireEvent.press(await screen.findByText('Recevoir le code'))
  fireEvent.changeText(await screen.findByLabelText('Code reçu'), '000000')
  fireEvent.press(screen.getByText('Signer le bail'))
  expect(await screen.findByText(/2 essai\(s\) restant\(s\)/)).toBeTruthy()
  fireEvent.changeText(screen.getByLabelText('Code reçu'), '123456')
  fireEvent.press(screen.getByText('Signer le bail'))
  expect(await screen.findByText('Bail signé par les deux parties.')).toBeTruthy()
  expect(screen.getByText(/Signé par vous le/)).toBeTruthy()
  expect(screen.getByText(/Payer la caution/)).toBeTruthy()
})

test('E14 : critères publiés, création puis pièce requise avant dépôt', async () => {
  rendreEcran(<E14CiteUniversitaire />, { inscrit: true })
  expect(await screen.findByText(/Critères publiés/)).toBeTruthy()
  fireEvent.changeText(screen.getByLabelText('Matricule'), '21Y1234')
  fireEvent.press(screen.getByLabelText('Licence 2'))
  fireEvent.changeText(screen.getByLabelText('Éloignement du domicile familial (km)'), '300')
  fireEvent.press(screen.getByLabelText('Difficulté modérée'))
  fireEvent.press(screen.getByText('Créer ma candidature'))
  expect(await screen.findByText('À compléter')).toBeTruthy()
  fireEvent.press(screen.getByText('Déposer ma candidature'))
  expect(await screen.findByText('Ajoutez au moins une pièce justificative.')).toBeTruthy()
})

test('E01 : comparaison de 2 à 3 logements sur les champs publics (EF-24, EF-01)', async () => {
  rendreEcran(<E01Catalogue />, { connecte: false })
  await screen.findByText('6 logements')
  const boutons = screen.getAllByText('Comparer')
  fireEvent.press(boutons[0])
  fireEvent.press(boutons[1])
  fireEvent.press(boutons[2])
  expect(screen.getAllByText('Comparer')[0].props.accessibilityState?.disabled ?? true).toBeTruthy()
  fireEvent.press(screen.getByText('Voir la comparaison (3)'))
  expect(await screen.findByText('Comparaison')).toBeTruthy()
  expect(screen.getAllByText(/Loyer annuel/).length).toBeGreaterThan(0)
  // EF-01 : chaque ligne est « Libellé : valeur » ; aucune ligne verrouillée (le bandeau d'inscription mentionne l'adresse).
  expect(screen.queryByText(/^Adresse :/)).toBeNull()
  expect(screen.queryByText(/^Caution/)).toBeNull()
})

test('E01 puis E16 : alerte créée avec les filtres, listée puis supprimée (EF-24)', async () => {
  const { api } = rendreEcran(<E01Catalogue />, { inscrit: true })
  await screen.findByText('6 logements')
  fireEvent.press(screen.getByText('Créer une alerte avec ces filtres'))
  expect(await screen.findByText(/Choisissez au moins un campus/)).toBeTruthy()
  fireEvent.press(screen.getAllByLabelText('Studio')[0])
  fireEvent.press(screen.getByText('Créer une alerte avec ces filtres'))
  expect(await screen.findByText(/Alerte créée/)).toBeTruthy()
  expect(await api.listerAlertes()).toHaveLength(1)

  rendreEcran(<E16ProfilNotifications />, { api, inscrit: true })
  expect(await screen.findByText('Mes alertes')).toBeTruthy()
  fireEvent.press(await screen.findByLabelText(/Supprimer l’alerte/))
  await waitFor(async () => expect(await api.listerAlertes()).toHaveLength(0))
})

function remplirInscription(email: string) {
  fireEvent.changeText(screen.getByLabelText('Nom complet'), 'Aïcha Ndongo')
  fireEvent.changeText(screen.getByLabelText('Adresse e-mail'), email)
  fireEvent.changeText(screen.getByLabelText('Téléphone'), '677123456')
  fireEvent.changeText(screen.getByLabelText('Mot de passe'), 'motdepasse-solide')
  fireEvent.changeText(screen.getByLabelText('Confirmer le mot de passe'), 'motdepasse-solide')
}

test('C01 : un étudiant crée son compte sans administrateur, puis se connecte (EF-04)', async () => {
  const { auth } = rendreEcran(<C01CreerCompte />, { connecte: false })
  fireEvent.press(screen.getByText('Créer mon compte'))
  expect(await screen.findByText('Choisissez votre profil.')).toBeTruthy()
  expect(screen.getByText(/Numéro camerounais attendu/)).toBeTruthy()

  fireEvent.press(screen.getByLabelText('Je suis étudiant'))
  remplirInscription('aicha@exemple.cm')
  fireEvent.press(screen.getByText('Créer mon compte'))
  await waitFor(() => expect(auth.connexion).toHaveBeenCalled())
  expect(navigation.navigate).toHaveBeenCalledWith('Accueil', { screen: 'Catalogue' })
})

test('C01 : un bailleur est orienté vers le site web ; e-mail déjà pris refusé', async () => {
  rendreEcran(<C01CreerCompte />, { connecte: false })
  fireEvent.press(screen.getByLabelText('Je suis bailleur'))
  remplirInscription('deja@exemple.cm')
  fireEvent.press(screen.getByText('Créer mon compte'))
  expect(await screen.findByText('Un compte existe déjà avec cet e-mail.')).toBeTruthy()

  fireEvent.changeText(screen.getByLabelText('Adresse e-mail'), 'jean@exemple.cm')
  fireEvent.press(screen.getByText('Créer mon compte'))
  expect(await screen.findByText(/site web LogeCampus/)).toBeTruthy()
})

test('Connexion requise : lien vers la création de compte', async () => {
  rendreEcran(<E16ProfilNotifications />, { connecte: false })
  fireEvent.press(await screen.findByText('Créer un compte'))
  expect(navigation.navigate).toHaveBeenCalledWith('C01')
})

test('E16 : mode économie de données et centre de notifications', async () => {
  rendreEcran(<E16ProfilNotifications />)
  expect(await screen.findByText('Bail à signer')).toBeTruthy()
  fireEvent(screen.getByLabelText('Mode économie de données'), 'valueChange', true)
  expect(screen.getByLabelText('Mode économie de données').props.value).toBe(true)
  fireEvent.press(screen.getByText('Tout marquer comme lu'))
  await waitFor(() => expect(screen.queryByText('Tout marquer comme lu')).toBeNull())
  expect(screen.queryByText(/Retrait/)).toBeNull()
})
