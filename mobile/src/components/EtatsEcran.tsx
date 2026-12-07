// États communs d'un écran : chargement, erreur (avec Réessayer), vide.
import { ActivityIndicator, Text, View } from 'react-native'
import { useCouleurs } from '../theme'
import Bouton from './Bouton'

export function Chargement({ message = 'Chargement…' }: { message?: string }) {
  const c = useCouleurs()
  return (
    <View accessibilityLiveRegion="polite" style={{ padding: 24, alignItems: 'center', gap: 8 }}>
      <ActivityIndicator color={c.vert} />
      <Text style={{ color: c.texte }}>{message}</Text>
    </View>
  )
}

export function Erreur({ message, onReessayer }: { message: string; onReessayer?: () => void }) {
  return (
    <View accessibilityLiveRegion="assertive" style={{ padding: 16, gap: 12 }}>
      <Text style={{ color: '#8A1C1C' }}>{message}</Text>
      {onReessayer ? <Bouton libelle="Réessayer" onPress={onReessayer} /> : null}
    </View>
  )
}

export function Vide({ titre, conseil, action }: { titre: string; conseil?: string; action?: { libelle: string; onPress: () => void } }) {
  const c = useCouleurs()
  return (
    <View style={{ padding: 24, gap: 8, alignItems: 'center' }}>
      <Text style={{ color: c.texte, fontWeight: '700', textAlign: 'center' }}>{titre}</Text>
      {conseil ? <Text style={{ color: c.texte, textAlign: 'center' }}>{conseil}</Text> : null}
      {action ? <Bouton libelle={action.libelle} onPress={action.onPress} variante="secondaire" /> : null}
    </View>
  )
}
