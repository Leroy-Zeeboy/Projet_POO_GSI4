<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <header class="barre">
    <RouterLink to="/" class="logo">LogeCampus</RouterLink>
    <nav aria-label="Navigation principale">
      <RouterLink to="/catalogue">Catalogue</RouterLink>
      <RouterLink to="/bailleur">Bailleur</RouterLink>
      <RouterLink to="/admin">Administration</RouterLink>
      <RouterLink to="/cite">Cité</RouterLink>
    </nav>
  </header>
  <main class="contenu">
    <RouterView />
  </main>
</template>
