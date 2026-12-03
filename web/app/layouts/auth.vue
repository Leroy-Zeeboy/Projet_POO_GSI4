<script setup lang="ts">
// Auth layout for login, register, password reset pages
</script>

<template>
  <div class="min-h-screen bg-gray-50 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
    <div class="sm:mx-auto sm:w-full sm:max-w-md">
      <NuxtLink to="/" class="flex justify-center">
        <svg class="h-12 w-12 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
        </svg>
      </NuxtLink>
      <h2 class="mt-6 text-center text-3xl font-extrabold text-gray-900">VoyageCam</h2>
      <p class="mt-2 text-center text-sm text-gray-600">
        Plateforme de réservation de voyages interurbains
      </p>
    </div>

    <div class="mt-8 sm:mx-auto sm:w-full sm:max-w-md">
      <div class="bg-white py-8 px-6 shadow-sm rounded-lg">
        <NuxtPage />
      </div>
    </div>
  </div>
</template>