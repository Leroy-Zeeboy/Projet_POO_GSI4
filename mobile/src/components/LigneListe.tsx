// Ligne de liste : titre, ligne de détails, pastille, action facultative (interfaces.md, section 5).
import { ReactNode } from 'react'
import { Pressable, Text, View } from 'react-native'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'
import type { Pastille } from '../utils/statuts'
import PastilleStatut from './PastilleStatut'

type Props = { titre: string; details?: string[]; pastille?: Pastille; onPress?: () => void; children?: ReactNode }

export default function LigneListe({ titre, details = [], pastille, onPress, children }: Props) {
  const c = useCouleurs()
  return (
    <Pressable
      onPress={onPress}
      disabled={!onPress}
      accessibilityRole={onPress ? 'button' : undefined}
      style={{ backgroundColor: c.surface, borderRadius: rayon, padding: 14, gap: 6, minHeight: zoneTactileMin }}
    >
      <Text style={{ color: c.texte, fontWeight: '700' }}>{titre}</Text>
      {details.map((ligne) => (
        <Text key={ligne} style={{ color: c.texte }}>
          {ligne}
        </Text>
      ))}
      {pastille ? <PastilleStatut pastille={pastille} /> : null}
      {children ? <View style={{ gap: 8 }}>{children}</View> : null}
    </Pressable>
  )
}
