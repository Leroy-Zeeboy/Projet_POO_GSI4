// Carte montant (paiements, solde) : montants en FCFA entiers.
import { Text, View } from 'react-native'
import { rayon, useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'

export default function CarteMontant({ libelle, montantFcfa }: { libelle: string; montantFcfa: number }) {
  const c = useCouleurs()
  return (
    <View style={{ backgroundColor: c.surface, borderRadius: rayon, padding: 16 }}>
      <Text style={{ color: c.texte }}>{libelle}</Text>
      <Text style={{ color: c.vert, fontSize: 24, fontWeight: '700' }}>{formaterFcfa(montantFcfa)}</Text>
    </View>
  )
}
