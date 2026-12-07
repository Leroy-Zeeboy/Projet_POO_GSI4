<!-- B02 — Statut de vérification (EF-06). Spécification : documentation/interfaces.md -->
<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import type { CompteBailleur } from '@/api/types'
import EtatChargement from '@/components/EtatChargement.vue'
import FormulaireCompteBailleur from '@/components/FormulaireCompteBailleur.vue'
import MessageRetour from '@/components/MessageRetour.vue'
import PastilleStatut from '@/components/PastilleStatut.vue'
import { useChargement } from '@/composables/useChargement'
import { useCompteBailleur } from '@/stores/compteBailleur'
import { formaterDateHeure } from '@/utils/dates'
import { OPERATEURS } from '@/utils/libelles'

const compteBailleur = useCompteBailleur()
const { chargement, erreur, recharger } = useChargement(() => compteBailleur.charger(), () => false)
const correction = ref(false)
const retour = ref<string | null>(null)

const MESSAGES: Record<CompteBailleur['statut'], string> = {
  EN_ATTENTE: 'Votre dossier est en cours de vérification par l’administrateur.',
  VALIDE: 'Votre compte est validé : vous pouvez publier vos logements.',
  CORRECTION_DEMANDEE: 'L’administrateur demande une correction. Corrigez puis soumettez à nouveau.',
  REFUSE: 'Votre demande a été refusée.',
  SUSPENDU: 'Votre compte est suspendu : vos annonces sont retirées du catalogue. Les baux en cours restent honorés.',
}

function resoumis(compte: CompteBailleur) {
  compteBailleur.definir(compte)
  correction.value = false
  retour.value = 'Dossier soumis à nouveau. Il repasse en vérification.'
}
</script>

<template>
  <section>
    <h1>Statut de vérification</h1>
    <EtatChargement :chargement="chargement" :erreur="erreur" @reessayer="recharger">
      <div v-if="compteBailleur.inexistant" class="carte">
        <p>Vous n’avez pas encore de compte bailleur.</p>
        <RouterLink class="bouton" :to="{ name: 'B01' }">Créer mon compte</RouterLink>
      </div>
      <template v-else-if="compteBailleur.compte">
        <MessageRetour type="succes" :message="retour" />
        <div class="carte">
          <p><strong>{{ compteBailleur.compte.nomComplet }}</strong> <PastilleStatut domaine="bailleur" :statut="compteBailleur.compte.statut" /></p>
          <p>{{ MESSAGES[compteBailleur.compte.statut] }}</p>
          <p v-if="compteBailleur.compte.motifDecision"><strong>Message de l’administrateur :</strong> {{ compteBailleur.compte.motifDecision }}</p>
          <p>Numéro de retrait : {{ compteBailleur.compte.numeroRetraitMasque }} ({{ OPERATEURS[compteBailleur.compte.operateurRetrait] }})</p>
          <p>Soumis le {{ formaterDateHeure(compteBailleur.compte.soumisLe) }}<span v-if="compteBailleur.compte.decideLe"> · décidé le {{ formaterDateHeure(compteBailleur.compte.decideLe) }}</span></p>
          <div class="actions">
            <RouterLink v-if="compteBailleur.valide" class="bouton" :to="{ name: 'B03' }">Publier un logement</RouterLink>
            <button v-if="compteBailleur.compte.statut === 'CORRECTION_DEMANDEE' && !correction" type="button" class="bouton" @click="correction = true">Corriger mon dossier</button>
            <button type="button" class="bouton-discret" @click="recharger">Actualiser</button>
          </div>
        </div>
        <div v-if="correction" class="carte espace-haut">
          <h2>Nouvelle soumission</h2>
          <FormulaireCompteBailleur mode="correction" @enregistre="resoumis" />
        </div>
      </template>
    </EtatChargement>
  </section>
</template>
