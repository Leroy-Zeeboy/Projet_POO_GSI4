// E15 — Favoris (EF-20) : logements marqués d'un cœur.
import { useState } from 'react'
import { View } from 'react-native'
import CarteLogement from '../components/CarteLogement'
import Ecran from '../components/Ecran'
import { Chargement, Erreur, Vide } from '../components/EtatsEcran'
import ExigeAcces from '../components/ExigeAcces'
import MessageRetour, { type Retour } from '../components/MessageRetour'
import { useDonneesEcran } from '../hooks/useDonneesEcran'
import { useNav } from '../navigation/types'
import { useApi } from '../services/Services'
import { messageErreur } from '../api/erreurs'
import { LIBELLES_TYPE } from '../utils/libelles'

function Liste() {
  const api = useApi()
  const nav = useNav()
  const favoris = useDonneesEcran(() => api.listerFavoris(), [api])
  const [retour, setRetour] = useState<Retour | null>(null)
  if (favoris.etat === 'chargement') return <Chargement />
  if (favoris.etat === 'erreur') return <Erreur message={favoris.erreur} onReessayer={favoris.recharger} />
  if (favoris.donnees.length === 0) {
    return (
      <Vide
        titre="Aucun favori."
        conseil="Touchez le cœur d’un logement du catalogue pour le retrouver ici."
        action={{ libelle: 'Voir le catalogue', onPress: () => nav.navigate('Accueil', { screen: 'Catalogue' }) }}
      />
    )
  }
  async function retirer(id: string) {
    const avant = favoris.donnees!
    favoris.modifier(avant.filter((f) => f.id !== id))
    try {
      await api.retirerFavori(id)
    } catch (e) {
      favoris.modifier(avant)
      setRetour({ type: 'erreur', message: messageErreur(e) })
    }
  }
  return (
    <View style={{ gap: 12 }}>
      <MessageRetour retour={retour} />
      {favoris.donnees.map((f) => (
        <CarteLogement
          key={f.id}
          titre={f.titre}
          type={LIBELLES_TYPE[f.type]}
          distanceMinutes={f.distanceMinutes}
          loyerMensuelFcfa={f.loyerMensuelFcfa}
          verifie={f.verifie}
          visiteDisponible={f.visiteDisponible}
          placesRestantes={f.placesRestantes}
          favori
          onBasculerFavori={() => retirer(f.id)}
          onOuvrir={() => nav.navigate('E03', { logementId: f.id })}
        />
      ))}
    </View>
  )
}

export default function E15Favoris() {
  const nav = useNav()
  return (
    <Ecran titre="Favoris">
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <Liste />
      </ExigeAcces>
    </Ecran>
  )
}
