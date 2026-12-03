<script setup lang="ts">
import { useTrajetStore } from '~/stores/trajet'
import { useRouter, useRoute } from 'vue-router'
import { onMounted, ref, computed, reactive, watch } from 'vue'
import { Card, Input, Select, Button, Badge, Loading, Modal } from '~/components/ui'

const trajetStore = useTrajetStore()
const router = useRouter()
const route = useRoute()

const currentStep = ref(1) // 1: search, 2: seat, 3: passenger, 4: payment, 5: confirm
const searchForm = reactive({
  gareDepartId: '',
  gareArriveeId: '',
  dateDepart: new Date().toISOString().split('T')[0],
})
const selectedVilleDepart = ref('')
const selectedVilleArrivee = ref('')

const selectedDepart = ref(null)
const selectedSiege = ref(null)
const passengerForm = reactive({
  nom: '',
  prenom: '',
  email: '',
  telephone: '',
  cni: '',
  dateNaissance: '',
  contactUrgenceNom: '',
  contactUrgenceTelephone: '',
})
const paymentMode = ref<'MTN_MOMO' | 'ORANGE_MONEY' | 'ESPECES'>('ESPECES')

const minDate = new Date().toISOString().split('T')[0]

const garesDepart = computed(() => selectedVilleDepart.value ? trajetStore.garesForVille(selectedVilleDepart.value) : [])
const garesArrivee = computed(() => selectedVilleArrivee.value ? trajetStore.garesForVille(selectedVilleArrivee.value) : [])
const villeDepartOptions = computed(() => trajetStore.villesDisponibles)
const villeArriveeOptions = computed(() => trajetStore.villesDisponibles.filter(v => v !== selectedVilleDepart.value))
const gareDepartOptions = computed(() => garesDepart.value.map(g => ({ value: g.id, label: g.nom })))
const gareArriveeOptions = computed(() => garesArrivee.value.map(g => ({ value: g.id, label: g.nom })))

const isSearchValid = computed(() => searchForm.gareDepartId && searchForm.gareArriveeId && searchForm.dateDepart)

onMounted(async () => {
  await trajetStore.loadGares(true)
})

async function searchDeparts() {
  if (!isSearchValid.value) return
  await trajetStore.searchDeparts(searchForm as any, true)
  if (trajetStore.hasResults) currentStep.value = 2
}

async function selectDepart(departId: string) {
  await trajetStore.loadSiegesForDepart(departId, true)
  selectedDepart.value = trajetStore.selectedDepart
  currentStep.value = 3
}

async function selectSiege(siege: any) {
  selectedSiege.value = siege
  currentStep.value = 4
}

async function confirmSale() {
  // In mock mode, just show success
  currentStep.value = 5
}

function resetForm() {
  currentStep.value = 1
  selectedDepart.value = null
  selectedSiege.value = null
  Object.assign(passengerForm, {
    nom: '', prenom: '', email: '', telephone: '', cni: '',
    dateNaissance: '', contactUrgenceNom: '', contactUrgenceTelephone: ''
  })
}

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

const steps = [
  { number: 1, label: 'Recherche' },
  { number: 2, label: 'Trajet' },
  { number: 3, label: 'Siège' },
  { number: 4, label: 'Passager' },
  { number: 5, label: 'Paiement' },
]
</script>

<template>
  <div class="space-y-6 max-w-3xl mx-auto">
    <!-- Progress Steps -->
    <div class="flex items-center justify-between mb-6">
      <div
        v-for="(step, index) in steps"
        :key="step.number"
        class="flex items-center"
      >
        <div
          :class="[
            'w-8 h-8 rounded-full flex items-center justify-center text-sm font-medium transition-colors',
            currentStep >= step.number ? 'bg-orange-600 text-white' : 'bg-gray-200 text-gray-500'
          ]"
        >
          {{ step.number }}
        </div>
        <span v-if="index < steps.length - 1"
          :class="['w-16 h-0.5 mx-2', currentStep > step.number ? 'bg-orange-600' : 'bg-gray-200']"
        />
        <span class="text-xs text-gray-500 hidden sm:block w-20 text-center">{{ step.label }}</span>
      </div>
    </div>

    <!-- Step 1: Search -->
    <Card v-if="currentStep === 1" class="p-6">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">Rechercher un trajet</h2>
      <form @submit.prevent="searchDeparts" class="space-y-4">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Select v-model="selectedVilleDepart" :options="villeDepartOptions.map(v => ({ value: v, label: v }))" placeholder="Ville départ" label="Départ" required />
          <Select v-model="selectedVilleArrivee" :options="villeArriveeOptions.map(v => ({ value: v, label: v }))" placeholder="Ville arrivée" label="Arrivée" required />
          <Input v-model="searchForm.dateDepart" type="date" :min="minDate" label="Date" required />
        </div>
        <div v-if="selectedVilleDepart && selectedVilleArrivee" class="grid grid-cols-2 gap-4 pt-4 border-t">
          <Select v-model="searchForm.gareDepartId" :options="gareDepartOptions" placeholder="Gare départ" label="Gare départ" required />
          <Select v-model="searchForm.gareArriveeId" :options="gareArriveeOptions" placeholder="Gare arrivée" label="Gare arrivée" required />
        </div>
        <Button type="submit" variant="primary" :disabled="!isSearchValid" fullWidth>Rechercher</Button>
      </form>
    </Card>

    <!-- Step 2: Select Depart -->
    <Card v-if="currentStep === 2" class="p-6">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Choisir le départ</h2>
        <Button variant="ghost" size="sm" @click="currentStep.value = 1">Modifier recherche</Button>
      </div>
      <Loading v-if="trajetStore.isLoading" variant="skeleton" />
      <div v-else class="space-y-3">
        <Card
          v-for="result in trajetStore.searchResults"
          :key="result.depart.id"
          class="p-4 cursor-pointer hover:shadow-md"
          @click="selectDepart(result.depart.id)"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-4">
              <div class="p-2 bg-orange-100 rounded-lg">
                <svg class="h-6 w-6 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" /></svg>
              </div>
              <div>
                <p class="font-medium">{{ result.ligne.nom }}</p>
                <p class="text-sm text-gray-500">{{ result.gareDepart.nom }} → {{ result.gareArrivee.nom }}</p>
              </div>
            </div>
            <div class="text-right">
              <p class="font-medium">{{ formatPrice(result.tarifClassique) }}</p>
              <p class="text-sm text-gray-500">{{ result.placesDisponibles }}/{{ result.depart.placesTotal }} places</p>
            </div>
          </div>
        </Card>
      </div>
    </Card>

    <!-- Step 3: Select Seat -->
    <Card v-if="currentStep === 3" class="p-6">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Choisir le siège</h2>
        <Button variant="ghost" size="sm" @click="currentStep.value = 2">Changer trajet</Button>
      </div>
      <div v-if="selectedDepart" class="mb-4 p-3 bg-gray-50 rounded-lg text-sm">
        <p class="font-medium">{{ selectedDepart.placesDisponibles }} places disponibles</p>
      </div>
      <div class="grid grid-cols-10 gap-2 max-w-md mx-auto">
        <button
          v-for="i in 70"
          :key="i"
          class="aspect-square rounded-lg border-2 text-sm font-medium transition-all"
          :class="[
            'hover:scale-105',
            i <= 10 ? 'bg-green-100 border-green-400 text-green-800' :
            i <= 20 ? 'bg-yellow-100 border-yellow-400 text-yellow-800' :
            'bg-red-100 border-red-400 text-red-800'
          ]"
          :disabled="i > 10"
          @click="i <= 10 && selectSiege({ numero: i, id: `siege_${i}` })"
        >
          {{ i }}
        </button>
      </div>
      <p class="text-center text-sm text-gray-500 mt-4">Vert: Disponible · Jaune: Bloqué · Rouge: Occupé</p>
    </Card>

    <!-- Step 4: Passenger Info -->
    <Card v-if="currentStep === 4" class="p-6">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Informations passager</h2>
        <Button variant="ghost" size="sm" @click="currentStep.value = 3">Changer siège</Button>
      </div>
      <form @submit.prevent="currentStep.value = 5" class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <Input v-model="passengerForm.nom" label="Nom" required />
          <Input v-model="passengerForm.prenom" label="Prénom" required />
        </div>
        <Input v-model="passengerForm.email" type="email" label="Email" required />
        <Input v-model="passengerForm.telephone" type="tel" label="Téléphone" placeholder="+237 6XX XX XX XX" required />
        <Input v-model="passengerForm.cni" label="CNI" required />
        <Input v-model="passengerForm.dateNaissance" type="date" label="Date naissance" required :max="minDate" />
        <div class="border-t pt-4">
          <h3 class="font-medium mb-3">Contact urgence</h3>
          <Input v-model="passengerForm.contactUrgenceNom" label="Nom contact" required />
          <Input v-model="passengerForm.contactUrgenceTelephone" type="tel" label="Tél contact" placeholder="+237 6XX XX XX XX" required />
        </div>
        <div class="flex gap-3">
          <Button variant="secondary" type="button" @click="currentStep.value = 3">Retour</Button>
          <Button type="submit" variant="primary" fullWidth>Continuer</Button>
        </div>
      </form>
    </Card>

    <!-- Step 5: Payment -->
    <Card v-if="currentStep === 5" class="p-6">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-semibold text-gray-900">Paiement</h2>
        <Button variant="ghost" size="sm" @click="currentStep.value = 4">Retour</Button>
      </div>

      <div class="space-y-4">
        <div>
          <h3 class="font-medium mb-3">Mode de paiement</h3>
          <label class="flex items-center p-4 border-2 rounded-lg cursor-pointer mb-2 border-orange-500 bg-orange-50">
            <input type="radio" v-model="paymentMode" value="ESPECES" class="sr-only" />
            <span class="text-2xl mr-3">💵</span>
            <div><p class="font-medium">Espèces</p><p class="text-sm text-gray-500">Paiement au guichet</p></div>
          </label>
          <label class="flex items-center p-4 border-2 rounded-lg cursor-pointer mb-2">
            <input type="radio" v-model="paymentMode" value="MTN_MOMO" class="sr-only" />
            <span class="text-2xl mr-3">📱</span>
            <div><p class="font-medium">MTN MoMo</p><p class="text-sm text-gray-500">Mobile Money</p></div>
          </label>
          <label class="flex items-center p-4 border-2 rounded-lg cursor-pointer">
            <input type="radio" v-model="paymentMode" value="ORANGE_MONEY" class="sr-only" />
            <span class="text-2xl mr-3">📱</span>
            <div><p class="font-medium">Orange Money</p><p class="text-sm text-gray-500">Mobile Money</p></div>
          </label>
        </div>

        <div class="bg-gray-50 p-4 rounded-lg space-y-2">
          <div class="flex justify-between"><span>Tarif</span><span class="font-medium" v-if="selectedDepart">{{ formatPrice(selectedDepart.placesDisponibles * 1000) }}</span></div>
          <div class="flex justify-between"><span>Frais</span><span class="font-medium">500 FCFA</span></div>
          <div class="border-t pt-2 flex justify-between text-lg font-bold"><span>Total</span><span>{{ formatPrice(10500) }}</span></div>
        </div>

        <div class="flex gap-3">
          <Button variant="secondary" @click="currentStep.value = 4">Retour</Button>
          <Button variant="primary" @click="confirmSale" fullWidth>Confirmer la vente</Button>
        </div>
      </div>
    </Card>

    <!-- Step 6: Success -->
    <Card v-if="currentStep === 6" class="p-8 text-center">
      <div class="mx-auto w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mb-4">
        <svg class="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" /></svg>
      </div>
      <h2 class="text-2xl font-bold text-gray-900">Vente effectuée !</h2>
      <p class="mt-2 text-gray-600">Le billet a été généré</p>
      <div class="mt-6 p-4 bg-gray-50 rounded-lg text-left text-sm space-y-1">
        <div class="flex justify-between"><span class="text-gray-500">Siège</span><span class="font-medium">{{ selectedSiege?.numero }}</span></div>
        <div class="flex justify-between"><span class="text-gray-500">Passager</span><span class="font-medium">{{ passengerForm.prenom }} {{ passengerForm.nom }}</span></div>
        <div class="flex justify-between"><span class="text-gray-500">Mode</span><span class="font-medium capitalize">{{ paymentMode }}</span></div>
      </div>
      <div class="mt-6 flex gap-3">
        <Button variant="primary" @click="resetForm" fullWidth>Nouvelle vente</Button>
        <Button variant="secondary" @click="router.push('/guichetier')" fullWidth>Dashboard</Button>
      </div>
    </Card>
  </div>
</template>