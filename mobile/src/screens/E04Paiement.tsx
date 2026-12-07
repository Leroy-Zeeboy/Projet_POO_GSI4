// E04 — Paiement de la caution ou du loyer (EF-30, EF-35, EF-36, RG-05, RG-09, RG-11).
// Le client n'envoie pas de montant : le serveur le calcule. Un échec ne réserve et n'encaisse rien.
import { useState } from 'react'
import { Text, View } from 'react-native'
import type { Operateur, Periode } from '../api/types'
import Bouton from '../components/Bouton'
import CarteMontant from '../components/CarteMontant'
import ChampTexte from '../components/ChampTexte'
import ChoixOptions from '../components/ChoixOptions'
import Ecran from '../components/Ecran'
import ExigeAcces from '../components/ExigeAcces'
import FenetreFlux from '../components/FenetreFlux'
import RappelSansContact from '../components/RappelSansContact'
import { useNav, useParams } from '../navigation/types'
import { montantLoyerIndicatif } from '../paiement/suivi'
import { useFluxPaiement } from '../paiement/useFluxPaiement'
import { useCouleurs } from '../theme'
import { formaterFcfa } from '../utils/argent'
import { LIBELLES_OPERATEUR } from '../utils/libelles'
import { normaliserNumero, numeroMobileMoneyValide } from '../utils/validation'

export default function E04Paiement() {
  const params = useParams<'E04'>()
  const nav = useNav()
  const c = useCouleurs()
  const flux = useFluxPaiement()
  const [periode, setPeriode] = useState<Periode>('MOIS')
  const [operateur, setOperateur] = useState<Operateur>('MTN')
  const [numero, setNumero] = useState('')
  const [erreurNumero, setErreurNumero] = useState<string | undefined>()
  const [fenetre, setFenetre] = useState(false)

  const montant = params.type === 'CAUTION' ? params.montantFcfa : montantLoyerIndicatif(params.loyerMensuelFcfa, periode)
  const libelle = params.type === 'CAUTION' ? 'Caution de réservation' : periode === 'ANNEE' ? 'Loyer d’une année (mensuel × 12)' : 'Loyer d’un mois'

  function ouvrirConfirmation() {
    if (!numeroMobileMoneyValide(numero)) return setErreurNumero('Numéro Mobile Money invalide (ex. 677 12 34 56).')
    setErreurNumero(undefined)
    flux.reinitialiser()
    setFenetre(true)
  }

  const payer = () =>
    flux.lancer(
      params.type === 'CAUTION'
        ? { type: 'CAUTION', operateur, numeroPayeur: normaliserNumero(numero), logementId: params.logementId, bailId: params.bailId }
        : { type: 'LOYER', operateur, numeroPayeur: normaliserNumero(numero), bailId: params.bailId, periode },
    )

  const montantFinal = flux.paiement?.montantFcfa ?? montant

  return (
    <Ecran titre={params.titre}>
      <ExigeAcces niveau="inscrit" onInscrire={() => nav.navigate('E02')}>
        <View style={{ gap: 12 }}>
          {params.type === 'LOYER' ? (
            <ChoixOptions
              etiquette="Période"
              valeur={periode}
              onChange={(v) => v && setPeriode(v)}
              options={[
                { valeur: 'MOIS', libelle: 'Un mois' },
                { valeur: 'ANNEE', libelle: 'Une année' },
              ]}
            />
          ) : null}
          <CarteMontant libelle={libelle} montantFcfa={montant} />
          {params.type === 'LOYER' ? (
            <Text style={{ color: c.texte, fontSize: 12 }}>Une pénalité de retard prévue au bail peut s’ajouter ; le montant exact est confirmé avant paiement par l’opérateur.</Text>
          ) : null}
          <ChoixOptions
            etiquette="Opérateur"
            valeur={operateur}
            onChange={(v) => v && setOperateur(v)}
            options={(Object.keys(LIBELLES_OPERATEUR) as Operateur[]).map((o) => ({ valeur: o, libelle: LIBELLES_OPERATEUR[o] }))}
          />
          <ChampTexte etiquette="Numéro payeur" obligatoire valeur={numero} onChange={setNumero} erreur={erreurNumero} clavier="phone-pad" placeholder="677 12 34 56" />
          <Bouton libelle="Continuer" onPress={ouvrirConfirmation} />
          <RappelSansContact />
        </View>
      </ExigeAcces>

      <FenetreFlux
        titre={params.type === 'CAUTION' ? 'Paiement de la caution' : 'Paiement du loyer'}
        ouverte={fenetre}
        etat={flux.etat}
        messageErreur={flux.erreur ? `${flux.erreur}${params.type === 'CAUTION' ? ' Aucune réservation n’a été faite.' : ''}` : undefined}
        onFermer={() => setFenetre(false)}
        onReessayer={payer}
        confirmation={
          <View style={{ gap: 8 }}>
            <Text style={{ color: c.vert, fontWeight: '700' }}>
              {params.type === 'CAUTION' ? 'Paiement confirmé. Réservation confirmée.' : 'Paiement confirmé.'}
            </Text>
            <Text style={{ color: c.texte }}>Montant : {formaterFcfa(montantFinal)}</Text>
            {flux.paiement?.quittanceNumero ? <Text style={{ color: c.texte }}>Quittance n° {flux.paiement.quittanceNumero}</Text> : null}
            <Bouton
              libelle="Mes paiements et réservations"
              onPress={() => {
                setFenetre(false)
                nav.navigate('E05')
              }}
            />
          </View>
        }
      >
        <View style={{ gap: 6 }}>
          <Text style={{ color: c.texte }}>Moyen : {LIBELLES_OPERATEUR[operateur]}</Text>
          <Text style={{ color: c.texte }}>Numéro : {normaliserNumero(numero)}</Text>
          <Text style={{ color: c.texte, fontWeight: '700' }}>Montant : {formaterFcfa(montant)}</Text>
          <Text style={{ color: c.texte }}>Validez ensuite le paiement sur votre téléphone.</Text>
          <Bouton libelle="Confirmer le paiement" onPress={payer} />
        </View>
      </FenetreFlux>
    </Ecran>
  )
}
