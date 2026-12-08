<!-- Navigation secondaire d'un espace (bailleur, administration). -->
<script setup lang="ts">
import { RouterLink } from 'vue-router'

defineProps<{ libelle: string; liens: { nom: string; texte: string }[] }>()
</script>

<template>
  <nav class="sous-navigation" :aria-label="libelle">
    <RouterLink v-for="lien in liens" :key="lien.nom" :to="{ name: lien.nom }">{{ lien.texte }}</RouterLink>
  </nav>
</template>

<style scoped>
.sous-navigation { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 20px; }
.sous-navigation a { padding: 8px 12px; min-height: 44px; box-sizing: border-box; display: inline-flex; align-items: center; border-radius: var(--rayon); color: var(--texte); text-decoration: none; background: var(--surface); }
.sous-navigation a.router-link-active { background: var(--vert); color: #fff; }
</style>
