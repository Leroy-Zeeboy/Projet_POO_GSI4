<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Card, Input, Select, Button, Badge, Loading } from '~/components/ui'

const currentStep = ref(1)
const expediteurForm = reactive({
  nom: '',
  prenom: '',
  telephone: '',
  cni: '',
})
const destinataireForm = reactive({
  nom: '',
  telephone: '',
})
const colisForm = reactive({
  departId: '',
  poidsKg: '',
  dimensions: { longueur: '', largeur: '', hauteur: '' },
  description: '',
  valeurDeclaree: '',
})
const departs = [
  { id: 'dep_1', ligne: 'Yaoundé - Douala', heure: '08:00', places: 'Disponible' },
  { id: 'dep_2', ligne: 'Yaoundé - Bafoussam', heure: '10:00', places: 'Disponible' },
]

const recap = ref(null)

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

function calculateTarif() {
  const poids = parseFloat(colisForm.poidsKg) || 0
  const base = 2000
  const parKg = 500
  return base + (poids * parKg)
}

function nextStep() {
  if (currentStep.value === 1) currentStep.value = 2
  else if (currentStep.value === 2) currentStep.value = 3
  else if (currentStep.value === 3) {
    recap.value = { tarif: calculateTarif() }
    currentStep.value = 4
  }
}

function prevStep() {
  if (currentStep.value > 1) currentStep.value--
}

function submitColis() {
  alert('Colis enregistré avec succès ! Code de retrait: COL-' + Date.now().toString().slice(-6))
  currentStep.value = 1
  Object.assign(expediteurForm, { nom: '', prenom: '', telephone: '', cni: '' })
  Object.assign(destinataireForm, { nom: '', telephone: '' })
  Object.assign(colisForm, { departId: '', poidsKg: '', dimensions: { longueur: '', largeur: '', hauteur: '' }, description: '', valeurDeclaree: '' })
  recap.value = null
}
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Progress -->
    <div class="flex items-center justify-between mb-6">
      <div v-for="(step, index) in ['Expéditeur', 'Destinataire', 'Colis', 'Confirmation']" :key="index" class="flex items-center">
        <div :class="['w-8 h-8 rounded-full flex items-center justify-center text-sm font-medium', currentStep >= index + 1 ? 'bg-orange-600 text-white' : 'bg-gray-200 text-gray-500']">{{ index + 1 }}</div>
        <span v-if="index < 3" :class="['w-16 h-0.5 mx-2', currentStep > index + 1 ? 'bg-orange-600' : 'bg-gray-200']" />
        <span class="text-xs text-gray-500 hidden sm:block w-24 text-center">{{ step }}</span>
      </div>
    </div>

    <!-- Step 1: Expediteur -->
    <Card v-if="currentStep === 1" class="p-6">
      <h2 class="text-lg font-semibold mb-4">Informations expéditeur</h2>
      <form @submit.prevent="nextStep" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="expediteurForm.nom" label="Nom" required />
          <Input v-model="expediteurForm.prenom" label="Prénom" required />
        </div>
        <Input v-model="expediteurForm.telephone" type="tel" label="Téléphone" placeholder="+237 6XX XX XX XX" required />
        <Input v-model="expediteurForm.cni" label="CNI" required />
        <Button type="submit" variant="primary" fullWidth>Suivant</Button>
      </form>
    </Card>

    <!-- Step 2: Destinataire -->
    <Card v-if="currentStep === 2" class="p-6">
      <h2 class="text-lg font-semibold mb-4">Informations destinataire</h2>
      <form @submit.prevent="nextStep" class="space-y-4">
        <Input v-model="destinataireForm.nom" label="Nom" required />
        <Input v-model="destinataireForm.telephone" type="tel" label="Téléphone" placeholder="+237 6XX XX XX XX" required />
        <div class="flex gap-3">
          <Button variant="secondary" type="button" @click="prevStep">Retour</Button>
          <Button type="submit" variant="primary" fullWidth>Suivant</Button>
        </div>
      </form>
    </Card>

    <!-- Step 3: Colis Details -->
    <Card v-if="currentStep === 3" class="p-6">
      <h2 class="text-lg font-semibold mb-4">Détails du colis</h2>
      <form @submit.prevent="nextStep" class="space-y-4">
        <Select v-model="colisForm.departId" :options="departs.map(d => ({ value: d.id, label: `${d.ligne} - ${d.heure}` }))" label="Départ" required />
        <Input v-model="colisForm.poidsKg" type="number" label="Poids (kg)" placeholder="5" required />
        <div class="grid grid-cols-3 gap-4">
          <Input v-model="colisForm.dimensions.longueur" type="number" label="Longueur (cm)" required />
          <Input v-model="colisForm.dimensions.largeur" type="number" label="Largeur (cm)" required />
          <Input v-model="colisForm.dimensions.hauteur" type="number" label="Hauteur (cm)" required />
        </div>
        <Input v-model="colisForm.description" label="Description" placeholder="Vêtements, documents, etc." required />
        <Input v-model="colisForm.valeurDeclaree" type="number" label="Valeur déclarée (FCFA)" placeholder="0" />
        <div class="flex gap-3">
          <Button variant="secondary" type="button" @click="prevStep">Retour</Button>
          <Button type="submit" variant="primary" fullWidth>Calculer tarif</Button>
        </div>
      </form>
    </Card>

    <!-- Step 4: Confirmation -->
    <Card v-if="currentStep === 4" class="p-6">
      <h2 class="text-lg font-semibold mb-4">Confirmation</h2>
      <div class="space-y-4 text-sm">
        <div class="p-4 bg-gray-50 rounded-lg">
          <h3 class="font-medium mb-2">Expéditeur</h3>
          <p>{{ expediteurForm.prenom }} {{ expediteurForm.nom }}</p>
          <p>{{ expediteurForm.telephone }}</p>
          <p>CNI: {{ expediteurForm.cni }}</p>
        </div>
        <div class="p-4 bg-gray-50 rounded-lg">
          <h3 class="font-medium mb-2">Destinataire</h3>
          <p>{{ destinataireForm.nom }}</p>
          <p>{{ destinataireForm.telephone }}</p>
        </div>
        <div class="p-4 bg-gray-50 rounded-lg">
          <h3 class="font-medium mb-2">Colis</h3>
          <p>Départ: {{ departs.find(d => d.id === colisForm.departId)?.ligne }}</p>
          <p>Poids: {{ colisForm.poidsKg }} kg</p>
          <p>Dimensions: {{ colisForm.dimensions.longueur }}x{{ colisForm.dimensions.largeur }}x{{ colisForm.dimensions.hauteur }} cm</p>
          <p>Description: {{ colisForm.description }}</p>
        </div>
        <div class="p-4 bg-orange-50 border border-orange-200 rounded-lg space-y-2">
          <div class="flex justify-between"><span>Tarif base</span><span>2 000 FCFA</span></div>
          <div class="flex justify-between"><span>Poids ({{ colisForm.poidsKg }} kg × 500)</span><span>{{ formatPrice(parseFloat(colisForm.poidsKg) * 500) }}</span></div>
          <div class="border-t pt-2 flex justify-between text-lg font-bold"><span>Total</span><span>{{ formatPrice(recap?.tarif || 0) }}</span></div>
        </div>
      </div>
      <div class="flex gap-3 mt-6">
        <Button variant="secondary" @click="prevStep">Modifier</Button>
        <Button variant="primary" @click="submitColis" fullWidth>Confirmer le dépôt</Button>
      </div>
    </Card>
  </div>
</template>