// E13 — Signaler un incident (EF-44, RG-13) : type, description, photo facultative. Locataire à bail actif seulement.
import { useState } from 'react'
import { Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { PhotoLocale, TypeIncident } from '../api/types'
import Bouton from '../components/Bouton'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import FenetreFlux, { type EtatFlux } from '../components/FenetreFlux'
import TeleversementPhoto from '../components/TeleversementPhoto'
import { useDonnees } from '../hooks/useDonnees'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { LIBELLES_TYPE_INCIDENT } from '../utils/libelles'

const LONGUEUR_MIN_DESCRIPTION = 5

function Formulaire() {
  const api = useApi()
  const nav = useNav()
  const c = useCouleurs()
  const baux = useDonnees(() => api.listerBaux(), [api])
  const [type, setType] = useState<TypeIncident | undefined>()
  const [description, setDescription] = useState('')
  const [photos, setPhotos] = useState<PhotoLocale[]>([])
  const [erreurs, setErreurs] = useState<{ type?: string; description?: string }>({})
  const [fenetre, setFenetre] = useState(false)
  const [etat, setEtat] = useState<EtatFlux>('EN_ATTENTE')
  const [erreur, setErreur] = useState<string | undefined>()

  if (baux.etat === 'chargement') return <Chargement />
  if (baux.etat === 'erreur') return <Erreur message={baux.erreur} onReessayer={baux.recharger} />
  const bail = baux.donnees.find((b) => b.statut === 'ACTIF' || b.statut === 'EN_RETARD')
  if (!bail) return <Vide titre="Aucun bail actif." conseil="Seul un locataire à bail actif peut signaler un incident." />

  async function envoyer() {
    const nouvelles = {
      type: type ? undefined : 'Choisissez le type d’incident.',
      description: description.trim().length >= LONGUEUR_MIN_DESCRIPTION ? undefined : 'Décrivez le problème (5 caractères au moins).',
    }
    setErreurs(nouvelles)
    if (nouvelles.type || nouvelles.description || !type) return
    setFenetre(true)
    setEtat('EN_ATTENTE')
    try {
      await api.signalerIncident({ type, description: description.trim(), photo: photos[0] })
      setEtat('CONFIRME')
    } catch (e) {
      if (e instanceof ErreurApi && e.details.champs?.description) {
        setErreurs({ description: e.details.champs.description })
        setFenetre(false)
        return
      }
      setErreur(messageErreur(e))
      setEtat('ECHEC')
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Text style={{ color: c.texte }}>Logement : {bail.titreLogement}</Text>
      <ChoixOptions
        etiquette="Type d’incident"
        valeur={type}
        onChange={setType}
        options={(Object.keys(LIBELLES_TYPE_INCIDENT) as TypeIncident[]).map((t) => ({ valeur: t, libelle: LIBELLES_TYPE_INCIDENT[t] }))}
      />
      {erreurs.type ? <Text style={{ color: '#8A1C1C' }}>{erreurs.type}</Text> : null}
      <ChampTexte etiquette="Description" obligatoire valeur={description} onChange={setDescription} erreur={erreurs.description} multiligne longueurMax={1000} />
      <TeleversementPhoto etiquette="Photo (facultative)" photos={photos} onChange={setPhotos} maximum={1} />
      <Bouton libelle="Envoyer le signalement" onPress={envoyer} />
      <FenetreFlux
        titre="Signalement"
        ouverte={fenetre}
        etat={etat}
        messageErreur={erreur}
        onFermer={() => setFenetre(false)}
        onReessayer={envoyer}
        confirmation={
          <View style={{ gap: 8 }}>
            <Text style={{ color: c.vert, fontWeight: '700' }}>Signalement envoyé. Le bailleur est averti.</Text>
            <Bouton
              libelle="Suivre mes incidents"
              onPress={() => {
                setFenetre(false)
                nav.navigate('E12')
              }}
            />
          </View>
        }
      />
    </View>
  )
}

export default function E13SignalerIncident() {
  const nav = useNav()
  return (
    <Ecran titre="Signaler un incident">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Formulaire />
      </ExigeAcces>
    </Ecran>
  )
}
