// RG-02 : rappel « Aucun appel ni échange direct » près des actions de réservation et de paiement.
import { Text } from 'react-native'
import { useCouleurs } from '../theme'

export default function RappelSansContact() {
  const c = useCouleurs()
  return <Text style={{ color: c.texte, fontSize: 12, opacity: 0.8 }}>Aucun appel ni échange direct : tout passe par LogeCampus.</Text>
}
