<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { Card, Button, Badge, Loading } from '~/components/ui'
import { useRouter } from 'vue-router'

const router = useRouter()

const billets = ref([
  {
    id: 'bil_1',
    reservationId: 'res_1',
    departId: 'dep_1',
    siegeNumero: 12,
    passager: { nom: 'Dupont', prenom: 'Jean' },
    qrCode: '{"billetId":"bil_1"}',
    qrSignature: 'HMAC123',
    statut: 'EMIS' as const,
    dateEmission: '2024-01-15T10:00:00Z',
    dateEmbarquement: null,
    depart: {
      dateDepart: '2024-01-20T08:00:00Z',
      ligne: { nom: 'Yaoundé - Douala', gareDepart: { nom: 'Gare Yaoundé Central' }, gareArrivee: { nom: 'Gare Douala Central' } },
      bus: { immatriculation: 'LT-123-AB', classe: 'VIP' },
    },
  },
  {
    id: 'bil_2',
    reservationId: 'res_2',
    departId: 'dep_2',
    siegeNumero: 5,
    passager: { nom: 'Dupont', prenom: 'Jean' },
    qrCode: '{"billetId":"bil_2"}',
    qrSignature: 'HMAC456',
    statut: 'EMBARQUE' as const,
    dateEmission: '2024-01-10T14:00:00Z',
    dateEmbarquement: '2024-01-15T07:55:00Z',
    depart: {
      dateDepart: '2024-01-15T08:00:00Z',
      ligne: { nom: 'Douala - Bamenda', gareDepart: { nom: 'Gare Douala Central' }, gareArrivee: { nom: 'Gare Bamenda' } },
      bus: { immatriculation: 'LT-456-CD', classe: 'CLASSIQUE' },
    },
  },
  {
    id: 'bil_3',
    reservationId: 'res_3',
    departId: 'dep_3',
    siegeNumero: 23,
    passager: { nom: 'Dupont', prenom: 'Jean' },
    qrCode: '{"billetId":"bil_3"}',
    qrSignature: 'HMAC789',
    statut: 'ANNULE' as const,
    dateEmission: '2024-01-05T09:00:00Z',
    dateEmbarquement: null,
    depart: {
      dateDepart: '2024-01-10T14:00:00Z',
      ligne: { nom: 'Yaoundé - Bafoussam', gareDepart: { nom: 'Gare Yaoundé Central' }, gareArrivee: { nom: 'Gare Bafoussam' } },
      bus: { immatriculation: 'LT-789-EF', classe: 'VIP' },
    },
  },
])

const filter = ref<'all' | 'upcoming' | 'past' | 'cancelled'>('all')

const filteredBillets = computed(() => {
  const now = new Date()
  switch (filter.value) {
    case 'upcoming':
      return billets.value.filter(b => b.statut !== 'ANNULE' && b.statut !== 'EMBARQUE' && new Date(b.depart.dateDepart) > now)
    case 'past':
      return billets.value.filter(b => b.statut === 'EMBARQUE' || new Date(b.depart.dateDepart) < now)
    case 'cancelled':
      return billets.value.filter(b => b.statut === 'ANNULE')
    default:
      return billets.value
  }
})

const statutConfig = {
  EMIS: { variant: 'success' as const, label: 'Émis', icon: '✅' },
  EMBARQUE: { variant: 'info' as const, label: 'Embarqué', icon: '🚌' },
  ANNULE: { variant: 'danger' as const, label: 'Annulé', icon: '❌' },
  REPORTE: { variant: 'warning' as const, label: 'Reporté', icon: '📅' },
}

function formatDateTime(dateStr: string): string {
  return new Date(dateStr).toLocaleString('fr-FR', {
    weekday: 'short',
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDuration(minutes: number): string {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return m > 0 ? `${h}h${m.toString().padStart(2, '0')}` : `${h}h`
}

async function viewBillet(billetId: string) {
  router.push(`/voyageur/billet/${billetId}`)
}

async function cancelBillet(billetId: string) {
  if (confirm('Êtes-vous sûr de vouloir annuler ce billet ?')) {
    // In real app, call API
    const billet = billets.value.find(b => b.id === billetId)
    if (billet) billet.statut = 'ANNULE'
  }
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Mes Billets</h1>
        <p class="text-gray-600 mt-1">{{ filteredBillets.length }} billet{{ filteredBillets.length > 1 ? 's' : '' }}</p>
      </div>
      <Button variant="primary" @click="router.push('/voyageur/rechercher')">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
        </svg>
        Nouveau trajet
      </Button>
    </div>

    <!-- Filters -->
    <div class="flex flex-wrap gap-2" role="tablist" aria-label="Filtrer les billets">
      <button
        v-for="f in ['all', 'upcoming', 'past', 'cancelled']"
        :key="f"
        :class="[
          'px-4 py-2 rounded-lg text-sm font-medium transition-colors',
          filter === f
            ? 'bg-blue-600 text-white'
            : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
        ]"
        @click="filter = f as any"
        role="tab"
        :aria-selected="filter === f"
      >
        {{ f === 'all' ? 'Tous' : f === 'upcoming' ? 'À venir' : f === 'past' ? 'Passés' : 'Annulés' }}
      </button>
    </div>

    <!-- Billets List -->
    <div v-if="filteredBillets.length > 0" class="space-y-4">
      <Card
        v-for="billet in filteredBillets"
        :key="billet.id"
        class="p-4 hover:shadow-md transition-shadow"
      >
        <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <!-- Route & Date -->
          <div class="flex items-center gap-4">
            <div class="p-3 bg-blue-100 rounded-lg">
              <svg class="h-6 w-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
              </svg>
            </div>
            <div>
              <h3 class="font-semibold text-gray-900">{{ billet.depart.ligne.nom }}</h3>
              <p class="text-sm text-gray-500">
                {{ billet.depart.ligne.gareDepart.nom }} → {{ billet.depart.ligne.gareArrivee.nom }}
              </p>
              <p class="text-sm text-gray-500">{{ formatDateTime(billet.depart.dateDepart) }}</p>
            </div>
          </div>

          <!-- Seat & Bus -->
          <div class="flex items-center gap-4 text-sm text-gray-600 hidden sm:flex">
            <span class="flex items-center gap-1">
              <svg class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
              Siège {{ billet.siegeNumero }}
            </span>
            <span class="flex items-center gap-1">
              <svg class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m-4 0v-6a2 2 0 012-2h2a2 2 0 012 2v6" />
              </svg>
              {{ billet.depart.bus.immatriculation }}
            </span>
            <Badge :variant="billet.depart.bus.classe === 'VIP' ? 'success' : 'default'" size="sm">
              {{ billet.depart.bus.classe }}
            </Badge>
          </div>

          <!-- Status & Actions -->
          <div class="flex items-center gap-3">
            <Badge :variant="statutConfig[billet.statut].variant" :dot="true">
              {{ statutConfig[billet.statut].label }}
            </Badge>

            <div class="flex items-center gap-2">
              <Button
                v-if="billet.statut === 'EMIS'"
                variant="primary"
                size="sm"
                @click="viewBillet(billet.id)"
              >
                Voir billet
              </Button>
              <Button
                v-if="billet.statut === 'EMIS'"
                variant="outline"
                size="sm"
                @click="cancelBillet(billet.id)"
              >
                Annuler
              </Button>
              <Button
                v-else-if="billet.statut === 'EMBARQUE'"
                variant="secondary"
                size="sm"
                @click="viewBillet(billet.id)"
              >
                Voir
              </Button>
            </div>
          </div>
        </div>

        <!-- Mobile Details -->
        <div class="md:hidden mt-4 pt-4 border-t border-gray-100 space-y-2 text-sm text-gray-600">
          <div class="flex justify-between">
            <span>Siège</span>
            <span class="font-medium">{{ billet.siegeNumero }}</span>
          </div>
          <div class="flex justify-between">
            <span>Bus</span>
            <span class="font-medium">{{ billet.depart.bus.immatriculation }}</span>
          </div>
          <div class="flex justify-between">
            <span>Classe</span>
            <span class="font-medium">
              <Badge :variant="billet.depart.bus.classe === 'VIP' ? 'success' : 'default'" size="sm">
                {{ billet.depart.bus.classe }}
              </Badge>
            </span>
          </div>
        </div>
      </Card>
    </div>

    <!-- Empty State -->
    <div v-else class="text-center py-12">
      <svg class="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
      </svg>
      <h3 class="mt-2 text-sm font-medium text-gray-900">
        {{ filter === 'all' ? 'Aucun billet' : filter === 'upcoming' ? 'Aucun billet à venir' : filter === 'past' ? 'Aucun billet passé' : 'Aucun billet annulé' }}
      </h3>
      <p class="mt-1 text-sm text-gray-500">
        {{ filter === 'all' ? 'Commencez par réserver votre premier trajet' : 'Changez de filtre ou effectuez une réservation' }}
      </p>
      <Button variant="primary" class="mt-4" @click="router.push('/voyageur/rechercher')">
        Rechercher un trajet
      </Button>
    </div>
  </div>
</template>