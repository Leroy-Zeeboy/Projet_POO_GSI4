<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import type { Siege } from '~/utils/types'

interface Props {
  seats: Siege[]
  selectedSeat?: Siege | null
  busLayout?: {
    rows: number
    seatsPerRow: number
    aisleAfter?: number // e.g., 2 for 2+2 layout
  }
  readonly?: boolean
  showLegend?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  busLayout: () => ({ rows: 10, seatsPerRow: 4, aisleAfter: 2 }),
  readonly: false,
  showLegend: true,
})

const emit = defineEmits<{
  select: [seat: Siege]
  deselect: []
}>()

const seatMapRef = ref<HTMLDivElement | null>(null)
const hoveredSeat = ref<Siege | null>(null)

const seatStatusConfig = {
  LIBRE: { bg: 'bg-green-100', border: 'border-green-400', text: 'text-green-800', hover: 'hover:bg-green-200', label: 'Disponible' },
  BLOQUE: { bg: 'bg-yellow-100', border: 'border-yellow-400', text: 'text-yellow-800', hover: '', label: 'Bloqué (10 min)' },
  OCCUPE: { bg: 'bg-red-100', border: 'border-red-400', text: 'text-red-800', hover: '', label: 'Occupé' },
}

const selectedSeatId = computed(() => props.selectedSeat?.id)

const handleSeatClick = (seat: Siege) => {
  if (props.readonly) return
  if (seat.statut !== 'LIBRE') return

  if (selectedSeatId.value === seat.id) {
    emit('deselect')
  } else {
    emit('select', seat)
  }
}

const handleSeatHover = (seat: Siege | null) => {
  hoveredSeat.value = seat
}

const getSeatPosition = (seat: Siege) => {
  const { rows, seatsPerRow, aisleAfter = 2 } = props.busLayout
  const seatNum = seat.numero
  const row = Math.floor((seatNum - 1) / seatsPerRow)
  const col = (seatNum - 1) % seatsPerRow

  // Adjust for aisle
  const adjustedCol = col >= aisleAfter ? col + 1 : col

  return { row, col: adjustedCol }
}

const seatStyle = (seat: Siege) => {
  const pos = getSeatPosition(seat)
  const config = seatStatusConfig[seat.statut]
  const isSelected = selectedSeatId.value === seat.id
  const isHovered = hoveredSeat.value?.id === seat.id && !props.readonly && seat.statut === 'LIBRE'

  return {
    gridRow: pos.row + 1,
    gridColumn: pos.col + 1,
  }
}

const seatClasses = (seat: Siege) => {
  const config = seatStatusConfig[seat.statut]
  const isSelected = selectedSeatId.value === seat.id
  const isHovered = hoveredSeat.value?.id === seat.id && !props.readonly && seat.statut === 'LIBRE'
  const isDisabled = seat.statut !== 'LIBRE' || props.readonly

  return [
    'seat-button relative flex items-center justify-center font-medium transition-all duration-200',
    'focus:outline-none focus:ring-2 focus:ring-offset-2',
    config.bg,
    config.border,
    config.text,
    config.hover,
    isSelected && 'ring-2 ring-blue-500 ring-offset-2 scale-105 shadow-lg',
    isHovered && 'scale-110 shadow-md',
    isDisabled && 'cursor-not-allowed opacity-70',
    'min-h-[44px] min-w-[44px] sm:min-h-[52px] sm:min-w-[52px]',
    'rounded-lg border-2',
  ].join(' ')
}

const maxRow = computed(() => Math.ceil(props.seats.length / props.busLayout.seatsPerRow))
const maxCol = computed(() => props.busLayout.seatsPerRow + (props.busLayout.aisleAfter ? 1 : 0))

const gridTemplateRows = computed(() => `repeat(${maxRow.value}, 1fr)`)
const gridTemplateColumns = computed(() => `repeat(${maxCol.value}, 1fr)`)

watch(() => props.selectedSeat, (newSeat) => {
  if (!newSeat && seatMapRef.value) {
    // Focus back to first available seat when deselected
    const firstAvailable = seatMapRef.value.querySelector('[data-seat-id]:not([disabled])') as HTMLElement
    firstAvailable?.focus()
  }
})
</script>

<template>
  <div class="w-full">
    <!-- Seat Map Container -->
    <div
      ref="seatMapRef"
      class="relative overflow-x-auto"
      role="application"
      aria-label="Plan des sièges du bus"
      @mouseleave="handleSeatHover(null)"
    >
      <div
        class="seat-map-grid inline-block p-4"
        :style="{
          display: 'grid',
          gridTemplateRows: gridTemplateRows,
          gridTemplateColumns: gridTemplateColumns,
          gap: '8px',
        }"
      >
        <!-- Seat Buttons -->
        <button
          v-for="seat in props.seats"
          :key="seat.id"
          :data-seat-id="seat.id"
          :class="seatClasses(seat)"
          :style="seatStyle(seat)"
          :disabled="seat.statut !== 'LIBRE' || props.readonly"
          :aria-label="`Siège ${seat.numero}, ${seatStatusConfig[seat.statut].label}`"
          :aria-pressed="selectedSeatId === seat.id"
          :aria-disabled="seat.statut !== 'LIBRE' || props.readonly"
          @click="handleSeatClick(seat)"
          @mouseenter="handleSeatHover(seat)"
          @focus="handleSeatHover(seat)"
          @blur="handleSeatHover(null)"
        >
          <span class="text-sm">{{ seat.numero }}</span>

          <!-- Selected indicator -->
          <span
            v-if="selectedSeatId === seat.id"
            class="absolute -top-1 -right-1 h-5 w-5 bg-blue-600 text-white rounded-full flex items-center justify-center text-xs"
            aria-hidden="true"
          >
            <svg class="h-3 w-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7" />
            </svg>
          </span>

          <!-- Blocked timeout indicator -->
          <span
            v-else-if="seat.statut === 'BLOQUE' && seat.bloqueJusqua"
            class="absolute -top-1 -right-1 h-5 w-5 bg-yellow-500 text-white rounded-full flex items-center justify-center text-[10px]"
            aria-hidden="true"
          >
            ⏱
          </span>
        </button>

        <!-- Aisle spacer (empty grid cells) -->
        <div
          v-for="row in maxRow"
          :key="`aisle-${row}`"
          :style="{ gridRow: row, gridColumn: (props.busLayout.aisleAfter || 2) + 1 }"
          class="w-full h-full"
          aria-hidden="true"
        />
      </div>

      <!-- Front of bus indicator -->
      <div class="text-center py-2 text-sm text-gray-500 border-t border-gray-100">
        <span class="px-3 py-1 bg-gray-100 rounded-full">🚌 Avant du bus</span>
      </div>
    </div>

    <!-- Legend -->
    <div v-if="showLegend" class="mt-4 flex flex-wrap gap-4 text-sm" role="group" aria-label="Légende des statuts de sièges">
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-green-100 border-green-400" aria-hidden="true"></span>
        <span class="text-gray-700">Disponible</span>
      </div>
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-yellow-100 border-yellow-400" aria-hidden="true"></span>
        <span class="text-gray-700">Bloqué (10 min)</span>
      </div>
      <div class="flex items-center gap-2">
        <span class="w-5 h-5 rounded-lg border-2 bg-red-100 border-red-400" aria-hidden="true"></span>
        <span class="text-gray-700">Occupé</span>
      </div>
      <div v-if="selectedSeatId" class="flex items-center gap-2 ml-auto">
        <span class="w-5 h-5 rounded-lg border-2 bg-green-100 border-green-400 ring-2 ring-blue-500 ring-offset-2" aria-hidden="true"></span>
        <span class="text-blue-700 font-medium">Sélectionné</span>
      </div>
    </div>

    <!-- Selected Seat Info -->
    <div v-if="props.selectedSeat" class="mt-4 p-4 bg-blue-50 border border-blue-200 rounded-lg" role="status" aria-live="polite">
      <div class="flex items-center justify-between">
        <div>
          <p class="font-medium text-blue-900">Siège {{ props.selectedSeat.numero }} sélectionné</p>
          <p class="text-sm text-blue-700">Confirmez pour bloquer ce siège pendant 10 minutes</p>
        </div>
        <Button
          variant="primary"
          size="sm"
          @click="$emit('deselect')"
          aria-label="Désélectionner le siège"
        >
          Annuler
        </Button>
      </div>
    </div>
  </div>
</template>