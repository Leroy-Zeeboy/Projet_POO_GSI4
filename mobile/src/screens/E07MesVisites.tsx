// E07 — Mes visites (EF-25, EF-26) : visites à venir avec leur statut (en attente, confirmée, reportée, refusée).
import { View } from 'react-native'
import type { Visite } from '../api/types'
import Ecran from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import LigneListe from '../components/LigneListe'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { formaterDate } from '../utils/dates'
import { LIBELLES_CRENEAU, PASTILLE_VISITE } from '../utils/libelles'

function details(v: Visite): string[] {
  const lignes = [`${formaterDate(v.date)} · ${LIBELLES_CRENEAU[v.creneau]}`]
  if (v.statut === 'REPORTEE' && v.dateReportee) {
    lignes.push(`Nouvelle date : ${formaterDate(v.dateReportee)}${v.creneauReporte ? ` · ${LIBELLES_CRENEAU[v.creneauReporte]}` : ''}`)
  }
  return lignes
}

function Liste() {
  const api = useApi()
  const nav = useNav()
  const visites = useDonneesEcran(() => api.listerVisites(), [api])
  if (visites.etat === 'chargement') return <Chargement />
  if (visites.etat === 'erreur') return <Erreur message={visites.erreur} onReessayer={visites.recharger} />
  if (visites.donnees.length === 0) {
    return (
      <Vide
        titre="Aucune visite demandée."
        conseil="Ouvrez une fiche du catalogue pour demander une visite gratuite."
        action={{ libelle: 'Voir le catalogue', onPress: () => nav.navigate('Accueil', { screen: 'Catalogue' }) }}
      />
    )
  }
  return (
    <View style={{ gap: 12 }}>
      {visites.donnees.map((v) => (
        <LigneListe
          key={v.id}
          titre={v.titreLogement}
          details={details(v)}
          pastille={PASTILLE_VISITE[v.statut]}
          onPress={() => nav.navigate('E03', { logementId: v.logementId })}
        />
      ))}
    </View>
  )
}

export default function E07MesVisites() {
  const nav = useNav()
  return (
    <Ecran titre="Mes visites">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Liste />
      </ExigeAcces>
    </Ecran>
  )
}
