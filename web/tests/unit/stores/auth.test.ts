import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '~/stores/auth'

describe('useAuthStore - extended', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  describe('role extraction', () => {
    it('should handle empty realm_access', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: {},
        resource_access: {},
      }

      store.setUser(mockUser)

      expect(store.roles).toEqual([])
      expect(store.isVoyageur).toBe(false)
    })

    it('should handle missing realm_access', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        // realm_access missing
        resource_access: {},
      }

      store.setUser(mockUser)

      expect(store.roles).toEqual([])
    })

    it('should handle missing resource_access', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR'] },
        // resource_access missing
      }

      store.setUser(mockUser)

      expect(store.roles).toEqual(['VOYAGEUR'])
    })

    it('should merge realm and client roles (current implementation includes duplicates)', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR', 'GUICHETIER'] },
        resource_access: { 'voyagecam-backend': { roles: ['GUICHETIER', 'ADMIN_AGENCE'] } },
      }

      store.setUser(mockUser)

      expect(store.roles).toContain('VOYAGEUR')
      expect(store.roles).toContain('GUICHETIER')
      expect(store.roles).toContain('ADMIN_AGENCE')
      // Current implementation doesn't deduplicate, so GUICHETIER appears twice
      expect(store.roles.length).toBe(4)
    })

    it('should filter out unknown roles', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR', 'UNKNOWN', 'INVALID_ROLE', 'RANDOM'] },
        resource_access: {},
      }

      store.setUser(mockUser)

      expect(store.roles).toEqual(['VOYAGEUR'])
    })
  })

  describe('role getters', () => {
    it('should correctly identify all role types', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: { 'voyagecam-backend': { roles: ['GUICHETIER', 'CONTROLEUR', 'CHAUFFEUR', 'ADMIN_AGENCE', 'SUPER_ADMIN'] } },
      })

      expect(store.isVoyageur).toBe(true)
      expect(store.isGuichetier).toBe(true)
      expect(store.isControleur).toBe(true)
      expect(store.isChauffeur).toBe(true)
      expect(store.isAdminAgence).toBe(true)
      expect(store.isSuperAdmin).toBe(true)
    })

    it('should return false for all roles when unauthenticated', () => {
      const store = useAuthStore()

      expect(store.isVoyageur).toBe(false)
      expect(store.isGuichetier).toBe(false)
      expect(store.isControleur).toBe(false)
      expect(store.isChauffeur).toBe(false)
      expect(store.isAdminAgence).toBe(false)
      expect(store.isSuperAdmin).toBe(false)
    })
  })

  describe('hasRole / hasAnyRole', () => {
    it('hasRole should return true for exact match', () => {
      const store = useAuthStore()
      store.roles = ['VOYAGEUR', 'GUICHETIER']

      expect(store.hasRole('VOYAGEUR')).toBe(true)
      expect(store.hasRole('GUICHETIER')).toBe(true)
      expect(store.hasRole('CONTROLEUR')).toBe(false)
    })

    it('hasAnyRole should return true when any role matches', () => {
      const store = useAuthStore()
      store.roles = ['VOYAGEUR']

      expect(store.hasAnyRole(['VOYAGEUR', 'CONTROLEUR'])).toBe(true)
      expect(store.hasAnyRole(['GUICHETIER', 'ADMIN_AGENCE'])).toBe(false)
    })

    it('hasAnyRole should return false for empty array', () => {
      const store = useAuthStore()
      store.roles = ['VOYAGEUR']

      expect(store.hasAnyRole([])).toBe(false)
    })
  })

  describe('displayName / username / userEmail', () => {
    it('should format displayName correctly', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'jdupont',
        email: 'jean.dupont@test.com',
        given_name: 'Jean',
        family_name: 'Dupont',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: {},
      })

      expect(store.displayName).toBe('Jean Dupont')
      expect(store.username).toBe('jdupont')
      expect(store.userEmail).toBe('jean.dupont@test.com')
    })

    it('should handle missing given_name/family_name', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'jdupont',
        email: 'jean.dupont@test.com',
        given_name: '',
        family_name: '',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: {},
      })

      expect(store.displayName).toBe(' ')
    })

    it('should return defaults when unauthenticated', () => {
      const store = useAuthStore()

      expect(store.displayName).toBe('Utilisateur')
      expect(store.username).toBe('')
      expect(store.userEmail).toBe('')
    })
  })

  describe('agenceId extraction', () => {
    it('should extract agenceId from user token', () => {
      const store = useAuthStore()
      const mockUser = {
        sub: 'user123',
        preferred_username: 'guichetier1',
        email: 'guichetier@test.com',
        given_name: 'Guichetier',
        family_name: 'Test',
        realm_access: { roles: ['GUICHETIER'] },
        resource_access: { 'voyagecam-backend': { roles: ['ADMIN_AGENCE'] } },
        agenceId: 'agence-paris-01',
      }

      store.setUser(mockUser)

      expect(store.agenceId).toBe('agence-paris-01')
    })

    it('should be null when agenceId not present', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'voyageur1',
        email: 'voyageur@test.com',
        given_name: 'Voyageur',
        family_name: 'Test',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: {},
      })

      expect(store.agenceId).toBeNull()
    })
  })

  describe('isInitialized', () => {
    it('should be false initially', () => {
      const store = useAuthStore()
      expect(store.isInitialized).toBe(false)
    })

    it('should be true after setUser', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: {},
      })

      expect(store.isInitialized).toBe(true)
    })

    it('should be false after clearUser', () => {
      const store = useAuthStore()
      store.setUser({
        sub: 'user123',
        preferred_username: 'test',
        email: 'test@test.com',
        given_name: 'Test',
        family_name: 'User',
        realm_access: { roles: ['VOYAGEUR'] },
        resource_access: {},
      })
      store.clearUser()

      expect(store.isInitialized).toBe(false)
    })
  })
})