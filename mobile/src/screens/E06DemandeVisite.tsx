// E06 — Demande de visite gratuite (EF-25, RG-04) : date à partir d'aujourd'hui et créneau parmi quatre plages.
import { useMemo, useState } from 'react'
import { Text, View } from 'react-native'
import { ErreurApi, messageErreur } from '../api/erreurs'
import type { Creneau } from '../api/types'
import Bouton from '../components/Bouton'
import ChoixOptions from '../components/ChoixOptions'
import Ecran from '../components/Ecran'
import ExigeAcces from '../components/ExigeAcces'
import FenetreFlux, { type EtatFlux } from '../components/FenetreFlux'
import { useNav, useParams } from '../navigation/types'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { ajouterJours, aujourdhuiDouala, formaterDate } from '../utils/dates'
import { LIBELLES_CRENEAU } from '../utils/libelles'
import { dateVisiteValide } from '../utils/validation'

const JOURS_PROPOSES = 21

export default function E06DemandeVisite() {
  const { logementId, titre } = useParams<'E06'>()
  const nav = useNav()
  const api = useApi()
  const c = useCouleurs()
  const dates = useMemo(() => {
    const debut = aujourdhuiDouala()
    return Array.from({ length: JOURS_PROPOSES }, (_, i) => ajouterJours(debut, i))
  }, [])
  const [date, setDate] = useState<string | undefined>()
  const [creneau, setCreneau] = useState<Creneau | undefined>()
  const [erreurDate, setErreurDate] = useState<string | undefined>()
  const [erreurCreneau, setErreurCreneau] = useState<string | undefined>()
  const [etat, setEtat] = useState<EtatFlux>('EN_ATTENTE')
  const [message, setMessage] = useState<string | undefined>()
  const [fenetre, setFenetre] = useState(false)

  async function envoyer() {
    const dateOk = !!date && dateVisiteValide(date)
    setErreurDate(dateOk ? undefined : 'Choisissez une date à partir d’aujourd’hui.')
    setErreurCreneau(creneau ? undefined : 'Choisissez un créneau.')
    if (!dateOk || !creneau || !date) return
    setFenetre(true)
    setEtat('EN_ATTENTE')
    try {
      await api.demanderVisite({ logementId, date, creneau })
      setEtat('CONFIRME')
    } catch (e) {
      if (e instanceof ErreurApi && e.details.champs?.date) {
        setFenetre(false)
        setErreurDate(e.details.champs.date)
        return
      }
      setMessage(messageErreur(e))
      setEtat('ECHEC')
    }
  }

  return (
    <Ecran titre={`Visite : ${titre}`}>
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <View style={{ gap: 12 }}>
          <Text style={{ color: c.texte }}>La visite est gratuite. Ne versez jamais d’argent en dehors de l’application.</Text>
          <ChoixOptions
            etiquette="Date"
            defilant
            valeur={date}
            onChange={setDate}
            options={dates.map((d) => ({ valeur: d, libelle: formaterDate(d) }))}
          />
          {erreurDate ? <Text style={{ color: '#8A1C1C' }}>{erreurDate}</Text> : null}
          <ChoixOptions
            etiquette="Créneau"
            valeur={creneau}
            onChange={setCreneau}
            options={(Object.keys(LIBELLES_CRENEAU) as Creneau[]).map((cr) => ({ valeur: cr, libelle: LIBELLES_CRENEAU[cr] }))}
          />
          {erreurCreneau ? <Text style={{ color: '#8A1C1C' }}>{erreurCreneau}</Text> : null}
          <Bouton libelle="Demander la visite" onPress={envoyer} />
        </View>
      </ExigeAcces>
      <FenetreFlux
        titre="Demande de visite"
        ouverte={fenetre}
        etat={etat}
        messageErreur={message}
        onFermer={() => setFenetre(false)}
        onReessayer={envoyer}
        confirmation={
          <View style={{ gap: 8 }}>
            <Text style={{ color: c.vert, fontWeight: '700' }}>Demande envoyée. Le bailleur va confirmer, reporter ou refuser.</Text>
            <Bouton
              libelle="Voir mes visites"
              onPress={() => {
                setFenetre(false)
                nav.navigate('Accueil', { screen: 'Visites' })
              }}
            />
          </View>
        }
      />
    </Ecran>
  )
}
