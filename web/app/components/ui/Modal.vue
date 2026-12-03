<script setup lang="ts">
interface Props {
  modelValue: boolean
  title?: string
  description?: string
  size?: 'sm' | 'md' | 'lg' | 'xl' | 'full'
  closeOnOverlayClick?: boolean
  closeOnEscape?: boolean
  showCloseButton?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  closeOnOverlayClick: true,
  closeOnEscape: true,
  showCloseButton: true,
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  close: []
}>()

const modalClasses = computed(() => {
  const sizes = {
    sm: 'max-w-sm',
    md: 'max-w-md',
    lg: 'max-w-lg',
    xl: 'max-w-xl',
    full: 'max-w-4xl',
  }
  return sizes[props.size]
})

const close = () => {
  emit('update:modelValue', false)
  emit('close')
}

const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape' && props.closeOnEscape) {
    close()
  }
  // Trap focus
  if (event.key === 'Tab') {
    const focusableElements = modalRef.value?.querySelectorAll(
      'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
    )
    if (focusableElements?.length) {
      const firstElement = focusableElements[0] as HTMLElement
      const lastElement = focusableElements[focusableElements.length - 1] as HTMLElement

      if (event.shiftKey && document.activeElement === firstElement) {
        event.preventDefault()
        lastElement.focus()
      } else if (!event.shiftKey && document.activeElement === lastElement) {
        event.preventDefault()
        firstElement.focus()
      }
    }
  }
}

const modalRef = ref<HTMLElement | null>(null)

onMounted(() => {
  if (props.modelValue) {
    document.body.style.overflow = 'hidden'
    // Focus first focusable element
    nextTick(() => {
      const firstFocusable = modalRef.value?.querySelector(
        'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
      ) as HTMLElement
      firstFocusable?.focus()
    })
  }
})

onUnmounted(() => {
  document.body.style.overflow = ''
})

watch(() => props.modelValue, (value: boolean) => {
  if (value) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = ''
  }
})
</script>

<template>
  <Transition name="modal" appear>
    <div
      v-if="modelValue"
      class="fixed inset-0 z-50 overflow-y-auto"
      @keydown="handleKeydown"
      role="dialog"
      aria-modal="true"
      :aria-labelledby="title ? 'modal-title' : undefined"
      :aria-describedby="description ? 'modal-description' : undefined"
    >
      <!-- Overlay -->
      <div
        class="fixed inset-0 bg-black/50 transition-opacity"
        @click="props.closeOnOverlayClick && close"
        aria-hidden="true"
      />

      <!-- Modal Panel -->
      <div class="flex min-h-full items-center justify-center p-4">
        <div
          ref="modalRef"
          :class="['w-full bg-white rounded-xl shadow-xl transform transition-all', modalClasses]"
        >
          <!-- Header -->
          <div v-if="title || props.showCloseButton" class="flex items-start justify-between p-6 border-b border-gray-100">
            <div>
              <h2
                v-if="title"
                id="modal-title"
                class="text-lg font-semibold text-gray-900"
              >
                {{ title }}
              </h2>
              <p
                v-if="description"
                id="modal-description"
                class="mt-1 text-sm text-gray-500"
              >
                {{ description }}
              </p>
            </div>

            <button
              v-if="props.showCloseButton"
              @click="close"
              class="p-1 text-gray-400 hover:text-gray-600 rounded-lg hover:bg-gray-100 transition-colors"
              aria-label="Fermer"
            >
              <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>

          <!-- Content -->
          <div class="p-6">
            <slot />
          </div>

          <!-- Footer -->
          <div v-if="$slots.footer" class="flex items-center justify-end space-x-3 p-6 border-t border-gray-100 bg-gray-50 rounded-b-xl">
            <slot name="footer" />
          </div>
        </div>
      </div>
    </div>
  </Transition>

  <style module>
  .modal-enter-active,
  .modal-leave-active {
    transition: opacity 0.2s ease;
  }
  .modal-enter-from,
  .modal-leave-to {
    opacity: 0;
  }
  .modal-enter-from .modal-panel,
  .modal-leave-to .modal-panel {
    transform: scale(0.95) translateY(-10px);
  }
  .modal-panel {
    transition: transform 0.2s ease;
  }
  </style>
</template>