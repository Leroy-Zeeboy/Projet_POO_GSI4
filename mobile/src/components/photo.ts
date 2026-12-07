/** RG-15 : images uniquement, 5 Mo au plus ; le serveur revérifie le type réel et la taille. */
export const TAILLE_MAX_PHOTO_OCTETS = 5 * 1024 * 1024

export function photoAcceptee({ typeMime, taille }: { typeMime?: string | null; taille?: number | null }): string | null {
  if (typeMime && !typeMime.startsWith('image/')) return 'Seules les images sont acceptées.'
  if (taille && taille > TAILLE_MAX_PHOTO_OCTETS) return 'Photo trop lourde : 5 Mo au plus.'
  return null
}
