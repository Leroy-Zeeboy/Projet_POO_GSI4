<!-- Gabarit d'un espace (bailleur, administration, cité) : navigation secondaire puis écran. -->
<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import SousNavigation from '@/components/SousNavigation.vue'

const route = useRoute()
const espace = computed(() => route.matched[0]?.meta)
</script>

<template>
  <div>
    <SousNavigation v-if="espace?.navigation" :libelle="espace.titre ?? 'Navigation de l’espace'" :liens="espace.navigation" />
    <RouterView />
  </div>
</template>
