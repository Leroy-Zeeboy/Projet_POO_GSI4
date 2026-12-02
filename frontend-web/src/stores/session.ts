import { defineStore } from 'pinia'

export type Role = 'ETUDIANT' | 'ETUDIANT_INSCRIT' | 'BAILLEUR' | 'GESTIONNAIRE_CITE' | 'ADMIN'

export const useSession = defineStore('session', {
  state: () => ({
    jeton: null as string | null,
    roles: [] as Role[],
  }),
  getters: {
    connecte: (s) => s.jeton !== null,
    a: (s) => (role: Role) => s.roles.includes(role),
  },
})
