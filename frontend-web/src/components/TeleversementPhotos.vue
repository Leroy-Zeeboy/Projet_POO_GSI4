<!--
  Téléversement de photos (B03, E13, G03) : aperçu, limite paramétrable (6 par défaut),
  erreur de type ou de taille (RG-15). Le serveur refait les mêmes contrôles.
-->
<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { configuration } from '@/config'
import { controlerPhotos } from '@/utils/validation'

const props = withDefaults(defineProps<{ id: string; libelle?: string; max?: number; tailleMaxMo?: number; facultatif?: boolean }>(), {
  libelle: 'Photos',
  max: () => configuration.photosMax,
  tailleMaxMo: () => configuration.photoTailleMaxMo,
  facultatif: false,
})
const fichiers = defineModel<File[]>({ required: true })
const erreur = ref<string | null>(null)
const apercus = ref<string[]>([])

const creerApercu = (f: File) => (typeof URL.createObjectURL === 'function' ? URL.createObjectURL(f) : '')
const liberer = () => apercus.value.forEach((u) => u && URL.revokeObjectURL?.(u))

watch(
  fichiers,
  (liste) => {
    liberer()
    apercus.value = liste.map(creerApercu)
  },
  { immediate: true },
)
onBeforeUnmount(liberer)

const reste = computed(() => props.max - fichiers.value.length)

function ajouter(evenement: Event) {
  const champ = evenement.target as HTMLInputElement
  const nouveaux = [...fichiers.value, ...Array.from(champ.files ?? [])]
  champ.value = ''
  erreur.value = controlerPhotos(nouveaux, props.max, props.tailleMaxMo)
  if (!erreur.value) fichiers.value = nouveaux
}

function retirer(index: number) {
  fichiers.value = fichiers.value.filter((_, i) => i !== index)
  erreur.value = null
}
</script>

<template>
  <div class="televersement">
    <label :for="id">{{ libelle }} <span class="aide">(images, {{ tailleMaxMo }} Mo au plus, {{ max }} au maximum{{ facultatif ? ', facultatif' : '' }})</span></label>
    <input :id="id" type="file" accept="image/*" multiple :disabled="reste <= 0" :aria-describedby="erreur ? `${id}-erreur` : undefined" @change="ajouter" />
    <p v-if="erreur" :id="`${id}-erreur`" class="message-erreur" role="alert">{{ erreur }}</p>
    <ul v-if="fichiers.length" class="apercus">
      <li v-for="(fichier, index) in fichiers" :key="`${fichier.name}-${index}`">
        <img v-if="apercus[index]" :src="apercus[index]" :alt="`Aperçu de ${fichier.name}`" />
        <span v-else>{{ fichier.name }}</span>
        <button type="button" class="bouton-discret" :aria-label="`Retirer ${fichier.name}`" @click="retirer(index)">Retirer</button>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.televersement { display: flex; flex-direction: column; gap: 6px; margin-bottom: 14px; }
label { font-weight: 600; }
.aide { font-weight: 400; opacity: 0.8; }
.message-erreur { color: var(--erreur); font-weight: 600; margin: 0; }
.apercus { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); gap: 10px; padding: 0; list-style: none; }
.apercus li { display: flex; flex-direction: column; gap: 6px; }
.apercus img { width: 100%; aspect-ratio: 4 / 3; object-fit: cover; border-radius: var(--rayon); }
</style>
