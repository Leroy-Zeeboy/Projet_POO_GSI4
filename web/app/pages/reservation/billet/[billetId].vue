<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useApi } from '~/composables/useApi'
import { useReservationStore } from '~/stores/reservation'
import type { Billet } from '~/utils/types'

const route = useRoute()
const router = useRouter()
const { get } = useApi()
const reservationStore = useReservationStore()

const billetId = route.params.billetId as string
const billet = ref<Billet | null>(reservationStore.currentBillet)
const loading = ref(!billet.value)
const error = ref<string | null>(null)
const qrCodeDataUrl = ref<string>('')

async function loadBillet() {
  if (billet.value?.id === billetId) return
  loading.value = true
  try {
    const data = await get<Billet>(`/billets/${billetId}`, { useMock: true })
    billet.value = data
    reservationStore.setCurrentBillet(data)
    generateQRCode()
  } catch (e: any) {
    error.value = e.error?.message || 'Billet introuvable'
  } finally {
    loading.value = false
  }
}

function generateQRCode() {
  if (!billet.value) return
  const payload = JSON.stringify({
    billetId: billet.value.id,
    departId: billet.value.departId,
    signature: billet.value.qrSignature,
  })
  // Utiliser une lib QR code ou API
  qrCodeDataUrl.value = `https://api.qrserver.com/v1/create-qr-code/?size=256x256&data=${encodeURIComponent(payload)}`
}

function formatDate(dateStr: string) {
  return new Date(dateStr).toLocaleString('fr-FR', {
    weekday: 'long', day: '2-digit', month: 'long', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  })
}

function getStatutLabel(statut: string) {
  const labels: Record<string, string> = {
    EMIS: 'Émis',
    EMBARQUE: 'Embarqué',
    ANNULE: 'Annulé',
    REPORTE: 'Reporté',
  }
  return labels[statut] || statut
}

function getStatutClass(statut: string) {
  const classes: Record<string, string> = {
    EMIS: 'badge-info',
    EMBARQUE: 'badge-success',
    ANNULE: 'badge-danger',
    REPORTE: 'badge-warning',
  }
  return classes[statut] || 'badge-gray'
}

function downloadBillet() {
  window.print()
}

function shareBillet() {
  if (navigator.share && billet.value) {
    navigator.share({
      title: `Billet VoyageCam - ${billet.value.id}`,
      text: `Mon billet pour le trajet ${billet.value.departId}`,
      url: window.location.href,
    })
  } else {
    navigator.clipboard.writeText(window.location.href)
    alert('Lien copié dans le presse-papiers')
  }
}

onMounted(() => {
  loadBillet()
})
</script>

<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm border-b border-gray-100 sticky top-0 z-10">
      <div class="container-main">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-4">
            <NuxtLink to="/" class="text-2xl font-bold text-blue-600">VoyageCam</NuxtLink>
            <div class="hidden md:flex items-center gap-2 text-sm text-gray-600">
              <span class="badge-success">1. Siège</span>
              <span class="text-gray-300">→</span>
              <span class="badge-success">2. Paiement</span>
              <span class="text-gray-300">→</span>
              <span class="badge-info font-medium">3. Billet</span>
            </div>
          </div>
        </div>
      </div>
    </header>

    <main class="container-main page-section">
      <div class="max-w-2xl mx-auto">
        <div v-if="loading" class="flex justify-center py-12">
          <div class="flex items-center gap-3">
            <svg class="animate-spin h-8 w-8 text-blue-600" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
            <span class="text-gray-600">Chargement du billet...</span>
          </div>
        </div>

        <div v-else-if="error" class="text-center py-12">
          <svg class="mx-auto h-12 w-12 text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"></path></svg>
          <h3 class="mt-2 text-lg font-medium text-gray-900">{{ error }}</h3>
          <NuxtLink to="/" class="btn-primary mt-4 inline-block">Nouvelle recherche</NuxtLink>
        </div>

        <div v-else-if="billet" class="space-y-6">
          <div class="card">
            <div class="card-body p-6">
              <div class="text-center mb-6">
                <div class="inline-flex items-center gap-2 mb-3">
                  <span :class="getStatutClass(billet.statut)">{{ getStatutLabel(billet.statut) }}</span>
                </div>
                <h1 class="text-2xl font-bold text-gray-900">Billet Électronique</h1>
                <p class="text-gray-500 mt-1">VoyageCam - Transport Interurbain</p>
              </div>

              <div class="border-t border-b border-gray-200 py-6 mb-6">
                <div class="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <p class="text-gray-500">Passager</p>
                    <p class="font-medium text-gray-900">{{ billet.passager.prenom }} {{ billet.passager.nom }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">Téléphone</p>
                    <p class="font-medium text-gray-900">{{ billet.passager.telephone }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">CNI</p>
                    <p class="font-medium text-gray-900">{{ billet.passager.cni }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">Siège</p>
                    <p class="font-medium text-gray-900">{{ billet.siegeNumero }}</p>
                  </div>
                </div>
              </div>

              <div class="border-b border-gray-200 py-6 mb-6">
                <div class="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <p class="text-gray-500">Trajet</p>
                    <p class="font-medium text-gray-900" v-if="billet.depart">Trajet #{{ billet.departId.slice(0, 8) }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">Date de départ</p>
                    <p class="font-medium text-gray-900" v-if="billet.depart">{{ formatDate(billet.depart.dateDepart) }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">Date d'émission</p>
                    <p class="font-medium text-gray-900">{{ formatDate(billet.dateEmission) }}</p>
                  </div>
                  <div>
                    <p class="text-gray-500">Référence</p>
                    <p class="font-medium text-gray-900">{{ billet.id.slice(0, 12).toUpperCase() }}</p>
                  </div>
                </div>
              </div>

              <div class="text-center py-6">
                <h3 class="text-lg font-medium text-gray-900 mb-3">QR Code d'embarquement</h3>
                <div class="inline-block p-4 bg-white rounded-lg border border-gray-200">
                  <img :src="qrCodeDataUrl" alt="QR Code billet" class="w-48 h-48" />
                </div>
                <p class="mt-3 text-sm text-gray-500">
                  Présentez ce QR code au contrôleur lors de l'embarquement
                </p>
              </div>

              <div class="p-4 bg-amber-50 border border-amber-200 rounded-lg text-sm text-amber-800">
                <p class="font-medium mb-1">Instructions importantes :</p>
                <ul class="list-disc list-inside space-y-1">
                  <li>Arrivez au moins 30 minutes avant le départ</li>
                  <li>Munissez-vous de votre pièce d'identité (CNI)</li>
                  <li>Le billet est personnel et non transférable</li>
                  <li>Vente en ligne fermée 30 min avant le départ</li>
                </ul>
              </div>
            </div>
          </div>

          <div class="flex gap-3">
            <button @click="downloadBillet" class="btn-secondary flex-1">
              <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path></svg>
              Télécharger / Imprimer
            </button>
            <button @click="shareBillet" class="btn-primary flex-1">
              <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z"></path></svg>
              Partager
            </button>
          </div>

          <div class="text-center">
            <NuxtLink to="/" class="btn-outline">Nouvelle réservation</NuxtLink>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>