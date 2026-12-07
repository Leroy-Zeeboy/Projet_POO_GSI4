// E05 — Mes paiements et réservations (EF-38, EF-30) : chaque transaction avec sa référence et son statut.
import { useState } from 'react'
import { View } from 'react-native'
import type { Paiement, Reservation } from '../api/types'
import Bouton from '../components/Bouton'
import Ecran, { Titre } from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import LigneListe from '../components/LigneListe'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi, usePreferences, useSession } from '../services/Services'
import { formaterFcfa } from '../utils/argent'
import { formaterDateHeure } from '../utils/dates'
import { LIBELLES_TYPE_PAIEMENT, PASTILLE_PAIEMENT, PASTILLE_RESERVATION } from '../utils/libelles'

function details(p: Paiement): string[] {
  return [
    `${formaterFcfa(p.montantFcfa)} · ${p.numeroPayeurMasque}`,
    `Le ${formaterDateHeure(p.creeLe)}`,
    p.quittanceNumero ? `Quittance n° ${p.quittanceNumero}` : p.referenceOperateur ? `Référence ${p.referenceOperateur}` : `Référence ${p.id.slice(0, 8)}`,
    ...(p.statut === 'ECHEC' && p.motifEchec ? [p.motifEchec] : []),
  ]
}

function Contenu() {
  const api = useApi()
  const { reseau } = usePreferences()
  const session = useSession()
  const nav = useNav()
  const taille = reseau.tailleDePage
  const [suiteEnCours, setSuiteEnCours] = useState(false)
  const donnees = useDonneesEcran(
    async () => {
      const [paiements, reservations] = await Promise.all([
        api.listerPaiements(0, taille),
        session.inscrit ? api.listerReservations() : Promise.resolve([] as Reservation[]),
      ])
      return { paiements, reservations }
    },
    [api, taille, session.inscrit],
  )

  if (donnees.etat === 'chargement') return <Chargement />
  if (donnees.etat === 'erreur') return <Erreur message={donnees.erreur} onReessayer={donnees.recharger} />
  const { paiements, reservations } = donnees.donnees

  async function voirPlus() {
    setSuiteEnCours(true)
    try {
      const suite = await api.listerPaiements(Math.floor(paiements.elements.length / taille), taille)
      donnees.modifier({ reservations, paiements: { ...suite, elements: [...paiements.elements, ...suite.elements] } })
    } catch {
      // La liste déjà affichée reste valable ; l'utilisateur peut réessayer.
    } finally {
      setSuiteEnCours(false)
    }
  }
  if (paiements.total === 0 && reservations.length === 0) {
    return <Vide titre="Aucun paiement ni réservation." action={{ libelle: 'Voir le catalogue', onPress: () => nav.navigate('Accueil', { screen: 'Catalogue' }) }} />
  }
  return (
    <View style={{ gap: 12 }}>
      {reservations.length ? <Titre>Réservations</Titre> : null}
      {reservations.map((r) => (
        <LigneListe
          key={r.id}
          titre={r.titreLogement}
          details={[`Caution ${formaterFcfa(r.cautionFcfa)}`, `Le ${formaterDateHeure(r.creeLe)}`]}
          pastille={PASTILLE_RESERVATION[r.statut]}
        />
      ))}
      <Titre>Transactions</Titre>
      {paiements.elements.map((p) => (
        <LigneListe key={p.id} titre={LIBELLES_TYPE_PAIEMENT[p.type]} details={details(p)} pastille={PASTILLE_PAIEMENT[p.statut]} />
      ))}
      {paiements.elements.length < paiements.total ? (
        <Bouton libelle="Voir plus" variante="secondaire" occupe={suiteEnCours} onPress={voirPlus} />
      ) : null}
    </View>
  )
}

export default function E05MesPaiements() {
  return (
    <Ecran titre="Mes paiements et réservations">
      <ExigeAcces niveau="connecte">
        <Contenu />
      </ExigeAcces>
    </Ecran>
  )
}
