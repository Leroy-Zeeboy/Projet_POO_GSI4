<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { onMounted, computed, ref } from 'vue'
import { Card, Button, Badge, Loading } from '~/components/ui'
import { useAuth } from '~/composables/useAuth'

const router = useRouter()
const route = useRoute()
const { getAuthHeader } = useAuth()

const billetId = computed(() => route.params.billetId as string)

// Mock billet data
const billet = ref({
  id: billetId.value,
  reservationId: `res_${billetId.value}`,
  departId: 'dep_1',
  siegeNumero: 12,
  passager: {
    nom: 'Dupont',
    prenom: 'Jean',
    email: 'jean.dupont@email.com',
    telephone: '+237 6XX XX XX XX',
    cni: '123456789',
    dateNaissance: '1990-01-01',
    contactUrgenceNom: 'Marie Dupont',
    contactUrgenceTelephone: '+237 6YY YY YY YY',
  },
  qrCode: JSON.stringify({ billetId: billetId.value, departId: 'dep_1', signature: 'HMAC123' }),
  qrSignature: 'HMAC123',
  statut: 'EMIS',
  dateEmission: new Date().toISOString(),
  dateEmbarquement: null,
})

const depart = ref({
  id: 'dep_1',
  ligneId: 'ligne_1',
  dateDepart: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString(),
  statut: 'PLANIFIE',
})

const ligne = ref({
  nom: 'Yaoundé - Douala',
  gareDepart: { nom: 'Gare Yaoundé Central', ville: 'Yaoundé' },
  gareArrivee: { nom: 'Gare Douala Central', ville: 'Douala' },
  dureeEstimeeMinutes: 240,
})

const bus = ref({
  immatriculation: 'LT-123-AB',
  classe: 'VIP',
})

const isLoading = ref(false)

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', {
    weekday: 'long',
    day: '2-digit',
    month: 'long',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDuration(minutes: number): string {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return m > 0 ? `${h}h${m.toString().padStart(2, '0')}` : `${h}h`
}

async function downloadBillet() {
  isLoading.value = true
  try {
    // In real app, generate PDF
    // For now, just show success
    alert('Fonctionnalité PDF à venir - Utilisez l\'impression du navigateur (Ctrl+P)')
  } finally {
    isLoading.value = false
  }
}

async function shareBillet() {
  if (navigator.share) {
    try {
      await navigator.share({
        title: `Billet ${billet.value.id}`,
        text: `Mon billet pour ${ligne.value.nom} le ${formatDateTime(depart.value.dateDepart)}`,
        url: window.location.href,
      })
    } catch (e) {
      // User cancelled
    }
  } else {
    // Fallback: copy to clipboard
    await navigator.clipboard.writeText(window.location.href)
    alert('Lien copié dans le presse-papiers')
  }
}

async function addToWallet() {
  // In real app, generate .pkpass for Apple Wallet / Google Pay
  alert('Ajout au portefeuille mobile - Fonctionnalité à venir')
}
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Mon Billet</h1>
        <p class="text-gray-600 mt-1">{{ billet.id }}</p>
      </div>
      <Badge :variant="billet.statut === 'EMIS' ? 'success' : 'info'" :dot="true">
        {{ billet.statut }}
      </Badge>
    </div>

    <!-- Billet Card - Printable -->
    <Card class="p-6 border-2 border-gray-200 print:shadow-none print:border-gray-300" id="billet-card">
      <!-- Header -->
      <div class="flex items-center justify-between mb-6 pb-4 border-b border-gray-200">
        <div class="flex items-center gap-3">
          <div class="p-2 bg-blue-100 rounded-lg">
            <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
            </svg>
          </div>
          <div>
            <h2 class="text-xl font-bold text-gray-900">VoyageCam</h2>
            <p class="text-sm text-gray-500">Billet électronique</p>
          </div>
        </div>
        <div class="text-right">
          <p class="text-sm text-gray-500">Émis le</p>
          <p class="font-medium">{{ new Date(billet.dateEmission).toLocaleDateString('fr-FR') }}</p>
        </div>
      </div>

      <!-- Route Info -->
      <div class="grid grid-cols-2 gap-4 mb-6 p-4 bg-gray-50 rounded-lg">
        <div>
          <p class="text-sm text-gray-500">DÉPART</p>
          <p class="font-semibold text-gray-900">{{ ligne.value.gareDepart.nom }}</p>
          <p class="text-sm text-gray-500">{{ ligne.value.gareDepart.ville }}</p>
        </div>
        <div class="text-right">
          <p class="text-sm text-gray-500">ARRIVÉE</p>
          <p class="font-semibold text-gray-900">{{ ligne.value.gareArrivee.nom }}</p>
          <p class="text-sm text-gray-500">{{ ligne.value.gareArrivee.ville }}</p>
        </div>
      </div>

      <!-- Journey Details -->
      <div class="grid grid-cols-2 gap-4 mb-6">
        <div class="space-y-2">
          <div class="flex justify-between">
            <span class="text-gray-500">Ligne</span>
            <span class="font-medium">{{ ligne.value.nom }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Date & Heure</span>
            <span class="font-medium">{{ formatDateTime(depart.dateDepart) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Durée</span>
            <span class="font-medium">{{ formatDuration(ligne.value.dureeEstimeeMinutes) }}</span>
          </div>
        </div>
        <div class="space-y-2 text-right">
          <div class="flex justify-between">
            <span class="text-gray-500">Bus</span>
            <span class="font-medium">{{ bus.value.immatriculation }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Classe</span>
            <span class="font-medium">
              <Badge :variant="bus.value.classe === 'VIP' ? 'success' : 'default'" size="sm">
                {{ bus.value.classe }}
              </Badge>
            </span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">Siège</span>
            <span class="font-bold text-xl text-blue-600">{{ billet.siegeNumero }}</span>
          </div>
        </div>
      </div>

      <!-- Passenger Info -->
      <div class="mb-6 p-4 bg-blue-50 border border-blue-100 rounded-lg">
        <h3 class="font-medium text-blue-900 mb-3">Passager</h3>
        <div class="grid grid-cols-2 gap-2 text-sm">
          <div>
            <span class="text-blue-700">Nom</span>
            <p class="font-medium">{{ billet.passager.nom }} {{ billet.passager.prenom }}</p>
          </div>
          <div>
            <span class="text-blue-700">CNI</span>
            <p class="font-medium">{{ billet.passager.cni }}</p>
          </div>
          <div>
            <span class="text-blue-700">Téléphone</span>
            <p class="font-medium">{{ billet.passager.telephone }}</p>
          </div>
          <div>
            <span class="text-blue-700">Contact urgence</span>
            <p class="font-medium">{{ billet.passager.contactUrgenceNom }} - {{ billet.passager.contactUrgenceTelephone }}</p>
          </div>
        </div>
      </div>

      <!-- QR Code -->
      <div class="flex items-center justify-center gap-8 mb-6">
        <div class="text-center">
          <p class="text-xs text-gray-500 mb-1">QR Code</p>
          <div class="w-32 h-32 bg-white p-2 border border-gray-200 rounded">
            <!-- QR Code placeholder - in real app use vue-qrcode or similar -->
            <svg class="w-full h-full" viewBox="0 0 128 128">
              <rect width="128" height="128" fill="white"/>
              <g fill="black">
                <!-- Finder patterns -->
                <rect x="0" y="0" width="24" height="24"/>
                <rect x="104" y="0" width="24" height="24"/>
                <rect x="0" y="104" width="24" height="24"/>
                <!-- Timing patterns -->
                <rect x="24" y="6" width="8" height="8"/>
                <rect x="6" y="24" width="8" height="8"/>
                <!-- Data pattern simulation -->
                <rect x="36" y="36" width="56" height="56" fill="none" stroke="black" stroke-width="2"/>
              </g>
            </svg>
          </div>
        </div>
        <div class="text-center">
          <p class="text-xs text-gray-500 mb-1">Code de sécurité</p>
          <p class="font-mono text-sm text-gray-900 tracking-wider">{{ billet.qrSignature }}</p>
        </div>
      </div>

      <!-- Footer -->
      <div class="border-t border-gray-200 pt-4 text-center text-sm text-gray-500">
        <p>Présentez ce billet (écran ou imprimé) avec votre CNI à l'embarquement</p>
        <p class="mt-1">Siège bloqué jusqu'à l'embarquement - Annulation possible jusqu'à 2h avant le départ</p>
      </div>
    </Card>

    <!-- Actions -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <Button variant="outline" @click="downloadBillet" :loading="isLoading" fullWidth>
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
        </svg>
        Télécharger PDF
      </Button>

      <Button variant="outline" @click="shareBillet" fullWidth>
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" />
        </svg>
        Partager
      </Button>

      <Button variant="outline" @click="addToWallet" fullWidth>
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
        </svg>
        Ajouter au wallet
      </Button>
    </div>

    <!-- Important Info -->
    <Card variant="outlined" class="p-4 bg-amber-50 border-amber-200">
      <div class="flex items-start gap-3">
        <svg class="h-5 w-5 text-amber-600 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
        </svg>
        <div>
          <h4 class="font-medium text-amber-900">Important</h4>
          <ul class="mt-2 text-sm text-amber-800 space-y-1">
            <li>• Arrivez au moins 30 minutes avant le départ</li>
            <li>• Munissez-vous de votre CNI physique</li>
            <li>• Le QR code doit être lisible (luminosité max, pas de capture d'écran floue)</li>
            <li>• En cas de problème, contactez le +237 6XX XX XX XX</li>
          </ul>
        </div>
      </div>
    </Card>

    <!-- Navigation -->
    <div class="flex gap-3">
      <Button variant="secondary" @click="router.push('/voyageur/mes-billets')" fullWidth>
        Mes billets
      </Button>
      <Button variant="primary" @click="router.push('/voyageur/rechercher')" fullWidth>
        Nouvelle réservation
      </Button>
    </div>
  </div>
</template>