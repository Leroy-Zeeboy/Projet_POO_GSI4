// E02 — Inscription (EF-02, 03). Spécification : documentation/interfaces.md
import { Text, View } from 'react-native'
import { couleurs } from '../theme'

export default function E02Inscription() {
  return (
    <View style={{ flex: 1, padding: 16, backgroundColor: couleurs.fond }}>
      <Text style={{ color: couleurs.texte, fontSize: 18, fontWeight: '600' }}>E02 — Inscription</Text>
      <Text style={{ color: couleurs.texte }}>Écran à implémenter.</Text>
    </View>
  )
}
