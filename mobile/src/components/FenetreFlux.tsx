// Fenêtre de flux (inscription, paiement, visite, dossier, incident) : saisie, en attente, échec, confirmé.
// Le bouton retour d'Android ferme la fenêtre (onRequestClose).
import { ReactNode } from 'react'
import { ActivityIndicator, Modal, Pressable, Text, View } from 'react-native'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'

export type EtatFlux = 'SAISIE' | 'EN_ATTENTE' | 'ECHEC' | 'CONFIRME'

type Props = {
  titre: string
  ouverte: boolean
  etat?: EtatFlux
  messageErreur?: string
  onFermer: () => void
  onReessayer?: () => void
  children?: ReactNode
  confirmation?: ReactNode
}

export default function FenetreFlux({
  titre,
  ouverte,
  etat = 'SAISIE',
  messageErreur = 'L’opération a échoué. Aucun montant n’a été encaissé.',
  onFermer,
  onReessayer,
  children,
  confirmation,
}: Props) {
  const c = useCouleurs()
  const bouton = { minHeight: zoneTactileMin, borderRadius: rayon, alignItems: 'center' as const, justifyContent: 'center' as const }

  return (
    <Modal visible={ouverte} transparent animationType="slide" onRequestClose={onFermer}>
      <View style={{ flex: 1, justifyContent: 'flex-end', backgroundColor: 'rgba(0,0,0,0.4)' }}>
        <View accessibilityViewIsModal style={{ backgroundColor: c.surface, padding: 20, gap: 12, borderTopLeftRadius: rayon, borderTopRightRadius: rayon }}>
          <Text accessibilityRole="header" style={{ color: c.texte, fontSize: 18, fontWeight: '700' }}>{titre}</Text>
          {etat === 'SAISIE' && children}
          {etat === 'EN_ATTENTE' && (
            <View accessibilityLiveRegion="polite" style={{ flexDirection: 'row', gap: 8, alignItems: 'center' }}>
              <ActivityIndicator color={c.vert} />
              <Text style={{ color: c.texte }}>En attente de confirmation…</Text>
            </View>
          )}
          {etat === 'ECHEC' && (
            <View accessibilityLiveRegion="assertive" style={{ gap: 8 }}>
              <Text style={{ color: '#8A1C1C' }}>{messageErreur}</Text>
              {onReessayer && (
                <Pressable onPress={onReessayer} accessibilityRole="button" style={{ ...bouton, backgroundColor: c.vert }}>
                  <Text style={{ color: '#FFFFFF', fontWeight: '600' }}>Réessayer</Text>
                </Pressable>
              )}
            </View>
          )}
          {etat === 'CONFIRME' && (confirmation ?? <Text style={{ color: c.vert, fontWeight: '600' }}>Confirmé.</Text>)}
          <Text style={{ color: c.texte, fontSize: 12, opacity: 0.8 }}>
            Aucun appel ni échange direct : tout passe par LogeCampus.
          </Text>
          <Pressable onPress={onFermer} accessibilityRole="button" style={{ ...bouton, borderWidth: 1, borderColor: c.texte }}>
            <Text style={{ color: c.texte }}>Fermer</Text>
          </Pressable>
        </View>
      </View>
    </Modal>
  )
}
