<!-- Bandeau de verrouillage du catalogue visiteur (EF-01) : invitation à s'inscrire pour 500 FCFA. -->
<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <aside class="bandeau carte" aria-label="Informations verrouillées">
    <p>
      <strong>Adresse, équipements, photos et caution sont verrouillés.</strong>
      Inscrivez-vous une seule fois pour 500 FCFA pour tout voir.
    </p>
    <RouterLink class="bouton" :to="{ name: 'E02' }">S’inscrire pour 500 FCFA</RouterLink>
  </aside>
</template>

<style scoped>
.bandeau { display: flex; gap: 16px; align-items: center; justify-content: space-between; flex-wrap: wrap; border-left: 4px solid var(--accent); }
.bandeau p { margin: 0; flex: 1 1 280px; }
</style>
