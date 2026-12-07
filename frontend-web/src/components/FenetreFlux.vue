<!--
  Fenêtre modale des flux (inscription, paiement, visite, dossier, incident).
  États : saisie, en attente, échec (avec « Réessayer »), confirmé. Fermable avec Échap.
-->
<script setup lang="ts">
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'

export type EtatFlux = 'SAISIE' | 'EN_ATTENTE' | 'ECHEC' | 'CONFIRME'

const props = withDefaults(defineProps<{ titre: string; ouverte: boolean; etat?: EtatFlux; messageErreur?: string }>(), {
  etat: 'SAISIE',
  messageErreur: 'L’opération a échoué. Aucun montant n’a été encaissé.',
})
const emit = defineEmits<{ fermer: []; reessayer: [] }>()
const fenetre = ref<HTMLElement | null>(null)

function surTouche(evenement: KeyboardEvent) {
  if (evenement.key === 'Escape') emit('fermer')
}

watch(
  () => props.ouverte,
  async (ouverte) => {
    if (ouverte) {
      window.addEventListener('keydown', surTouche)
      await nextTick()
      fenetre.value?.focus()
    } else {
      window.removeEventListener('keydown', surTouche)
    }
  },
  { immediate: true },
)

onBeforeUnmount(() => window.removeEventListener('keydown', surTouche))
</script>

<template>
  <div v-if="ouverte" class="voile">
    <div ref="fenetre" class="carte fenetre" role="dialog" aria-modal="true" :aria-label="titre" tabindex="-1">
      <h2>{{ titre }}</h2>
      <slot v-if="etat === 'SAISIE'" />
      <p v-else-if="etat === 'EN_ATTENTE'" role="status">En attente de confirmation…</p>
      <div v-else-if="etat === 'ECHEC'" role="alert">
        <p>{{ messageErreur }}</p>
        <button type="button" class="bouton" @click="emit('reessayer')">Réessayer</button>
      </div>
      <div v-else role="status">
        <slot name="confirme"><p>Confirmé.</p></slot>
      </div>
      <p class="rappel">Aucun appel ni échange direct : tout passe par LogeCampus.</p>
      <button type="button" class="bouton-discret" @click="emit('fermer')">Fermer</button>
    </div>
  </div>
</template>

<style scoped>
.voile { position: fixed; inset: 0; z-index: 20; padding: 12px; background: rgb(0 0 0 / 40%); display: grid; place-items: center; }
.fenetre { width: min(520px, 100%); max-height: 90vh; overflow-y: auto; box-sizing: border-box; }
.rappel { font-size: 0.85rem; opacity: 0.8; }
</style>
