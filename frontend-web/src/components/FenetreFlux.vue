<!-- Fenêtre modale des flux (inscription, paiement, visite, dossier, incident). -->
<script setup lang="ts">
defineProps<{ titre: string; ouverte: boolean }>()
const emit = defineEmits<{ fermer: [] }>()
</script>

<template>
  <div v-if="ouverte" class="voile" role="dialog" aria-modal="true" :aria-label="titre" @keydown.esc="emit('fermer')">
    <div class="carte fenetre">
      <h2>{{ titre }}</h2>
      <slot />
      <p class="rappel">Aucun appel ni échange direct : tout passe par LogeCampus.</p>
      <button type="button" @click="emit('fermer')">Fermer</button>
    </div>
  </div>
</template>

<style scoped>
.voile { position: fixed; inset: 0; background: rgb(0 0 0 / 40%); display: grid; place-items: center; }
.fenetre { min-width: 320px; max-width: 520px; }
.rappel { font-size: 0.85rem; opacity: 0.8; }
</style>
