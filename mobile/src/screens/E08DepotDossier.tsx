// E08 — Dépôt de dossier (EF-28) : téléphone de contact de l'étudiant, date d'entrée souhaitée, message court.
// Le téléphone de l'étudiant n'est transmis qu'au bailleur de l'annonce ; l'étudiant ne reçoit jamais celui du bailleur (RG-02).
import { useState } from 'react'
import { Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import Bouton from '../components/Bouton'
import ChampTexte from '../components/ChampTexte'
import Ecran from '../components/Ecran'
import ExigeAcces from '../components/ExigeAcces'
import FenetreFlux, { type EtatFlux } from '../components/FenetreFlux'
import { useNav, useParams } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { normaliserNumero, validerDossier, type ErreursChamps } from '../utils/validation'

type Champ = 'contact' | 'dateEntree' | 'message'
const CHAMPS_SERVEUR: Record<string, Champ> = { contactEtudiant: 'contact', dateEntreeSouhaitee: 'dateEntree', message: 'message' }

export default function E08DepotDossier() {
  const { logementId, titre } = useParams<'E08'>()
  const nav = useNav()
  const api = useApi()
  const c = useCouleurs()
  const [contact, setContact] = useState('')
  const [dateEntree, setDateEntree] = useState('')
  const [message, setMessage] = useState('')
  const [erreurs, setErreurs] = useState<ErreursChamps<Champ>>({})
  const [fenetre, setFenetre] = useState(false)
  const [etat, setEtat] = useState<EtatFlux>('EN_ATTENTE')
  const [erreur, setErreur] = useState<string | undefined>()

  async function deposer() {
    const resultat = validerDossier({ contact, dateEntree, message })
    setErreurs(resultat)
    if (Object.keys(resultat).length) return
    setFenetre(true)
    setEtat('EN_ATTENTE')
    try {
      await api.deposerDossier({
        logementId,
        contactEtudiant: normaliserNumero(contact),
        dateEntreeSouhaitee: dateEntree,
        message: message.trim() || undefined,
      })
      setEtat('CONFIRME')
    } catch (e) {
      if (e instanceof ErreurApi && e.details.champs) {
        const parChamp: ErreursChamps<Champ> = {}
        Object.entries(e.details.champs).forEach(([cle, texte]) => {
          const champ = CHAMPS_SERVEUR[cle]
          if (champ) parChamp[champ] = texte
        })
        if (Object.keys(parChamp).length) {
          setErreurs(parChamp)
          setFenetre(false)
          return
        }
      }
      setErreur(messageErreur(e))
      setEtat('ECHEC')
    }
  }

  return (
    <Ecran titre={`Dossier : ${titre}`}>
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <View style={{ gap: 12 }}>
          <ChampTexte
            etiquette="Votre téléphone de contact"
            obligatoire
            valeur={contact}
            onChange={setContact}
            erreur={erreurs.contact}
            clavier="phone-pad"
            aide="Transmis au seul bailleur de cette annonce."
          />
          <ChampTexte
            etiquette="Date d’entrée souhaitée"
            obligatoire
            valeur={dateEntree}
            onChange={setDateEntree}
            erreur={erreurs.dateEntree}
            placeholder="AAAA-MM-JJ"
            clavier="numbers-and-punctuation"
          />
          <ChampTexte
            etiquette="Message au bailleur"
            valeur={message}
            onChange={setMessage}
            erreur={erreurs.message}
            multiligne
            longueurMax={500}
            aide={`${message.length}/500 caractères`}
          />
          <Bouton libelle="Déposer le dossier" onPress={deposer} />
        </View>
      </ExigeAcces>
      <FenetreFlux
        titre="Dépôt du dossier"
        ouverte={fenetre}
        etat={etat}
        messageErreur={erreur}
        onFermer={() => setFenetre(false)}
        onReessayer={deposer}
        confirmation={
          <View style={{ gap: 8 }}>
            <Text style={{ color: c.vert, fontWeight: '700' }}>Dossier transmis au bailleur.</Text>
            <Bouton
              libelle="Suivre mon dossier"
              onPress={() => {
                setFenetre(false)
                nav.navigate('Accueil', { screen: 'Dossier' })
              }}
            />
          </View>
        }
      />
    </Ecran>
  )
}
