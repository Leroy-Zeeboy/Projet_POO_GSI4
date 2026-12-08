// C01 — Créer un compte (EF-04, EF-05) : en libre-service, sans intervention de l'administrateur.
// L'étudiant se connecte ensuite par Keycloak ; le bailleur dépose ses pièces sur le site web (espace bailleur).
import { useState } from 'react'
import { Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { ProfilInscription } from '../api/types'
import Bouton from '../components/Bouton'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran, { Titre } from '../components/Ecran'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import { useNav } from '../navigation/types'
import { useApi, useSession } from '../services/Services'
import { useCouleurs } from '../theme'

const PROFILS: { valeur: ProfilInscription; libelle: string }[] = [
  { valeur: 'ETUDIANT', libelle: 'Je suis étudiant' },
  { valeur: 'BAILLEUR', libelle: 'Je suis bailleur' },
]

type Champs = Partial<Record<'profil' | 'nomComplet' | 'email' | 'telephoneInscription' | 'motDePasse' | 'confirmation', string>>

export default function C01CreerCompte() {
  const api = useApi()
  const session = useSession()
  const nav = useNav()
  const c = useCouleurs()
  const [profil, setProfil] = useState<ProfilInscription | undefined>()
  const [nomComplet, setNomComplet] = useState('')
  const [email, setEmail] = useState('')
  const [telephone, setTelephone] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [erreurs, setErreurs] = useState<Champs>({})
  const [envoi, setEnvoi] = useState(false)
  const [retour, setRetour] = useState<Retour | null>(null)

  function controler(): Champs {
    const e: Champs = {}
    if (!profil) e.profil = 'Choisissez votre profil.'
    if (nomComplet.trim().length < 3) e.nomComplet = 'Le nom complet est obligatoire (3 caractères au moins).'
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email.trim())) e.email = 'Adresse e-mail invalide.'
    if (!/^(237)?6\d{8}$/.test(telephone.replace(/\s/g, ''))) e.telephoneInscription = 'Numéro camerounais attendu (6XXXXXXXX).'
    if (motDePasse.length < 10) e.motDePasse = 'Le mot de passe compte 10 caractères au moins.'
    else if (motDePasse.toLowerCase() === email.trim().toLowerCase()) e.motDePasse = 'Le mot de passe doit être différent de l’e-mail.'
    if (confirmation !== motDePasse) e.confirmation = 'Les deux mots de passe diffèrent.'
    return e
  }

  async function creer() {
    setRetour(null)
    const e = controler()
    setErreurs(e)
    if (Object.keys(e).length || !profil) return
    setEnvoi(true)
    try {
      await api.creerCompte({ profil, nomComplet: nomComplet.trim(), email: email.trim(), telephoneInscription: telephone.replace(/\s/g, ''), motDePasse })
      if (profil === 'BAILLEUR') {
        setRetour({
          type: 'succes',
          message: 'Compte bailleur créé. Déposez vos pièces sur le site web LogeCampus (espace bailleur), avec votre e-mail et ce mot de passe.',
        })
      } else {
        await session.connexion()
        nav.navigate('Accueil', { screen: 'Catalogue' })
      }
    } catch (err) {
      if (err instanceof ErreurApi && err.status === 400 && err.details.champs && Object.keys(err.details.champs).length) setErreurs(err.details.champs as Champs)
      else setRetour({ type: 'erreur', message: messageErreur(err) })
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <Ecran>
      <View style={{ gap: 12 }}>
        <Titre>Créer un compte</Titre>
        <Text style={{ color: c.texte }}>Gratuit et immédiat. Votre numéro n’est jamais montré aux autres utilisateurs.</Text>
        <ChoixOptions etiquette="Profil" options={PROFILS} valeur={profil} onChange={setProfil} />
        {erreurs.profil ? <Text style={{ color: '#8A1C1C', fontWeight: '600' }}>{erreurs.profil}</Text> : null}
        <ChampTexte etiquette="Nom complet" valeur={nomComplet} onChange={setNomComplet} erreur={erreurs.nomComplet} obligatoire />
        <ChampTexte etiquette="Adresse e-mail" valeur={email} onChange={setEmail} clavier="email-address" erreur={erreurs.email} aide="Elle sert d’identifiant de connexion." obligatoire />
        <ChampTexte etiquette="Téléphone" valeur={telephone} onChange={setTelephone} clavier="phone-pad" placeholder="6XXXXXXXX" erreur={erreurs.telephoneInscription} obligatoire />
        <ChampTexte etiquette="Mot de passe" valeur={motDePasse} onChange={setMotDePasse} secret erreur={erreurs.motDePasse} aide="10 caractères au moins, différent de l’e-mail." obligatoire />
        <ChampTexte etiquette="Confirmer le mot de passe" valeur={confirmation} onChange={setConfirmation} secret erreur={erreurs.confirmation} obligatoire />
        <MessageRetour retour={retour} />
        <Bouton libelle="Créer mon compte" onPress={creer} occupe={envoi} />
        <Bouton libelle="J’ai déjà un compte : se connecter" variante="secondaire" onPress={session.connexion} />
      </View>
    </Ecran>
  )
}
