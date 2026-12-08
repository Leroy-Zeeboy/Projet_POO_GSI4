import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useTheme } from './theme'

describe('thème', () => {
  beforeEach(() => {
    localStorage.clear()
    delete document.documentElement.dataset.theme
    setActivePinia(createPinia())
  })

  it('suit le réglage de l’appareil par défaut', () => {
    expect(useTheme().theme).toBe('systeme')
  })

  it('mémorise le thème sombre choisi', () => {
    useTheme().choisir('sombre')
    expect(document.documentElement.dataset.theme).toBe('sombre')
    expect(localStorage.getItem('logecampus.theme')).toBe('sombre')
  })
})
