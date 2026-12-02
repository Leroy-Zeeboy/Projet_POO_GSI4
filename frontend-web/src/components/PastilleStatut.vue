<!-- Pastille de statut : même mot dans toute l'application. -->
<script setup lang="ts">
export type Statut = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC' | 'RESOLU' | 'VALIDE' | 'REFUSE'

const LIBELLES: Record<Statut, string> = {
  EN_ATTENTE: 'En attente',
  CONFIRME: 'Confirmé',
  ECHEC: 'Échec',
  RESOLU: 'Résolu',
  VALIDE: 'Validé',
  REFUSE: 'Refusé',
}

defineProps<{ statut: Statut }>()
</script>

<template>
  <span class="pastille" :data-statut="statut">{{ LIBELLES[statut] }}</span>
</template>

<style scoped>
.pastille { display: inline-block; padding: 2px 10px; border-radius: 999px; font-size: 0.85rem; font-weight: 600; background: #e3ece7; }
.pastille[data-statut='CONFIRME'], .pastille[data-statut='VALIDE'], .pastille[data-statut='RESOLU'] { background: #d3f0df; color: #0d573a; }
.pastille[data-statut='ECHEC'], .pastille[data-statut='REFUSE'] { background: #fbe3e3; color: #8a1c1c; }
.pastille[data-statut='EN_ATTENTE'] { background: #fdf1d6; color: #7a5a00; }
</style>
