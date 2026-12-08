<script setup lang="ts">
import { ref, reactive } from 'vue'
import { Card, Input, Button, Badge, Modal, Loading } from '~/components/ui'

const searchQuery = ref('')
const reservation = ref(null)
const showConfirmModal = ref(false)
const isCancelling = ref(false)

const mockReservations = {
  'RES-12345': {
    id: 'RES-12345',
    dateCreation: '2024-01-15T10:00:00Z',
    statut: 'CONFIRMEE',
    depart: { ligne: 'Yaoundé - Douala', date: '2024-01-20T08:00:00Z', gareDepart: 'Gare Yaoundé Central' },
    siege: 12,
    passager: { nom: 'Dupont', prenom: 'Jean', cni: '123456789' },
    montant: 15000,
    paiement: { mode: 'MTN_MOMO', statut: 'REUSSI' },
  },
  'RES-67890': {
    id: 'RES-67890',
    dateCreation: '2024-01-14T14:30:00Z',
    statut: 'EN_ATTENTE_PAIEMENT',
    depart: { ligne: 'Douala - Bamenda', date: '2024-01-18T14:00:00Z', gareDepart: 'Gare Douala Central' },
    siege: 5,
    passager: { nom: 'Martin', prenom: 'Marie', cni: '987654321' },
    montant: 10000,
    paiement: { mode: 'ESPECES', statut: 'INITIE' },
  },
}

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' })
}

function formatPrice(price: number): string {
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'XOF', minimumFractionDigits: 0 }).format(price)
}

function searchReservation() {
  if (!searchQuery.value.trim()) return
  reservation.value = mockReservations[searchQuery.value.toUpperCase()] || null
  if (!reservation.value) {
    alert('Réservation non trouvée')
  }
}

async function confirmCancellation() {
  isCancelling.value = true
  await new Promise(r => setTimeout(r, 1000))
  isCancelling.value = false
  showConfirmModal.value = false
  alert('Annulation effectuée. Remboursement initié si applicable.')
  reservation.value = null
  searchQuery.value = ''
}
</script>

<template>
  <div class="space-y-6 max-w-2xl mx-auto">
    <!-- Header -->
    <div>
      <h1 class="text-2xl font-bold text-gray-900">Annulation de réservation</h1>
      <p class="text-gray-600 mt-1">Recherchez une réservation par son ID pour l'annuler</p>
    </div>

    <!-- Search -->
    <Card class="p-6">
      <div class="flex gap-3">
        <Input
          v-model="searchQuery"
          placeholder="Ex: RES-12345"
          label="ID de réservation"
        />
        <Button variant="primary" @click="searchReservation">
          <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
          Rechercher
        </Button>
      </div>
    </Card>

    <!-- Reservation Details -->
    <Card v-if="reservation" class="p-6 space-y-6">
      <div class="flex items-center justify-between">
        <h2 class="text-lg font-semibold text-gray-900">Réservation trouvée</h2>
        <Badge :variant="reservation.statut === 'CONFIRMEE' ? 'success' : 'warning'">
          {{ reservation.statut }}
        </Badge>
      </div>

      <div class="grid grid-cols-2 gap-4 text-sm">
        <div>
          <p class="text-gray-500">Passager</p>
          <p class="font-medium">{{ reservation.passager.prenom }} {{ reservation.passager.nom }}</p>
        </div>
        <div>
          <p class="text-gray-500">CNI</p>
          <p class="font-medium">{{ reservation.passager.cni }}</p>
        </div>
        <div>
          <p class="text-gray-500">Trajet</p>
          <p class="font-medium">{{ reservation.depart.ligne }}</p>
        </div>
        <div>
          <p class="text-gray-500">Départ</p>
          <p class="font-medium">{{ formatDateTime(reservation.depart.date) }}</p>
        </div>
        <div>
          <p class="text-gray-500">Gare départ</p>
          <p class="font-medium">{{ reservation.depart.gareDepart }}</p>
        </div>
        <div>
          <p class="text-gray-500">Siège</p>
          <p class="font-medium">{{ reservation.siege }}</p>
        </div>
        <div>
          <p class="text-gray-500">Paiement</p>
          <p class="font-medium">{{ reservation.paiement.mode }} ({{ reservation.paiement.statut }})</p>
        </div>
        <div>
          <p class="text-gray-500">Montant</p>
          <p class="font-bold text-lg">{{ formatPrice(reservation.montant) }}</p>
        </div>
      </div>

      <div class="p-4 bg-amber-50 border border-amber-200 rounded-lg">
        <h3 class="font-medium text-amber-900 mb-2">Conditions d'annulation</h3>
        <ul class="text-sm text-amber-800 space-y-1">
          <li>• Annulation gratuite jusqu'à 2h avant le départ</li>
          <li>• Frais de 20% entre 2h et 30min avant le départ</li>
          <li>• Aucun remboursement moins de 30min avant le départ</li>
          <li>• Remboursement sous 48h sur le mode de paiement initial</li>
        </ul>
      </div>

      <Button variant="danger" @click="showConfirmModal = true" fullWidth>
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
        </svg>
        Annuler cette réservation
      </Button>
    </Card>

    <!-- Confirm Modal -->
    <Modal
      v-model="showConfirmModal"
      title="Confirmer l'annulation"
      description="Cette action est irréversible. Le siège sera libéré immédiatement."
    >
      <div class="space-y-3 text-sm">
        <p>Êtes-vous sûr de vouloir annuler la réservation <strong>{{ reservation?.id }}</strong> ?</p>
        <p class="text-amber-600">
          Montant à rembourser: {{ formatPrice(reservation?.montant || 0) }}
        </p>
      </div>

      <template #footer>
        <Button variant="secondary" @click="showConfirmModal = false" :disabled="isCancelling">Annuler</Button>
        <Button variant="danger" @click="confirmCancellation" :loading="isCancelling">Confirmer l'annulation</Button>
      </template>
    </Modal>

    <!-- Empty State -->
    <div v-if="!reservation" class="text-center py-12">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
      </svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">Aucune réservation sélectionnée</h3>
      <p class="mt-1 text-sm text-gray-500">Entrez un ID de réservation pour commencer</p>
    </div>
  </div>
</template>