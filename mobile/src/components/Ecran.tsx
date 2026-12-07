// Gabarit d'un écran : fond de la charte, défilement, en-tête de statut du profil (EF-03).
import { ReactNode } from 'react'
import { RefreshControl, ScrollView, Text, View } from 'react-native'
import { useSession } from '../services/Services'
import { useCouleurs } from '../theme'
import { PASTILLE_INSCRIPTION } from '../utils/libelles'
import PastilleStatut from './PastilleStatut'

type Props = { titre?: string; children: ReactNode; onActualiser?: () => void; actualisation?: boolean; defilant?: boolean }

export function EnTeteStatut() {
  const session = useSession()
  const c = useCouleurs()
  if (!session.connecte || !session.profil) return null
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', gap: 8 }}>
      <Text style={{ color: c.texte }} numberOfLines={1}>
        {session.profil.nomComplet}
      </Text>
      <PastilleStatut pastille={PASTILLE_INSCRIPTION[session.profil.statutInscription]} />
    </View>
  )
}

export function Titre({ children }: { children: ReactNode }) {
  const c = useCouleurs()
  return (
    <Text accessibilityRole="header" style={{ color: c.texte, fontSize: 18, fontWeight: '700' }}>
      {children}
    </Text>
  )
}

export default function Ecran({ titre, children, onActualiser, actualisation = false, defilant = true }: Props) {
  const c = useCouleurs()
  const contenu = (
    <>
      <EnTeteStatut />
      {titre ? <Titre>{titre}</Titre> : null}
      {children}
    </>
  )
  if (!defilant) return <View style={{ flex: 1, padding: 16, gap: 12, backgroundColor: c.fond }}>{contenu}</View>
  return (
    <ScrollView
      style={{ flex: 1, backgroundColor: c.fond }}
      contentContainerStyle={{ padding: 16, gap: 12 }}
      keyboardShouldPersistTaps="handled"
      refreshControl={onActualiser ? <RefreshControl refreshing={actualisation} onRefresh={onActualiser} /> : undefined}
    >
      {contenu}
    </ScrollView>
  )
}
