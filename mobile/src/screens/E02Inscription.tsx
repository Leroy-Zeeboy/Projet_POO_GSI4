// E02 — Inscription 500 FCFA (EF-02, EF-03, RG-01, RG-09).
// Le statut « Étudiant inscrit » ne s'obtient que sur confirmation de l'opérateur ; un échec laisse tout verrouillé.
import { useEffect, useState } from 'react'
import { Text, View } from 'react-native'
import type { Operateur } from '../api/types'
import Bouton from '../components/Bouton'
import CarteMontant from '../components/CarteMontant'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran from '../components/Ecran'
import ExigeAcces from '../components/ExigeAcces'
import FenetreFlux from '../components/FenetreFlux'
import { useNav } from '../navigation/types'
import { useFluxPaiement } from '../paiement/useFluxPaiement'
import { useSession } from '../services/Services'
import { useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { formaterDateHeure } from '../utils/dates'
import { LIBELLES_OPERATEUR } from '../utils/libelles'
import { normaliserNumero, validerInscription } from '../utils/validation'

const MONTANT_AFFICHE_FCFA = 500

export default function E02Inscription() {
  const nav = useNav()
  const session = useSession()
  const c = useCouleurs()
  const flux = useFluxPaiement()
  const [nomComplet, setNom] = useState(session.profil?.nomComplet ?? '')
  const [numero, setNumero] = useState('')
  const [operateur, setOperateur] = useState<Operateur>('MTN')
  const [erreurs, setErreurs] = useState<ReturnType<typeof validerInscription>>({})
  const [fenetre, setFenetre] = useState(false)

  useEffect(() => {
    if (session.profil?.nomComplet && !nomComplet) setNom(session.profil.nomComplet)
  }, [session.profil?.nomComplet, nomComplet])

  // Paiement confirmé : nouveau jeton (rôle ETUDIANT_INSCRIT) et profil à jour.
  useEffect(() => {
    if (flux.etat === 'CONFIRME') session.actualiser({ jeton: true })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [flux.etat])

  function ouvrirConfirmation() {
    const resultat = validerInscription({ nomComplet, numero })
    setErreurs(resultat)
    if (Object.keys(resultat).length === 0) {
      flux.reinitialiser()
      setFenetre(true)
    }
  }

  const payer = () => flux.lancer({ type: 'INSCRIPTION', operateur, numeroPayeur: normaliserNumero(numero), nomComplet: nomComplet.trim() })

  const profil = session.profil

  return (
    <Ecran titre="Inscription étudiante">
      <ExigeAcces niveau="connecte">
        {profil?.statutInscription === 'INSCRIT' && !fenetre ? (
          <View style={{ gap: 12 }}>
            <Text style={{ color: c.texte }}>Vous êtes inscrit : les fiches complètes sont débloquées.</Text>
            {profil.recuNumero ? <Text style={{ color: c.texte, fontWeight: '700' }}>Reçu n° {profil.recuNumero}</Text> : null}
            {profil.inscritLe ? <Text style={{ color: c.texte }}>Inscrit le {formaterDateHeure(profil.inscritLe)}</Text> : null}
            <Bouton libelle="Voir le catalogue" onPress={() => nav.navigate('Accueil', { screen: 'Catalogue' })} />
          </View>
        ) : (
          <View style={{ gap: 12 }}>
            <CarteMontant libelle="Inscription unique" montantFcfa={MONTANT_AFFICHE_FCFA} />
            <Text style={{ color: c.texte }}>
              Elle débloque l’adresse, les équipements, les photos et la caution des logements. Elle ne donne aucun contact du bailleur.
            </Text>
            {profil?.statutInscription === 'PAIEMENT_EN_ATTENTE' ? (
              <Text style={{ color: c.texte }}>Un paiement d’inscription est en attente de confirmation.</Text>
            ) : null}
            <ChampTexte etiquette="Nom complet" obligatoire valeur={nomComplet} onChange={setNom} erreur={erreurs.nomComplet} longueurMax={120} />
            <ChampTexte
              etiquette="Numéro Mobile Money"
              obligatoire
              valeur={numero}
              onChange={setNumero}
              erreur={erreurs.numero}
              clavier="phone-pad"
              placeholder="677 12 34 56"
            />
            <ChoixOptions
              etiquette="Opérateur"
              valeur={operateur}
              onChange={(v) => v && setOperateur(v)}
              options={(Object.keys(LIBELLES_OPERATEUR) as Operateur[]).map((o) => ({ valeur: o, libelle: LIBELLES_OPERATEUR[o] }))}
            />
            <Bouton libelle="Payer 500 FCFA" onPress={ouvrirConfirmation} />
          </View>
        )}
      </ExigeAcces>

      <FenetreFlux
        titre="Paiement de l’inscription"
        ouverte={fenetre}
        etat={flux.etat}
        messageErreur={flux.erreur}
        onFermer={() => setFenetre(false)}
        onReessayer={payer}
        confirmation={
          <View style={{ gap: 8 }}>
            <Text style={{ color: c.vert, fontWeight: '700' }}>Paiement confirmé. Vous êtes inscrit.</Text>
            {flux.paiement?.quittanceNumero ? <Text style={{ color: c.texte }}>Reçu n° {flux.paiement.quittanceNumero}</Text> : null}
            <Bouton
              libelle="Voir les fiches complètes"
              onPress={() => {
                setFenetre(false)
                nav.navigate('Accueil', { screen: 'Catalogue' })
              }}
            />
          </View>
        }
      >
        <View style={{ gap: 6 }}>
          <Text style={{ color: c.texte }}>Moyen : {LIBELLES_OPERATEUR[operateur]}</Text>
          <Text style={{ color: c.texte }}>Numéro : {normaliserNumero(numero)}</Text>
          <Text style={{ color: c.texte, fontWeight: '700' }}>Montant : {formaterFcfa(MONTANT_AFFICHE_FCFA)}</Text>
          <Text style={{ color: c.texte }}>Validez ensuite le paiement sur votre téléphone.</Text>
          <Bouton libelle="Confirmer le paiement" onPress={payer} />
        </View>
      </FenetreFlux>
    </Ecran>
  )
}
