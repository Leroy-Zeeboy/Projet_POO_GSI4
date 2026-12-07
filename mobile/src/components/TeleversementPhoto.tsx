// Téléversement de photo (E13, E14) : aperçu, limite, erreur de type ou de taille (RG-15 : images, 5 Mo).
import * as ImagePicker from 'expo-image-picker'
import { useState } from 'react'
import { Image, Pressable, Text, View } from 'react-native'
import type { PhotoLocale } from '../api/types'
import { usePreferences } from '../services/Services'
import { rayon, useCouleurs, zoneTactileMin } from '../theme'
import Bouton from './Bouton'
import { photoAcceptee } from './photo'

type Props = { etiquette: string; photos: PhotoLocale[]; onChange: (photos: PhotoLocale[]) => void; maximum: number }

export default function TeleversementPhoto({ etiquette, photos, onChange, maximum }: Props) {
  const c = useCouleurs()
  const { reseau } = usePreferences()
  const [erreur, setErreur] = useState<string | null>(null)

  async function choisir() {
    setErreur(null)
    const autorisation = await ImagePicker.requestMediaLibraryPermissionsAsync()
    if (!autorisation.granted) return setErreur('Autorisez l’accès aux photos pour en joindre une.')
    const resultat = await ImagePicker.launchImageLibraryAsync({ mediaTypes: ['images'], quality: reseau.qualitePhoto })
    if (resultat.canceled) return
    const fichier = resultat.assets[0]
    const verification = photoAcceptee({ typeMime: fichier.mimeType, taille: fichier.fileSize })
    if (verification) return setErreur(verification)
    onChange([...photos, { uri: fichier.uri, nom: fichier.fileName ?? `photo-${photos.length + 1}.jpg`, typeMime: fichier.mimeType ?? 'image/jpeg' }])
  }

  return (
    <View style={{ gap: 8 }}>
      <Text style={{ color: c.texte, fontWeight: '600' }}>
        {etiquette} ({photos.length}/{maximum})
      </Text>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: 8 }}>
        {photos.map((photo, index) => (
          <Pressable
            key={photo.uri}
            onPress={() => onChange(photos.filter((_, i) => i !== index))}
            accessibilityRole="button"
            accessibilityLabel={`Retirer la photo ${index + 1}`}
            style={{ minWidth: zoneTactileMin, minHeight: zoneTactileMin }}
          >
            <Image source={{ uri: photo.uri }} style={{ width: 72, height: 72, borderRadius: rayon }} />
          </Pressable>
        ))}
      </View>
      {photos.length < maximum ? <Bouton libelle="Ajouter une photo" variante="secondaire" onPress={choisir} /> : null}
      {erreur ? <Text style={{ color: '#8A1C1C' }}>{erreur}</Text> : null}
    </View>
  )
}
