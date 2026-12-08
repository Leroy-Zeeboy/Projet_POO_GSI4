// E12 — Incidents (EF-45, EF-46, EF-48, RG-13) : statut, réponse du bailleur, confirmation de la résolution ou réouverture.
import { useState } from 'react'
import { View } from 'react-native'
import { messageErreur } from '../api/erreurs'
import type { Incident } from '../api/types'
import Bouton from '../components/Bouton'
import Ecran from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ChampTexte from '../components/ChampTexte'
import ExigeAcces from '../components/ExigeAcces'
import LigneListe from '../components/LigneListe'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { formaterDateHeure } from '../utils/dates'
import { LIBELLES_TYPE_INCIDENT, PASTILLE_INCIDENT } from '../utils/libelles'

function Liste() {
  const api = useApi()
  const nav = useNav()
  const incidents = useDonneesEcran(() => api.listerIncidents(), [api])
  const [retour, setRetour] = useState<Retour | null>(null)
  const [occupe, setOccupe] = useState<string | null>(null)
  const [reouverture, setReouverture] = useState<string | null>(null)
  const [motif, setMotif] = useState('')
  const [erreurMotif, setErreurMotif] = useState<string | undefined>()

  if (incidents.etat === 'chargement') return <Chargement />
  if (incidents.etat === 'erreur') return <Erreur message={incidents.erreur} onReessayer={incidents.recharger} />

  async function agir(incident: Incident, action: 'confirmer' | 'rouvrir') {
    if (action === 'rouvrir' && motif.trim().length < 2) return setErreurMotif('Indiquez ce qui ne va pas.')
    setErreurMotif(undefined)
    setOccupe(incident.id)
    setRetour(null)
    try {
      const nouveau = action === 'confirmer' ? await api.confirmerResolution(incident.id) : await api.rouvrirIncident(incident.id, motif.trim())
      incidents.modifier(incidents.donnees!.map((i) => (i.id === nouveau.id ? nouveau : i)))
      setReouverture(null)
      setMotif('')
      setRetour({ type: 'succes', message: action === 'confirmer' ? 'Merci, la résolution est confirmée.' : 'Incident rouvert. Le bailleur est averti.' })
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setOccupe(null)
    }
  }

  return (
    <View style={{ gap: 12 }}>
      <Bouton libelle="Signaler un incident" onPress={() => nav.navigate('E13')} />
      <MessageRetour retour={retour} />
      {incidents.donnees.length === 0 ? <Vide titre="Aucun incident signalé." /> : null}
      {incidents.donnees.map((i) => (
        <LigneListe
          key={i.id}
          titre={LIBELLES_TYPE_INCIDENT[i.type]}
          details={[
            i.description,
            `Signalé le ${formaterDateHeure(i.dateSignalement)}`,
            ...(i.reponseBailleur ? [`Réponse du bailleur : ${i.reponseBailleur}`] : []),
            ...(i.dateIntervention ? [`Intervention prévue le ${formaterDateHeure(i.dateIntervention)}`] : []),
          ]}
          pastille={PASTILLE_INCIDENT[i.statut]}
        >
          {i.statut === 'RESOLU' ? (
            <>
              <Bouton libelle="Confirmer la résolution" onPress={() => agir(i, 'confirmer')} occupe={occupe === i.id} />
              {reouverture === i.id ? (
                <>
                  <ChampTexte etiquette="Ce qui ne va pas" valeur={motif} onChange={setMotif} erreur={erreurMotif} multiligne longueurMax={500} />
                  <Bouton libelle="Rouvrir l’incident" variante="secondaire" onPress={() => agir(i, 'rouvrir')} occupe={occupe === i.id} />
                </>
              ) : (
                <Bouton libelle="Le problème persiste" variante="secondaire" onPress={() => setReouverture(i.id)} desactive={occupe === i.id} />
              )}
            </>
          ) : null}
        </LigneListe>
      ))}
    </View>
  )
}

export default function E12Incidents() {
  const nav = useNav()
  return (
    <Ecran titre="Incidents">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Liste />
      </ExigeAcces>
    </Ecran>
  )
}
