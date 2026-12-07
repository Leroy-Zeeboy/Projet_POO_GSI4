<!-- Message de retour bref après une action : succès, erreur ou information. -->
<script setup lang="ts">
defineProps<{ type: 'succes' | 'erreur' | 'info'; message: string | null }>()
</script>

<template>
  <p v-if="message" class="retour" :data-type="type" :role="type === 'erreur' ? 'alert' : 'status'">{{ message }}</p>
</template>

<style scoped>
.retour { padding: 10px 14px; border-radius: var(--rayon); font-weight: 600; background: var(--pastille-neutre-fond); color: var(--texte); }
.retour[data-type='succes'] { background: var(--pastille-succes-fond); color: var(--pastille-succes-texte); }
.retour[data-type='erreur'] { background: var(--pastille-echec-fond); color: var(--pastille-echec-texte); }
</style>
