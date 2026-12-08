// Bandeau de verrouillage du catalogue visiteur : invitation à l'inscription de 500 FCFA (EF-01, RG-01).
import { Text, View } from 'react-native'
import { rayon, useCouleurs } from '../theme'
import Bouton from './Bouton'

export default function BandeauVerrouillage({ onInscrire }: { onInscrire: () => void }) {
  const c = useCouleurs()
  return (
    <View style={{ backgroundColor: c.accent, borderRadius: rayon, padding: 14, gap: 8 }}>
      <Text style={{ color: '#152A22', fontWeight: '700' }}>Adresse, équipements, photos et caution verrouillés</Text>
      <Text style={{ color: '#152A22' }}>Inscrivez-vous une seule fois pour 500 FCFA (MTN MoMo ou Orange Money) pour voir les fiches complètes.</Text>
      <Bouton libelle="S’inscrire pour 500 FCFA" onPress={onInscrire} />
    </View>
  )
}
