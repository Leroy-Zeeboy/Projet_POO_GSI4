<script setup lang="ts">
import { h, ref, provide, type VNode } from 'vue'

interface Toast {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  message?: string
  duration?: number
  action?: { label: string; onClick: () => void }
}

const toasts = ref<Toast[]>([])

const toastClasses = (type: Toast['type']) => {
  const base = 'flex items-start gap-3 p-4 rounded-lg shadow-lg border-l-4 animate-slide-in'
  const types = {
    success: 'bg-green-50 border-green-500 text-green-800',
    error: 'bg-red-50 border-red-500 text-red-800',
    warning: 'bg-yellow-50 border-yellow-500 text-yellow-800',
    info: 'bg-blue-50 border-blue-500 text-blue-800',
  }
  return `${base} ${types[type]}`
}

const iconComponents: Record<Toast['type'], () => VNode> = {
  success: () => h('svg', { class: 'h-5 w-5 flex-shrink-0 mt-0.5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
    h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z' })
  ]),
  error: () => h('svg', { class: 'h-5 w-5 flex-shrink-0 mt-0.5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
    h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z' })
  ]),
  warning: () => h('svg', { class: 'h-5 w-5 flex-shrink-0 mt-0.5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
    h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z' })
  ]),
  info: () => h('svg', { class: 'h-5 w-5 flex-shrink-0 mt-0.5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
    h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z' })
  ]),
}

const removeToast = (id: string) => {
  const index = toasts.value.findIndex((t: Toast) => t.id === id)
  if (index > -1) toasts.value.splice(index, 1)
}

const addToast = (toast: Omit<Toast, 'id'>) => {
  const id = Math.random().toString(36).slice(2)
  const newToast = { ...toast, id }
  toasts.value.push(newToast)

  if (toast.duration !== 0) {
    setTimeout(() => removeToast(id), toast.duration ?? 5000)
  }

  return id
}

// Provide toast functions globally
provide('toast', {
  success: (title: string, message?: string, options?: Partial<Toast>) =>
    addToast({ type: 'success', title, message, ...options }),
  error: (title: string, message?: string, options?: Partial<Toast>) =>
    addToast({ type: 'error', title, message, ...options }),
  warning: (title: string, message?: string, options?: Partial<Toast>) =>
    addToast({ type: 'warning', title, message, ...options }),
  info: (title: string, message?: string, options?: Partial<Toast>) =>
    addToast({ type: 'info', title, message, ...options }),
  remove: removeToast,
})
</script>

<template>
  <div
    class="fixed top-4 right-4 z-50 flex flex-col gap-2 w-full max-w-sm pointer-events-none"
    aria-live="polite"
    aria-atomic="true"
  >
    <TransitionGroup name="toast" tag="div">
      <div
        v-for="toast in toasts"
        :key="toast.id"
        :class="toastClasses(toast.type)"
        class="pointer-events-auto"
        role="alert"
      >
        <component :is="iconComponents[toast.type]" aria-hidden="true" />

        <div class="flex-1 min-w-0">
          <p class="font-medium">{{ toast.title }}</p>
          <p v-if="toast.message" class="mt-1 text-sm opacity-90">{{ toast.message }}</p>
        </div>

        <div class="flex items-center gap-2 flex-shrink-0">
          <button
            v-if="toast.action"
            @click="toast.action.onClick"
            class="text-sm font-medium underline hover:no-underline"
          >
            {{ toast.action.label }}
          </button>

          <button
            @click="removeToast(toast.id)"
            class="p-1 opacity-50 hover:opacity-100 rounded transition-opacity"
            aria-label="Fermer"
          >
            <svg class="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
      </div>
    </TransitionGroup>
  </div>

  <style module>
  .toast-enter-active,
  .toast-leave-active {
    transition: all 0.3s ease;
  }
  .toast-enter-from {
    opacity: 0;
    transform: translateX(100%);
  }
  .toast-leave-to {
    opacity: 0;
    transform: translateX(100%);
  }
  .toast-move {
    transition: transform 0.3s ease;
  }
  .animate-slide-in {
    animation: slideIn 0.3s ease-out;
  }
  @keyframes slideIn {
    from {
      opacity: 0;
      transform: translateX(100%);
    }
    to {
      opacity: 1;
      transform: translateX(0);
    }
  }
  </style>
</template>