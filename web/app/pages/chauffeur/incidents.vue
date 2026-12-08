<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Card, Button, Badge, Input, Select, Modal } from '~/components/ui'

const showNewIncident = ref(false)
const currentStep = ref(1)

const incidentForm = reactive({
  type: 'PANNE' as 'PANNE' | 'ACCIDENT' | 'RETARD' | 'SECURITE' | 'AUTRE',
  gravite: 'MINEURE' as 'MINEURE' | 'MAJEURE' | 'CRITIQUE',
  description: '',
  localisation: '',
  passagersImpactes: 0,
})

const myIncidents = ref([
  { id: 'inc_1', date: '2024-01-15T10:30:00Z', type: 'RETARD', gravite: 'MINEURE', description: 'Retard de 15min suite à trafic dense', statut: 'RESOLU', trajet: 'Yaoundé - Douala' },
  { id: 'inc_2', date: '2024-01-10T14:15:00Z', type: 'PANNE', gravite: 'MAJEURE', description: 'Pneu crevé sur autoroute, assistance demandée', statut: 'EN_COURS', trajet: 'Douala - Bamenda' },
])

const typeOptions = [
  { value: 'PANNE', label: 'Panne mécanique', icon: '🔧' },
  { value: 'ACCIDENT', label: 'Accident', icon: '🚨' },
  { value: 'RETARD', label: 'Retard important', icon: '⏰' },
  { value: 'SECURITE', label: 'Problème sécurité', icon: '🛡️' },
  { value: 'AUTRE', label: 'Autre', icon: '📝' },
]

const graviteOptions = [
  { value: 'MINEURE', label: 'Mineure', color: 'success' },
  { value: 'MAJEURE', label: 'Majeure', color: 'warning' },
  { value: 'CRITIQUE', label: 'Critique', color: 'danger' },
]

function nextStep() {
  if (currentStep.value === 1) currentStep.value = 2
  else if (currentStep.value === 2) currentStep.value = 3
}

function prevStep() {
  if (currentStep.value > 1) currentStep.value--
}

function submitIncident() {
  const newIncident = {
    id: 'inc_' + Date.now(),
    date: new Date().toISOString(),
    ...incidentForm,
    statut: 'SIGNALE',
    trajet: 'Trajet actuel',
  }
  myIncidents.value.unshift(newIncident)
  showNewIncident.value = false
  currentStep.value = 1
  Object.assign(incidentForm, { type: 'PANNE', gravite: 'MINEURE', description: '', localisation: '', passagersImpactes: 0 })
  alert('Incident signalé avec succès. L\'équipe de support a été notifiée.')
}

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' })
}

function getTypeLabel(type: string) {
  return typeOptions.find(t => t.value === type)?.label || type
}

function getGraviteColor(gravite: string) {
  return graviteOptions.find(g => g.value === gravite)?.color || 'gray'
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Signaler un incident</h1>
        <p class="text-gray-600 mt-1">Déclarez tout problème sur votre trajet</p>
      </div>
      <Button variant="primary" @click="showNewIncident = true">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
        Nouveau signalement
      </Button>
    </div>

    <!-- My Incidents -->
    <Card class="p-4">
      <h2 class="text-lg font-semibold mb-4">Mes signalements</h2>
      <div v-if="myIncidents.length > 0" class="space-y-3">
        <Card v-for="inc in myIncidents" :key="inc.id" class="p-4"
          :class="inc.statut === 'EN_COURS' ? 'border-l-4 border-yellow-400 bg-yellow-50' : inc.statut === 'RESOLU' ? 'border-l-4 border-green-400 bg-green-50' : ''">
          <div class="flex items-center justify-between mb-2">
            <span class="font-medium">{{ getTypeLabel(inc.type) }}</span>
            <Badge :variant="getGraviteColor(inc.gravite)" size="sm">{{ inc.gravite }}</Badge>
          </div>
          <p class="text-gray-600 mb-2">{{ inc.description }}</p>
          <div class="flex flex-wrap gap-4 text-sm text-gray-500">
            <span>{{ formatDateTime(inc.date) }}</span>
            <span>{{ inc.trajet }}</span>
            <Badge :variant="inc.statut === 'EN_COURS' ? 'warning' : inc.statut === 'RESOLU' ? 'success' : 'info'" size="sm">{{ inc.statut }}</Badge>
          </div>
        </Card>
      </div>
      <p v-else class="text-center py-4 text-gray-500">Aucun incident signalé</p>
    </Card>

    <!-- New Incident Modal -->
    <Modal v-model="showNewIncident" title="Nouveau signalement d'incident" :size="'lg'">
      <!-- Step 1: Type & Gravité -->
      <div v-if="currentStep === 1" class="space-y-6">
        <div>
          <h3 class="font-medium mb-3">Type d'incident</h3>
          <div class="grid grid-cols-2 gap-3">
            <label v-for="opt in typeOptions" :key="opt.value" class="p-4 border-2 rounded-lg cursor-pointer" :class="incidentForm.type === opt.value ? 'border-purple-500 bg-purple-50' : 'border-gray-200 hover:border-gray-300'">
              <input type="radio" v-model="incidentForm.type" :value="opt.value" class="sr-only" />
              <div class="flex items-center gap-3">
                <span class="text-2xl">{{ opt.icon }}</span>
                <span class="font-medium">{{ opt.label }}</span>
              </div>
            </label>
          </div>
        </div>
        <div>
          <h3 class="font-medium mb-3">Gravité</h3>
          <div class="grid grid-cols-3 gap-3">
            <label v-for="opt in graviteOptions" :key="opt.value" class="p-4 border-2 rounded-lg cursor-pointer text-center" :class="incidentForm.gravite === opt.value ? 'border-' + opt.color + '-500 bg-' + opt.color + '-50' : 'border-gray-200 hover:border-gray-300'">
              <input type="radio" v-model="incidentForm.gravite" :value="opt.value" class="sr-only" />
              <p class="font-medium capitalize">{{ opt.label }}</p>
            </label>
          </div>
        </div>
        <Button variant="primary" @click="nextStep" class="w-full">Suivant</Button>
      </div>

      <!-- Step 2: Details -->
      <div v-if="currentStep === 2" class="space-y-4">
        <Input v-model="incidentForm.localisation" label="Localisation" placeholder="Km 45, autoroute Yaoundé-Douala" required />
        <Input v-model="incidentForm.description" label="Description détaillée" placeholder="Décrivez l'incident..." required />
        <Input v-model.number="incidentForm.passagersImpactes" type="number" label="Passagers impactés (estimé)" placeholder="0" />
        <div class="flex gap-3">
          <Button variant="secondary" @click="prevStep">Retour</Button>
          <Button variant="primary" @click="nextStep" fullWidth>Suivant</Button>
        </div>
      </div>

      <!-- Step 3: Confirm -->
      <div v-if="currentStep === 3" class="space-y-4">
        <div class="p-4 bg-gray-50 rounded-lg">
          <h3 class="font-medium mb-3">Récapitulatif</h3>
          <div class="space-y-2 text-sm">
            <div class="flex justify-between"><span class="text-gray-500">Type</span><span class="font-medium">{{ getTypeLabel(incidentForm.type) }}</span></div>
            <div class="flex justify-between"><span class="text-gray-500">Gravité</span><span class="font-medium"><Badge :variant="getGraviteColor(incidentForm.gravite)">{{ incidentForm.gravite }}</Badge></span></div>
            <div class="flex justify-between"><span class="text-gray-500">Localisation</span><span class="font-medium">{{ incidentForm.localisation || '-' }}</span></div>
            <div class="flex justify-between"><span class="text-gray-500">Passagers impactés</span><span class="font-medium">{{ incidentForm.passagersImpactes }}</span></div>
          </div>
        </div>
        <div class="p-4 bg-red-50 border border-red-200 rounded-lg">
          <p class="text-sm text-red-700">En confirmant, vous alertez immédiatement le centre de contrôle et l'agence. Une équipe d'assistance sera dépêchée si nécessaire.</p>
        </div>
        <div class="flex gap-3">
          <Button variant="secondary" @click="prevStep">Modifier</Button>
          <Button variant="danger" @click="submitIncident" fullWidth>Confirmer et envoyer</Button>
        </div>
      </div>
    </Modal>
  </div>
</template>