<!-- E04 — Paiement de la caution ou du loyer (EF-30, EF-35, EF-36, RG-05, RG-09, RG-11). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { lireLogement } from '@/api/services/logements'
import { lireEcheancier } from '@/api/services/paiements'
import type { Operateur, Periode } from '@/api/types'
import CarteMontant from '@/components/CarteMontant.vue'
import ChoixOperateur from '@/components/ChoixOperateur.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux from '@/components/FenetreFlux.vue'
import { useChargement } from '@/composables/useChargement'
import { usePaiement } from '@/composables/usePaiement'
import { formaterFcfa, loyerAnnuel } from '@/utils/argent'
import { formaterDate } from '@/utils/dates'
import { OPERATEURS } from '@/utils/libelles'
import { masquerNumero, normaliserNumero, numeroMobileMoneyValide } from '@/utils/validation'

const route = useRoute()
const type = computed(() => (route.query.type === 'LOYER' ? 'LOYER' : 'CAUTION'))
const logementId = computed(() => String(route.query.logementId ?? ''))
const bailId = computed(() => String(route.query.bailId ?? ''))

interface Contexte {
  titre: string
  montantMensuelFcfa: number
  echeance?: string
}

/** Montant affiché pour information ; le montant payé est calculé par le serveur. */
const { donnee: contexte, chargement, erreur, recharger } = useChargement<Contexte | null>(async () => {
  if (type.value === 'CAUTION') {
    if (!logementId.value) return null
    const l = await lireLogement(logementId.value)
    return { titre: `Caution — ${l.titre}`, montantMensuelFcfa: l.cautionFcfa ?? 0 }
  }
  if (!bailId.value) return null
  const e = await lireEcheancier(bailId.value)
  return { titre: 'Loyer', montantMensuelFcfa: e.loyerMensuelFcfa, echeance: e.prochaineEcheance?.dateEcheance }
}, () => false)

const periode = ref<Periode>('MOIS')
const operateur = ref<Operateur>('MTN')
const numero = ref('')
const erreurNumero = ref<string | null>(null)
const fenetreOuverte = ref(false)
const { etat, paiement, messageEchec, toujoursEnAttente, lancer, reessayer } = usePaiement()

const montant = computed(() => {
  const m = contexte.value?.montantMensuelFcfa ?? 0
  return type.value === 'LOYER' && periode.value === 'ANNEE' ? loyerAnnuel(m) : m
})

function ouvrir() {
  erreurNumero.value = numeroMobileMoneyValide(numero.value) ? null : 'Saisissez un numéro Mobile Money camerounais (ex. 677123456).'
  if (!erreurNumero.value) fenetreOuverte.value = true
}

function confirmer() {
  const commun = { operateur: operateur.value, numeroPayeur: normaliserNumero(numero.value) }
  void lancer(
    type.value === 'CAUTION'
      ? { type: 'CAUTION', ...commun, logementId: logementId.value }
      : { type: 'LOYER', ...commun, bailId: bailId.value, periode: periode.value },
  )
}

function fermer() {
  fenetreOuverte.value = false
  if (etat.value === 'ECHEC') reessayer()
}
</script>

<template>
  <section>
    <h1>Paiement</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" :vide="!contexte" message-vide="Aucun paiement à effectuer. Choisissez un logement dans le catalogue." @reessayer="recharger">
      <form v-if="contexte" class="formulaire" novalidate @submit.prevent="ouvrir">
        <h2>{{ contexte.titre }}</h2>
        <p v-if="contexte.echeance">Prochaine échéance : {{ formaterDate(contexte.echeance) }}</p>
        <fieldset v-if="type === 'LOYER'">
          <legend>Période</legend>
          <div class="choix">
            <label><input v-model="periode" type="radio" name="periode" value="MOIS" /> Un mois ({{ formaterFcfa(contexte.montantMensuelFcfa) }})</label>
            <label><input v-model="periode" type="radio" name="periode" value="ANNEE" /> Une année ({{ formaterFcfa(loyerAnnuel(contexte.montantMensuelFcfa)) }})</label>
          </div>
        </fieldset>
        <CarteMontant libelle="Montant à payer" :montant-fcfa="montant" />
        <ChoixOperateur v-model:operateur="operateur" v-model:numero="numero" :erreur-numero="erreurNumero" />
        <p class="rappel-contact">Aucun appel ni échange direct : tout passe par LogeCampus.</p>
        <div class="actions"><button type="submit" class="bouton">Payer {{ formaterFcfa(montant) }}</button></div>
      </form>
    </EtatChargement>

    <FenetreFlux titre="Confirmer le paiement" :ouverte="fenetreOuverte" :etat="etat" :message-erreur="messageEchec" @fermer="fermer" @reessayer="reessayer">
      <p>Moyen : <strong>{{ OPERATEURS[operateur] }}</strong></p>
      <p>Numéro : <strong>{{ masquerNumero(numero) }}</strong></p>
      <p>Montant : <strong>{{ formaterFcfa(montant) }}</strong></p>
      <button type="button" class="bouton" @click="confirmer">Confirmer le paiement</button>
      <template #confirme>
        <p><strong>Paiement confirmé</strong> : {{ formaterFcfa(paiement?.montantFcfa ?? 0) }}.</p>
        <p>Quittance n° {{ paiement?.quittanceNumero }}.</p>
        <p v-if="type === 'CAUTION'">Réservation confirmée.</p>
        <RouterLink class="bouton-discret" :to="{ name: 'E01' }">Retour au catalogue</RouterLink>
      </template>
    </FenetreFlux>
    <p v-if="etat === 'EN_ATTENTE' && toujoursEnAttente" role="status">L’opérateur n’a pas encore répondu. Le statut se mettra à jour dans « Mes paiements ».</p>
  </section>
</template>
