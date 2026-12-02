// E16 — ProfilNotifications (EF-62, 63). Spécification : documentation/interfaces.md
import { Text, View } from 'react-native'
import { couleurs } from '../theme'

export default function E16ProfilNotifications() {
  return (
    <View style={{ flex: 1, padding: 16, backgroundColor: couleurs.fond }}>
      <Text style={{ color: couleurs.texte, fontSize: 18, fontWeight: '600' }}>E16 — ProfilNotifications</Text>
      <Text style={{ color: couleurs.texte }}>Écran à implémenter.</Text>
    </View>
  )
}
