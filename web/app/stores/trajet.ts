import { defineStore } from 'pinia'
import type { Depart, SearchDepartsParams, SearchDepartsResult, Gare, Ligne, Bus, Horaire } from '~/utils/types'
import { useApi } from '~/composables/useApi'
import { ref, computed } from 'vue'

// Mock data for development (before OpenAPI contracts)
const MOCK_GARES = [
  { id: 'gare_1', nom: 'Gare Yaoundé Central', ville: 'Yaoundé', adresse: 'Boulevard de la Réunification', latitude: 3.8667, longitude: 11.5167, agenceId: 'agence_1', active: true },
  { id: 'gare_2', nom: 'Gare Douala Central', ville: 'Douala', adresse: 'Boulevard de la Liberté', latitude: 4.0511, longitude: 9.7679, agenceId: 'agence_1', active: true },
  { id: 'gare_3', nom: 'Gare Bafoussam', ville: 'Bafoussam', adresse: 'Centre-ville', latitude: 5.4778, longitude: 10.4167, agenceId: 'agence_2', active: true },
  { id: 'gare_4', nom: 'Gare Bamenda', ville: 'Bamenda', adresse: 'Commercial Avenue', latitude: 5.9631, longitude: 10.1589, agenceId: 'agence_2', active: true },
  { id: 'gare_5', nom: 'Gare Garoua', ville: 'Garoua', adresse: 'Rue de l\'Hôpital', latitude: 9.3014, longitude: 13.3978, agenceId: 'agence_3', active: true },
  { id: 'gare_6', nom: 'Gare Maroua', ville: 'Maroua', adresse: 'Centre-ville', latitude: 10.5911, longitude: 14.3158, agenceId: 'agence_3', active: true },
]

const MOCK_LIGNES = [
  { id: 'ligne_1', code: 'YAO-DLA', nom: 'Yaoundé - Douala', gareDepartId: 'gare_1', gareArriveeId: 'gare_2', distanceKm: 270, dureeEstimeeMinutes: 240, active: true },
  { id: 'ligne_2', code: 'YAO-BAF', nom: 'Yaoundé - Bafoussam', gareDepartId: 'gare_1', gareArriveeId: 'gare_3', distanceKm: 285, dureeEstimeeMinutes: 300, active: true },
  { id: 'ligne_3', code: 'DLA-BAM', nom: 'Douala - Bamenda', gareDepartId: 'gare_2', gareArriveeId: 'gare_4', distanceKm: 360, dureeEstimeeMinutes: 360, active: true },
  { id: 'ligne_4', code: 'YAO-GAR', nom: 'Yaoundé - Garoua', gareDepartId: 'gare_1', gareArriveeId: 'gare_5', distanceKm: 950, dureeEstimeeMinutes: 900, active: true },
  { id: 'ligne_5', code: 'DLA-MAR', nom: 'Douala - Maroua', gareDepartId: 'gare_2', gareArriveeId: 'gare_6', distanceKm: 1100, dureeEstimeeMinutes: 1080, active: true },
]

const MOCK_BUS = [
  { id: 'bus_1', immatriculation: 'LT-123-AB', nombreSieges: 70, classe: 'VIP', agenceId: 'agence_1', active: true, createdAt: '2024-01-15T08:00:00Z' },
  { id: 'bus_2', immatriculation: 'LT-456-CD', nombreSieges: 70, classe: 'CLASSIQUE', agenceId: 'agence_1', active: true, createdAt: '2024-01-20T08:00:00Z' },
  { id: 'bus_3', immatriculation: 'LT-789-EF', nombreSieges: 65, classe: 'VIP', agenceId: 'agence_2', active: true, createdAt: '2024-02-01T08:00:00Z' },
]

const MOCK_HORAIRES = [
  { id: 'hor_1', ligneId: 'ligne_1', heureDepart: '06:00', heureArriveeEstimee: '10:00', jours: [1,2,3,4,5,6,7], active: true },
  { id: 'hor_2', ligneId: 'ligne_1', heureDepart: '08:00', heureArriveeEstimee: '12:00', jours: [1,2,3,4,5,6,7], active: true },
  { id: 'hor_3', ligneId: 'ligne_1', heureDepart: '10:00', heureArriveeEstimee: '14:00', jours: [1,2,3,4,5,6,7], active: true },
  { id: 'hor_4', ligneId: 'ligne_1', heureDepart: '14:00', heureArriveeEstimee: '18:00', jours: [1,2,3,4,5,6,7], active: true },
  { id: 'hor_5', ligneId: 'ligne_2', heureDepart: '07:00', heureArriveeEstimee: '12:00', jours: [1,2,3,4,5,6,7], active: true },
  { id: 'hor_6', ligneId: 'ligne_3', heureDepart: '08:00', heureArriveeEstimee: '14:00', jours: [1,2,3,4,5,6,7], active: true },
]

function generateMockDeparts(params: SearchDepartsParams): SearchDepartsResult[] {
  const today = new Date()
  const dateStr = params.dateDepart || today.toISOString().split('T')[0]

  const ligne = MOCK_LIGNES.find(l =>
    l.gareDepartId === params.gareDepartId && l.gareArriveeId === params.gareArriveeId
  )

  if (!ligne) return []

  const horaires = MOCK_HORAIRES.filter(h => h.ligneId === ligne.id)
  const gareDepart = MOCK_GARES.find(g => g.id === params.gareDepartId)!
  const gareArrivee = MOCK_GARES.find(g => g.id === params.gareArriveeId)!

  return horaires.map((horaire, index) => {
    const bus = MOCK_BUS[index % MOCK_BUS.length]
    const placesTotal = bus.nombreSieges
    const placesDisponibles = Math.floor(Math.random() * (placesTotal - 10)) + 10

    const depart: Depart = {
      id: `dep_${ligne.id}_${horaire.id}_${dateStr}`,
      ligneId: ligne.id,
      horaireId: horaire.id,
      busId: bus.id,
      dateDepart: `${dateStr}T${horaire.heureDepart}:00`,
      statut: 'PLANIFIE',
      placesDisponibles,
      placesTotal,
      createdAt: new Date().toISOString(),
    }

    return {
      depart,
      ligne,
      gareDepart,
      gareArrivee,
      bus,
      placesDisponibles,
      tarifVip: 15000,
      tarifClassique: 10000,
      tarifEnfant: 7500,
    }
  })
}

function generateMockSieges(departId: string) {
  const depart = MOCK_DEPARTS_CACHE.get(departId)
  const bus = depart?.bus || MOCK_BUS[0]
  const sieges = []

  for (let i = 1; i <= bus.nombreSieges; i++) {
    const rand = Math.random()
    let statut: 'LIBRE' | 'BLOQUE' | 'OCCUPE' = 'LIBRE'
    if (rand < 0.15) statut = 'OCCUPE'
    else if (rand < 0.25) statut = 'BLOQUE'

    sieges.push({
      id: `siege_${departId}_${i}`,
      departId,
      numero: i,
      statut,
      version: 1,
      bloqueJusqua: statut === 'BLOQUE' ? new Date(Date.now() + 10 * 60 * 1000).toISOString() : null,
      reservationId: statut === 'OCCUPE' ? `res_${Math.random().toString(36).slice(2)}` : null,
    })
  }
  return sieges
}

const MOCK_DEPARTS_CACHE = new Map<string, SearchDepartsResult>()

export const useTrajetStore = defineStore('trajet', () => {
  const { get, post, getPaginated } = useApi()

  // State
  const gares = ref<Gare[]>([])
  const lignes = ref<Ligne[]>([])
  const searchResults = ref<SearchDepartsResult[]>([])
  const selectedDepart = ref<Depart | null>(null)
  const siegesDisponibles = ref<import('~/utils/types').Siege[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const searchParams = ref<Partial<SearchDepartsParams>>({})
  const currentPage = ref(0)
  const totalPages = ref(0)

  // Getters
  const garesByVille = computed(() => {
    const grouped = new Map<string, Gare[]>()
    gares.value.forEach(gare => {
      if (!grouped.has(gare.ville)) grouped.set(gare.ville, [])
      grouped.get(gare.ville)!.push(gare)
    })
    return grouped
  })

  const villesDisponibles = computed(() => Array.from(garesByVille.value.keys()).sort())

  const garesForVille = (ville: string) => garesByVille.value.get(ville) || []

  const hasResults = computed(() => searchResults.value.length > 0)

  // Actions
  const loadGares = async () => {
    isLoading.value = true
    error.value = null
    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        gares.value = MOCK_GARES
        lignes.value = MOCK_LIGNES
      } else {
        const response = await getPaginated<Gare>('/gares', 0, 100)
        gares.value = response.content
        const lignesResponse = await getPaginated<Ligne>('/lignes', 0, 100)
        lignes.value = lignesResponse.content
      }
    } catch (e) {
      error.value = 'Erreur lors du chargement des gares'
      console.error(e)
    } finally {
      isLoading.value = false
    }
  }

  const searchDeparts = async (params: SearchDepartsParams) => {
    isLoading.value = true
    error.value = null
    searchParams.value = params

    try {
      const config = useRuntimeConfig()
      if (config.public.useMock) {
        // Simulate API delay
        await new Promise(r => setTimeout(r, 500))
        const results = generateMockDeparts(params)
        results.forEach(r => MOCK_DEPARTS_CACHE.set(r.depart.id, r))
        searchResults.value = results
        totalPages.value = 1
        currentPage.value = 0
      } else {
        const response = await getPaginated<SearchDepartsResult>('/departs/search', params.page || 0, params.size || 20, { params })
        searchResults.value = response.content
        totalPages.value = response.totalPages
        currentPage.value = response.page
      }
    } catch (e) {
      error.value = 'Erreur lors de la recherche'
      console.error(e)
    } finally {
      isLoading.value = false
    }
  }

  const loadSiegesForDepart = async (departId: string) => {
    isLoading.value = true
    error.value = null

    try {
      const depart = MOCK_DEPARTS_CACHE.get(departId)
      if (!depart) {
        // Try to find in search results
        const found = searchResults.value.find(r => r.depart.id === departId)
        if (found) selectedDepart.value = found.depart
      } else {
        selectedDepart.value = depart.depart
      }

      const config = useRuntimeConfig()
      if (config.public.useMock) {
        await new Promise(r => setTimeout(r, 300))
        siegesDisponibles.value = generateMockSieges(departId)
      } else {
        const sieges = await get<import('~/utils/types').Siege[]>(`/departs/${departId}/sieges`)
        siegesDisponibles.value = sieges
      }
    } catch (e) {
      error.value = 'Erreur lors du chargement des sièges'
      console.error(e)
    } finally {
      isLoading.value = false
    }
  }

  const selectDepart = (depart: Depart) => {
    selectedDepart.value = depart
  }

  const clearSearch = () => {
    searchResults.value = []
    searchParams.value = {}
    currentPage.value = 0
    totalPages.value = 0
    error.value = null
  }

  const clearSelection = () => {
    selectedDepart.value = null
    siegesDisponibles.value = []
  }

  return {
    // State
    gares,
    lignes,
    searchResults,
    selectedDepart,
    siegesDisponibles,
    isLoading,
    error,
    searchParams,
    currentPage,
    totalPages,

    // Getters
    garesByVille,
    villesDisponibles,
    garesForVille,
    hasResults,

    // Actions
    loadGares,
    searchDeparts,
    loadSiegesForDepart,
    selectDepart,
    clearSearch,
    clearSelection,
  }
})