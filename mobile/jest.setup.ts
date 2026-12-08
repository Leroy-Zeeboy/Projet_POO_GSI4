// Simulations des modules natifs pour Jest.
jest.mock('@react-native-async-storage/async-storage', () => require('@react-native-async-storage/async-storage/jest/async-storage-mock'))

jest.mock('expo-crypto', () => {
  let mockCompteur = 0
  return { randomUUID: () => `00000000-0000-4000-8000-${String(++mockCompteur).padStart(12, '0')}` }
})
