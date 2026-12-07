// Bouton d'action : zone tactile d'au moins 44 px, variante principale (vert) ou secondaire (contour).
import { ActivityIndicator, Pressable, Text } from 'react-native'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'

type Props = {
  libelle: string
  onPress: () => void
  variante?: 'principal' | 'secondaire'
  desactive?: boolean
  occupe?: boolean
  accessibilityHint?: string
}

export default function Bouton({ libelle, onPress, variante = 'principal', desactive, occupe, accessibilityHint }: Props) {
  const c = useCouleurs()
  const principal = variante === 'principal'
  const inactif = desactive || occupe
  return (
    <Pressable
      onPress={onPress}
      disabled={inactif}
      accessibilityRole="button"
      accessibilityState={{ disabled: !!inactif, busy: !!occupe }}
      accessibilityHint={accessibilityHint}
      style={({ pressed }) => ({
        minHeight: zoneTactileMin,
        borderRadius: rayon,
        paddingHorizontal: 16,
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: principal ? c.vert : 'transparent',
        borderWidth: principal ? 0 : 1,
        borderColor: c.vert,
        opacity: inactif ? 0.5 : pressed ? 0.8 : 1,
      })}
    >
      {occupe ? (
        <ActivityIndicator color={principal ? '#FFFFFF' : c.vert} />
      ) : (
        <Text style={{ color: principal ? '#FFFFFF' : c.vert, fontWeight: '600' }}>{libelle}</Text>
      )}
    </Pressable>
  )
}
