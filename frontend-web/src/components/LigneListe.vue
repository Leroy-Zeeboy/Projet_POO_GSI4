<!-- Ligne de liste : titre, ligne de détails, pastille, action facultative (visites, paiements, incidents, annonces). -->
<script setup lang="ts">
defineProps<{ titre: string; details?: string }>()
</script>

<template>
  <li class="ligne carte">
    <div class="texte">
      <strong>{{ titre }}</strong>
      <span v-if="details" class="details">{{ details }}</span>
      <slot />
    </div>
    <div class="cote">
      <slot name="pastille" />
      <slot name="action" />
    </div>
  </li>
</template>

<style scoped>
.ligne { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; list-style: none; margin-bottom: 10px; }
.texte { display: flex; flex-direction: column; gap: 4px; min-width: 0; flex: 1 1 260px; }
.details { opacity: 0.85; }
.cote { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
</style>
