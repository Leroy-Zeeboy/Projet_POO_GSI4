// Champ avec validation : étiquette visible, message d'erreur annoncé (interfaces.md, section 5).
import { Text, TextInput, View, type KeyboardTypeOptions } from 'react-native'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'

type Props = {
  etiquette: string
  valeur: string
  onChange: (valeur: string) => void
  erreur?: string
  aide?: string
  clavier?: KeyboardTypeOptions
  multiligne?: boolean
  longueurMax?: number
  placeholder?: string
  obligatoire?: boolean
  /** Mot de passe : saisie masquée. */
  secret?: boolean
}

export default function ChampTexte({ etiquette, valeur, onChange, erreur, aide, clavier, multiligne, longueurMax, placeholder, obligatoire, secret }: Props) {
  const c = useCouleurs()
  return (
    <View style={{ gap: 4 }}>
      <Text style={{ color: c.texte, fontWeight: '600' }}>
        {etiquette}
        {obligatoire ? ' *' : ''}
      </Text>
      <TextInput
        accessibilityLabel={etiquette}
        accessibilityHint={obligatoire ? 'Champ obligatoire' : undefined}
        value={valeur}
        onChangeText={onChange}
        keyboardType={clavier}
        multiline={multiligne}
        maxLength={longueurMax}
        placeholder={placeholder}
        secureTextEntry={secret}
        autoCapitalize={secret || clavier === 'email-address' ? 'none' : undefined}
        placeholderTextColor="#6B7F75"
        style={{
          minHeight: multiligne ? zoneTactileMin * 2 : zoneTactileMin,
          borderRadius: rayon,
          borderWidth: 1,
          borderColor: erreur ? '#8A1C1C' : '#B8CFC2',
          backgroundColor: c.surface,
          color: c.texte,
          paddingHorizontal: 12,
          textAlignVertical: multiligne ? 'top' : 'center',
        }}
      />
      {aide && !erreur ? <Text style={{ color: c.texte, opacity: 0.75, fontSize: 12 }}>{aide}</Text> : null}
      {erreur ? (
        <Text accessibilityLiveRegion="polite" style={{ color: '#8A1C1C', fontSize: 13 }}>
          {erreur}
        </Text>
      ) : null}
    </View>
  )
}
