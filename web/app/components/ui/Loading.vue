<script setup lang="ts">
interface Props {
  size?: 'sm' | 'md' | 'lg' | 'xl'
  variant?: 'spinner' | 'dots' | 'pulse' | 'skeleton'
  text?: string
  overlay?: boolean
  fullScreen?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  variant: 'spinner',
  overlay: false,
  fullScreen: false,
})

const sizeClasses = computed(() => {
  const sizes = {
    spinner: { sm: 'h-4 w-4', md: 'h-8 w-8', lg: 'h-12 w-12', xl: 'h-16 w-16' },
    dots: { sm: 'h-1.5 w-1.5', md: 'h-2 w-2', lg: 'h-3 w-3', xl: 'h-4 w-4' },
    pulse: { sm: 'h-4 w-4', md: 'h-8 w-8', lg: 'h-12 w-12', xl: 'h-16 w-16' },
    skeleton: { sm: 'h-4 w-full', md: 'h-8 w-full', lg: 'h-12 w-full', xl: 'h-16 w-full' },
  }
  return sizes[props.variant][props.size]
})

const containerClasses = computed(() => {
  const base = 'flex items-center justify-center'
  const overlay = props.overlay ? 'absolute inset-0 bg-white/80 backdrop-blur-sm z-40' : ''
  const fullScreen = props.fullScreen ? 'fixed inset-0 bg-white/90 backdrop-blur-sm z-50' : ''
  return `${base} ${overlay} ${fullScreen}`
})
</script>

<template>
  <div
    :class="containerClasses"
    :aria-busy="true"
    :aria-live="text ? 'polite' : 'off'"
  >
    <div class="flex flex-col items-center gap-3">
      <!-- Spinner variant -->
      <div v-if="variant === 'spinner'" class="relative">
        <svg
          :class="sizeClasses"
          class="animate-spin text-blue-600"
          xmlns="http://www.w3.org/2000/svg"
          fill="none"
          viewBox="0 0 24 24"
          aria-hidden="true"
        >
          <circle
            class="opacity-25"
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            stroke-width="4"
          />
          <path
            class="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
          />
        </svg>
      </div>

      <!-- Dots variant -->
      <div v-else-if="variant === 'dots'" class="flex gap-1">
        <span
          v-for="i in 3"
          :key="i"
          :class="[sizeClasses, 'bg-blue-600 rounded-full animate-bounce']"
          :style="{ animationDelay: `${i * 150}ms` }"
          aria-hidden="true"
        />
      </div>

      <!-- Pulse variant -->
      <div v-else-if="variant === 'pulse'" class="relative">
        <div
          :class="[sizeClasses, 'bg-blue-600 rounded-full animate-pulse']"
          aria-hidden="true"
        />
      </div>

      <!-- Skeleton variant -->
      <div v-else-if="variant === 'skeleton'" class="w-full space-y-3">
        <div
          v-for="i in 3"
          :key="i"
          class="h-4 bg-gray-200 rounded animate-pulse"
          :style="{ width: `${60 + Math.random() * 30}%` }"
          aria-hidden="true"
        />
      </div>

      <!-- Loading text -->
      <p v-if="text" class="text-sm text-gray-500 text-center">
        {{ text }}
      </p>
    </div>
  </div>
</template>