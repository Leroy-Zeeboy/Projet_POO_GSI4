// Pastille de statut : même mot dans toute l'application (interfaces.md, section 5).
import { Text } from 'react-native'
import { COULEURS_TON, LIBELLES_STATUT, Pastille, Statut, tonDuStatut } from '../utils/statuts'

type Props = { statut: Statut; pastille?: undefined } | { pastille: Pastille; statut?: undefined }

export default function PastilleStatut(props: Props) {
  const { libelle, ton } = props.pastille ?? { libelle: LIBELLES_STATUT[props.statut], ton: tonDuStatut(props.statut) }
  const couleurs = COULEURS_TON[ton]
  return (
    <Text
      accessibilityRole="text"
      accessibilityLabel={`Statut : ${libelle}`}
      style={{
        alignSelf: 'flex-start',
        backgroundColor: couleurs.fond,
        color: couleurs.texte,
        borderRadius: 999,
        paddingHorizontal: 10,
        paddingVertical: 2,
        fontSize: 13,
        fontWeight: '600',
        overflow: 'hidden',
      }}
    >
      {libelle}
    </Text>
  )
}
