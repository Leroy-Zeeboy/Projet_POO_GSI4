<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <section class="carte">
    <h1>Page introuvable</h1>
    <p>Cette page n’existe pas ou a été déplacée.</p>
    <RouterLink class="bouton" :to="{ name: 'E01' }">Retour au catalogue</RouterLink>
  </section>
</template>
