// Avis des locataires sur un logement et son bailleur (EF-08, RG-17). L'auteur n'est jamais affiché.
// Le dépôt est réservé au locataire ayant un bail avec ce bailleur : le serveur en décide (RG-17).
import { useState } from 'react'
import { Text, View } from 'react-native'
import { messageErreur } from '../api/erreurs'
import Bouton from './Bouton'
import ChampTexte from './ChampTexte'
import ChoixOptions from './ChoixOptions'
import { Chargement, Erreur } from './EtatsEcran'
import MessageRetour, { type Retour } from './MessageRetour'
import { useDonnees } from '../hooks/useDonnees'
import { useApi } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterDate } from '../utils/dates'

type Note = '1' | '2' | '3' | '4' | '5'
const NOTES: { valeur: Note; libelle: string }[] = (['5', '4', '3', '2', '1'] as Note[]).map((n) => ({ valeur: n, libelle: `${n} / 5` }))

const moyenne = (n: number | null) => (n === null ? '—' : n.toLocaleString('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 1 }))

export default function AvisLogement({ logementId }: { logementId: string }) {
  const api = useApi()
  const c = useCouleurs()
  const synthese = useDonnees(() => api.listerAvis(logementId), [api, logementId])
  const [note, setNote] = useState<Note>('4')
  const [commentaire, setCommentaire] = useState('')
  const [envoi, setEnvoi] = useState(false)
  const [retour, setRetour] = useState<Retour | null>(null)

  async function publier() {
    if (!commentaire.trim()) {
      setRetour({ type: 'erreur', message: 'Le commentaire est obligatoire.' })
      return
    }
    setEnvoi(true)
    try {
      await api.deposerAvis(logementId, Number(note), commentaire.trim())
      setRetour({ type: 'succes', message: 'Merci, votre avis est publié.' })
      setCommentaire('')
      await synthese.recharger()
    } catch (e) {
      setRetour({ type: 'erreur', message: messageErreur(e) })
    } finally {
      setEnvoi(false)
    }
  }

  return (
    <View style={{ gap: 8 }}>
      <Text accessibilityRole="header" style={{ color: c.texte, fontSize: 17, fontWeight: '700' }}>
        Avis des locataires
      </Text>
      {synthese.etat === 'chargement' ? <Chargement /> : null}
      {synthese.etat === 'erreur' ? <Erreur message={synthese.erreur} onReessayer={synthese.recharger} /> : null}
      {synthese.etat === 'pret' ? (
        <View style={{ gap: 6 }}>
          <Text style={{ color: c.texte, fontWeight: '600' }}>
            Logement : {moyenne(synthese.donnees.noteMoyenneLogement)} / 5 ({synthese.donnees.nombreAvisLogement} avis)
          </Text>
          <Text style={{ color: c.texte }}>
            Bailleur : {moyenne(synthese.donnees.noteMoyenneBailleur)} / 5 ({synthese.donnees.nombreAvisBailleur} avis)
          </Text>
          {synthese.donnees.avis.length === 0 ? <Text style={{ color: c.texte }}>Aucun avis pour ce logement.</Text> : null}
          {synthese.donnees.avis.map((a) => (
            <View key={a.id} style={{ gap: 2 }}>
              <Text style={{ color: c.texte }} accessibilityLabel={`${a.note} sur 5, locataire vérifié`}>
                {'★'.repeat(a.note)}{'☆'.repeat(5 - a.note)} · Locataire vérifié · {formaterDate(a.creeLe)}
              </Text>
              <Text style={{ color: c.texte }}>{a.commentaire}</Text>
            </View>
          ))}
        </View>
      ) : null}
      <Text style={{ color: c.texte, fontWeight: '600' }}>Donner mon avis</Text>
      <Text style={{ color: c.texte, fontSize: 13 }}>Réservé aux locataires ayant un bail avec ce bailleur. Aucun numéro de téléphone.</Text>
      <ChoixOptions etiquette="Note" options={NOTES} valeur={note} onChange={(v) => setNote(v ?? '4')} />
      <ChampTexte etiquette="Commentaire" valeur={commentaire} onChange={setCommentaire} multiligne longueurMax={500} />
      <MessageRetour retour={retour} />
      <Bouton libelle="Publier mon avis" onPress={publier} occupe={envoi} />
    </View>
  )
}
