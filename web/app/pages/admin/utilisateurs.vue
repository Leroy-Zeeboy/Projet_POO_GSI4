<script setup lang="ts">
import { ref } from 'vue'
import { Card, Button, Badge, Input, Select } from '~/components/ui'

const searchQuery = ref('')
const roleFilter = ref('all')
const statusFilter = ref('all')

const utilisateurs = ref([
  { id: 'user_1', nom: 'Admin Principal', email: 'admin@voyagecam.cm', telephone: '+237 6XX XX XX XX', roles: ['SUPER_ADMIN'], agence: null, actif: true, createdAt: '2024-01-01' },
  { id: 'user_2', nom: 'Marie Guichetier', email: 'marie.guichetier@voyagecam.cm', telephone: '+237 6XX XX XX XX', roles: ['GUICHETIER'], agence: 'Agence Yaoundé Central', actif: true, createdAt: '2024-01-05' },
  { id: 'user_3', nom: 'Jean Controleur', email: 'jean.controleur@voyagecam.cm', telephone: '+237 6XX XX XX XX', roles: ['CONTROLEUR'], agence: null, actif: true, createdAt: '2024-01-10' },
  { id: 'user_4', nom: 'Pierre Chauffeur', email: 'pierre.chauffeur@voyagecam.cm', telephone: '+237 6XX XX XX XX', roles: ['CHAUFFEUR'], agence: 'Agence Douala Akwa', actif: true, createdAt: '2024-01-15' },
  { id: 'user_5', nom: 'Sophie Admin Agence', email: 'sophie.admin@voyagecam.cm', telephone: '+237 6XX XX XX XX', roles: ['ADMIN_AGENCE'], agence: 'Agence Bafoussam', actif: false, createdAt: '2024-01-20' },
])

const roleOptions = ['VOYAGEUR', 'GUICHETIER', 'CONTROLEUR', 'CHAUFFEUR', 'ADMIN_AGENCE', 'SUPER_ADMIN']

function getRoleBadges(roles: string[]) {
  return roles.map(r => {
    const colors: Record<string, 'success' | 'info' | 'warning' | 'danger' | 'gray' | 'default'> = {
      SUPER_ADMIN: 'danger', ADMIN_AGENCE: 'warning', GUICHETIER: 'info', CONTROLEUR: 'success', CHAUFFEUR: 'default', VOYAGEUR: 'gray'
    }
    return { role: r, color: colors[r] || 'default' }
  })
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Gestion des utilisateurs</h1>
        <p class="text-gray-600 mt-1">{{ utilisateurs.length }} utilisateur{{ utilisateurs.length > 1 ? 's' : '' }}</p>
      </div>
      <Button variant="primary">
        <svg class="h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z" /></svg>
        Nouvel utilisateur
      </Button>
    </div>

    <Card class="p-4">
      <div class="flex flex-wrap gap-4">
        <Input v-model="searchQuery" placeholder="Rechercher par nom, email..." class="w-80" />
        <Select v-model="roleFilter" :options="[{ value: 'all', label: 'Tous rôles' }, ...roleOptions.map(r => ({ value: r, label: r }))]" placeholder="Filtrer par rôle" class="w-48" />
        <Select v-model="statusFilter" :options="[{ value: 'all', label: 'Tous statuts' }, { value: 'active', label: 'Actifs' }, { value: 'inactive', label: 'Inactifs' }]" placeholder="Statut" class="w-48" />
      </div>
    </Card>

    <Card class="p-4">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="text-left text-gray-500 border-b border-gray-200">
              <th class="pb-2 px-3">Nom</th>
              <th class="pb-2 px-3">Email</th>
              <th class="pb-2 px-3">Téléphone</th>
              <th class="pb-2 px-3">Rôles</th>
              <th class="pb-2 px-3">Agence</th>
              <th class="pb-2 px-3">Statut</th>
              <th class="pb-2 px-3">Créé le</th>
              <th class="pb-2 px-3">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100">
            <tr v-for="u in utilisateurs" :key="u.id" class="hover:bg-gray-50">
              <td class="py-3 px-3 font-medium">{{ u.nom }}</td>
              <td class="py-3 px-3">{{ u.email }}</td>
              <td class="py-3 px-3">{{ u.telephone }}</td>
              <td class="py-3 px-3">
                <div class="flex flex-wrap gap-1">
                  <Badge v-for="rb in getRoleBadges(u.roles)" :key="rb.role" :variant="rb.color" size="sm">{{ rb.role }}</Badge>
                </div>
              </td>
              <td class="py-3 px-3 text-gray-600">{{ u.agence || '—' }}</td>
              <td class="py-3 px-3"><Badge :variant="u.actif ? 'success' : 'danger'" :dot="true">{{ u.actif ? 'Actif' : 'Inactif' }}</Badge></td>
              <td class="py-3 px-3 text-gray-500">{{ u.createdAt }}</td>
              <td class="py-3 px-3"><Button variant="ghost" size="sm">Modifier</Button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </Card>
  </div>
</template>