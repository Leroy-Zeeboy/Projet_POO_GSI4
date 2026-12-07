<!-- E02 — Inscription 500 FCFA (EF-02, EF-03, RG-01, RG-09). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { lireMonProfilEtudiant } from '@/api/services/comptes'
import type { Operateur, ProfilEtudiant } from '@/api/types'
import { configuration } from '@/config'
import ChampFormulaire from '@/components/ChampFormulaire.vue'
import ChoixOperateur from '@/components/ChoixOperateur.vue'
import EtatChargement from '@/components/EtatChargement.vue'
import FenetreFlux from '@/components/FenetreFlux.vue'
import { useChargement } from '@/composables/useChargement'
import { usePaiement } from '@/composables/usePaiement'
import { useSession } from '@/stores/session'
import { formaterFcfa } from '@/utils/argent'
import { formaterDateHeure } from '@/utils/dates'
import { OPERATEURS } from '@/utils/libelles'
import { masquerNumero, normaliserNumero, numeroMobileMoneyValide } from '@/utils/validation'

const session = useSession()
const nomComplet = ref('')
const numero = ref('')
const operateur = ref<Operateur>('MTN')
const erreurs = ref<{ nom?: string; numero?: string }>({})
const fenetreOuverte = ref(false)
const { etat, paiement, messageEchec, toujoursEnAttente, lancer, reessayer } = usePaiement()

const { donnee: profil, chargement, erreur, recharger } = useChargement<ProfilEtudiant>(async () => {
  const p = await lireMonProfilEtudiant()
  nomComplet.value ||= p.nomComplet
  return p
}, () => false)

function ouvrir() {
  erreurs.value = {}
  if (nomComplet.value.trim().length < 2) erreurs.value.nom = 'Le nom complet est obligatoire.'
  if (!numeroMobileMoneyValide(numero.value)) erreurs.value.numero = 'Saisissez un numéro Mobile Money camerounais (ex. 677123456).'
  if (Object.keys(erreurs.value).length === 0) fenetreOuverte.value = true
}

function confirmer() {
  void lancer({ type: 'INSCRIPTION', operateur: operateur.value, numeroPayeur: normaliserNumero(numero.value), nomComplet: nomComplet.value.trim() })
}

async function fermer() {
  fenetreOuverte.value = false
  if (etat.value === 'CONFIRME') {
    session.marquerInscrit()
    await recharger()
  } else if (etat.value === 'ECHEC') {
    reessayer()
  }
}
</script>

<template>
  <section>
    <h1>Inscription étudiante — {{ formaterFcfa(configuration.montantInscriptionFcfa) }}</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="profil?.statutInscription === 'INSCRIT'" class="carte" role="status">
        <p><span class="badge badge-accent">Étudiant inscrit</span></p>
        <p>Reçu d’inscription n° <strong>{{ profil.recuNumero }}</strong><span v-if="profil.inscritLe">, le {{ formaterDateHeure(profil.inscritLe) }}</span>.</p>
        <RouterLink class="bouton" :to="{ name: 'E01' }">Voir les logements en détail</RouterLink>
      </div>
      <form v-else class="formulaire carte" novalidate @submit.prevent="ouvrir">
        <p>Un paiement unique débloque l’adresse, les équipements, les photos et la caution de tous les logements.</p>
        <p v-if="profil?.statutInscription === 'PAIEMENT_EN_ATTENTE'" role="status">Un paiement d’inscription est déjà en attente de confirmation de l’opérateur.</p>
        <ChampFormulaire id="nomComplet" libelle="Nom complet" obligatoire :erreur="erreurs.nom">
          <input id="nomComplet" v-model="nomComplet" autocomplete="name" required />
        </ChampFormulaire>
        <ChoixOperateur v-model:operateur="operateur" v-model:numero="numero" :erreur-numero="erreurs.numero" />
        <div class="actions">
          <button type="submit" class="bouton">Payer {{ formaterFcfa(configuration.montantInscriptionFcfa) }}</button>
        </div>
      </form>
    </EtatChargement>

    <FenetreFlux titre="Paiement de l’inscription" :ouverte="fenetreOuverte" :etat="etat" :message-erreur="messageEchec" @fermer="fermer" @reessayer="reessayer">
      <p>Moyen : <strong>{{ OPERATEURS[operateur] }}</strong></p>
      <p>Numéro : <strong>{{ masquerNumero(numero) }}</strong></p>
      <p>Montant : <strong>{{ formaterFcfa(configuration.montantInscriptionFcfa) }}</strong></p>
      <p>Validez ensuite la demande sur votre téléphone.</p>
      <button type="button" class="bouton" @click="confirmer">Confirmer le paiement</button>
      <template #confirme>
        <p><strong>Inscription confirmée.</strong> Reçu n° {{ paiement?.quittanceNumero }}.</p>
        <p>Vous voyez maintenant les informations complètes des logements.</p>
      </template>
    </FenetreFlux>
    <p v-if="etat === 'EN_ATTENTE' && toujoursEnAttente" role="status">L’opérateur n’a pas encore répondu. Le statut se mettra à jour dans « Mes paiements ».</p>
  </section>
</template>
