<!-- Carte montant (paiements, soldes, compte de collecte). -->
<script setup lang="ts">
import { formaterFcfa } from '@/utils/argent'

defineProps<{ libelle: string; montantFcfa: number }>()
</script>

<template>
  <div class="carte">
    <p>{{ libelle }}</p>
    <p class="montant">{{ formaterFcfa(montantFcfa) }}</p>
  </div>
</template>

<style scoped>
.montant { font-size: 1.6rem; font-weight: 700; color: var(--vert); }
</style>
