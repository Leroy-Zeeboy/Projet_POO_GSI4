// Carte logement (E01, E15). Version visiteur : ni adresse, ni équipements, ni caution (EF-01),
// et jamais de coordonnée du bailleur (RG-02).
import { Pressable, Text, View } from 'react-native'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'
import { formaterFcfa, loyerAnnuel } from '../utils/argent'

type Props = {
  titre: string
  type: string
  distanceMinutes: number
  loyerMensuelFcfa: number
  verifie: boolean
  annuel?: boolean
  visiteDisponible?: boolean
  placesRestantes?: number
  /** Absent : pas de cœur (visiteur). */
  favori?: boolean
  onBasculerFavori?: () => void
  onOuvrir?: () => void
}

export default function CarteLogement(props: Props) {
  const c = useCouleurs()
  const montant = props.annuel ? loyerAnnuel(props.loyerMensuelFcfa) : props.loyerMensuelFcfa
  const badges = [
    props.verifie && 'Vérifié',
    props.visiteDisponible && 'Visite disponible',
    props.placesRestantes !== undefined &&
      `${props.placesRestantes} ${props.placesRestantes > 1 ? 'places restantes' : 'place restante'}`,
  ].filter(Boolean) as string[]

  return (
    <Pressable
      onPress={props.onOuvrir}
      accessibilityRole="button"
      style={{ backgroundColor: c.surface, borderRadius: rayon, padding: 16, gap: 4, minHeight: zoneTactileMin }}
    >
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <Text style={{ color: c.texte, fontSize: 16, fontWeight: '700', flex: 1 }}>{props.titre}</Text>
        {props.favori !== undefined && (
          <Pressable
            onPress={props.onBasculerFavori}
            accessibilityRole="button"
            accessibilityLabel={props.favori ? 'Retirer des favoris' : 'Ajouter aux favoris'}
            style={{ minWidth: zoneTactileMin, minHeight: zoneTactileMin, alignItems: 'center', justifyContent: 'center' }}
          >
            <Text style={{ color: c.vert, fontSize: 22 }}>{props.favori ? '♥' : '♡'}</Text>
          </Pressable>
        )}
      </View>
      <Text style={{ color: c.texte }}>
        {props.type} · {props.distanceMinutes} min du campus
      </Text>
      <Text style={{ color: c.texte }}>
        <Text style={{ fontWeight: '700' }}>{formaterFcfa(montant)}</Text> / {props.annuel ? 'an' : 'mois'}
      </Text>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 6 }}>
        {badges.map((badge) => (
          <Text
            key={badge}
            style={{ backgroundColor: c.fond, color: c.vertFonce, borderRadius: 999, paddingHorizontal: 8, fontSize: 12 }}
          >
            {badge}
          </Text>
        ))}
      </View>
    </Pressable>
  )
}
