<!--
  États chargement, erreur (avec « Réessayer ») et vide d'un écran ; le contenu s'affiche sinon.
  Les changements sont annoncés aux lecteurs d'écran.
-->
<script setup lang="ts">
withDefaults(defineProps<{ chargement: boolean; erreur?: string | null; vide?: boolean; messageVide?: string }>(), {
  erreur: null,
  vide: false,
  messageVide: 'Rien à afficher pour le moment.',
})
const emit = defineEmits<{ reessayer: [] }>()
</script>

<template>
  <p v-if="chargement" class="etat" role="status" aria-live="polite">Chargement…</p>
  <div v-else-if="erreur" class="etat carte erreur" role="alert">
    <p>{{ erreur }}</p>
    <button type="button" class="bouton" @click="emit('reessayer')">Réessayer</button>
  </div>
  <div v-else-if="vide" class="etat carte" role="status">
    <slot name="vide"><p>{{ messageVide }}</p></slot>
  </div>
  <slot v-else />
</template>

<style scoped>
.etat { margin: 16px 0; }
.erreur { border-left: 4px solid var(--erreur); }
</style>
