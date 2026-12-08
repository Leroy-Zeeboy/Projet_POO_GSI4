// Message de retour bref après une action : succès, erreur ou information, annoncé aux lecteurs d'écran.
import { Text } from 'react-native'
import { rayon } from '../theme'
import { COULEURS_TON } from '../utils/statuts'

export type Retour = { type: 'succes' | 'erreur' | 'information'; message: string }

export default function MessageRetour({ retour }: { retour: Retour | null }) {
  if (!retour) return null
  const ton = COULEURS_TON[retour.type === 'information' ? 'neutre' : retour.type]
  return (
    <Text
      accessibilityLiveRegion={retour.type === 'erreur' ? 'assertive' : 'polite'}
      style={{ backgroundColor: ton.fond, color: ton.texte, borderRadius: rayon, padding: 12, overflow: 'hidden' }}
    >
      {retour.message}
    </Text>
  )
}
