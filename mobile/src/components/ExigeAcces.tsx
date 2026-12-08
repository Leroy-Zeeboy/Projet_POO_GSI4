// Garde d'accès : connexion requise, puis inscription confirmée pour les écrans réservés (RG-01).
import { ReactNode } from 'react'
import { Text, View } from 'react-native'
import { useNav } from '../navigation/types'
import { useSession } from '../services/Services'
import { useCouleurs } from '../theme'
import Bouton from './Bouton'
import { Chargement } from './EtatsEcran'

type Props = { niveau: 'connecte' | 'inscrit'; onInscrire?: () => void; children: ReactNode }

export default function ExigeAcces({ niveau, onInscrire, children }: Props) {
  const session = useSession()
  const nav = useNav()
  const c = useCouleurs()
  if (!session.connecte) {
    return (
      <View style={{ padding: 16, gap: 12 }}>
        <Text style={{ color: c.texte }}>Connectez-vous pour accéder à cet espace.</Text>
        {session.erreur ? <Text style={{ color: '#8A1C1C' }}>{session.erreur}</Text> : null}
        <Bouton libelle="Se connecter" onPress={session.connexion} />
        <Bouton libelle="Créer un compte" variante="secondaire" onPress={() => nav.navigate('C01')} />
      </View>
    )
  }
  if (!session.profil) return <Chargement message="Chargement du profil…" />
  if (niveau === 'inscrit' && !session.inscrit) {
    return (
      <View style={{ padding: 16, gap: 12 }}>
        <Text style={{ color: c.texte }}>Cet espace est réservé aux étudiants inscrits. L’inscription unique coûte 500 FCFA.</Text>
        {onInscrire ? <Bouton libelle="S’inscrire pour 500 FCFA" onPress={onInscrire} /> : null}
      </View>
    )
  }
  return <>{children}</>
}
