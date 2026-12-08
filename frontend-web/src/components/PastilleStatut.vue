<!--
  Pastille de statut : même mot dans toute l'application.
  Usage simple (statuts communs) : <PastilleStatut statut="CONFIRME" />
  Usage par domaine (enums des contrats) : <PastilleStatut domaine="bail" statut="EN_ATTENTE_SIGNATURES" />
-->
<script setup lang="ts">
import { computed } from 'vue'
import { statutAffiche, type Domaine, type Ton } from '@/utils/statuts'

export type Statut = 'EN_ATTENTE' | 'CONFIRME' | 'ECHEC' | 'RESOLU' | 'VALIDE' | 'REFUSE'

const COMMUNS: Record<Statut, { libelle: string; ton: Ton }> = {
  EN_ATTENTE: { libelle: 'En attente', ton: 'attente' },
  CONFIRME: { libelle: 'Confirmé', ton: 'succes' },
  ECHEC: { libelle: 'Échec', ton: 'echec' },
  RESOLU: { libelle: 'Résolu', ton: 'succes' },
  VALIDE: { libelle: 'Validé', ton: 'succes' },
  REFUSE: { libelle: 'Refusé', ton: 'echec' },
}

const props = defineProps<{ statut: string; domaine?: Domaine }>()

const affiche = computed(() =>
  props.domaine ? statutAffiche(props.domaine, props.statut) : (COMMUNS[props.statut as Statut] ?? { libelle: props.statut, ton: 'neutre' as Ton }),
)
</script>

<template>
  <span class="pastille" :data-ton="affiche.ton">{{ affiche.libelle }}</span>
</template>

<style scoped>
.pastille { display: inline-block; padding: 2px 10px; border-radius: 999px; font-size: 0.85rem; font-weight: 600; white-space: nowrap; background: var(--pastille-neutre-fond); color: var(--pastille-neutre-texte); }
.pastille[data-ton='succes'] { background: var(--pastille-succes-fond); color: var(--pastille-succes-texte); }
.pastille[data-ton='echec'] { background: var(--pastille-echec-fond); color: var(--pastille-echec-texte); }
.pastille[data-ton='attente'] { background: var(--pastille-attente-fond); color: var(--pastille-attente-texte); }
</style>
