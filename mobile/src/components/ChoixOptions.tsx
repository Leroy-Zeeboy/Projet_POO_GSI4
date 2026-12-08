// Choix parmi quelques options (filtres, opérateur, créneau, période) : pastilles cliquables de 44 px.
import { Pressable, ScrollView, Text, View } from 'react-native'
import { useCouleurs, zoneTactileMin } from '../theme'

type Option<T extends string> = { valeur: T; libelle: string }

type Props<T extends string> = {
  etiquette: string
  options: Option<T>[]
  valeur: T | undefined
  onChange: (valeur: T | undefined) => void
  /** Permet de désélectionner (filtre facultatif). */
  facultatif?: boolean
  defilant?: boolean
}

export default function ChoixOptions<T extends string>({ etiquette, options, valeur, onChange, facultatif, defilant }: Props<T>) {
  const c = useCouleurs()
  const pastilles = options.map((option) => {
    const choisi = option.valeur === valeur
    return (
      <Pressable
        key={option.valeur}
        onPress={() => onChange(choisi && facultatif ? undefined : option.valeur)}
        accessibilityRole="radio"
        accessibilityState={{ selected: choisi }}
        accessibilityLabel={option.libelle}
        style={{
          minHeight: zoneTactileMin,
          paddingHorizontal: 14,
          borderRadius: 999,
          justifyContent: 'center',
          borderWidth: 1,
          borderColor: c.vert,
          backgroundColor: choisi ? c.vert : c.surface,
        }}
      >
        <Text style={{ color: choisi ? '#FFFFFF' : c.texte, fontWeight: choisi ? '700' : '400' }}>{option.libelle}</Text>
      </Pressable>
    )
  })
  return (
    <View style={{ gap: 6 }} accessibilityRole="radiogroup" accessibilityLabel={etiquette}>
      <Text style={{ color: c.texte, fontWeight: '600' }}>{etiquette}</Text>
      {defilant ? (
        <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={{ gap: 8 }}>
          {pastilles}
        </ScrollView>
      ) : (
        <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8 }}>{pastilles}</View>
      )}
    </View>
  )
}
