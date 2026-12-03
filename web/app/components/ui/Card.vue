<script setup lang="ts">
interface Props {
  variant?: 'default' | 'outlined' | 'elevated'
  padding?: 'none' | 'sm' | 'md' | 'lg'
  hover?: boolean
  clickable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'default',
  padding: 'md',
  hover: false,
  clickable: false,
})

const cardClasses = computed(() => {
  const base = 'rounded-xl transition-all duration-200'

  const variants = {
    default: 'bg-white shadow-sm',
    outlined: 'bg-white border border-gray-200',
    elevated: 'bg-white shadow-lg',
  }

  const padding = {
    none: '',
    sm: 'p-4',
    md: 'p-6',
    lg: 'p-8',
  }

  const hover = props.hover || props.clickable
    ? 'hover:shadow-md hover:-translate-y-0.5 cursor-pointer'
    : ''

  return `${base} ${variants[props.variant]} ${padding[props.padding]} ${hover}`
})
</script>

<template>
  <div
    :class="cardClasses"
    :role="clickable ? 'button' : undefined"
    :tabindex="clickable ? 0 : undefined"
    @keydown.enter="clickable && $emit('click')"
    @keydown.space.prevent="clickable && $emit('click')"
    @click="clickable && $emit('click')"
  >
    <slot />
  </div>
</template>