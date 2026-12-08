import { defineStore } from 'pinia'

/** Thèmes clair et sombre (documentation/interfaces.md, section 1). « systeme » suit le réglage de l'appareil. */
export type Theme = 'clair' | 'sombre' | 'systeme'

const CLE = 'logecampus.theme'

function themeEnregistre(): Theme {
  const valeur = globalThis.localStorage?.getItem(CLE)
  return valeur === 'clair' || valeur === 'sombre' ? valeur : 'systeme'
}

export const useTheme = defineStore('theme', {
  state: () => ({ theme: themeEnregistre() as Theme }),
  actions: {
    choisir(theme: Theme) {
      this.theme = theme
      if (theme === 'systeme') {
        globalThis.localStorage?.removeItem(CLE)
        delete document.documentElement.dataset.theme
      } else {
        globalThis.localStorage?.setItem(CLE, theme)
        document.documentElement.dataset.theme = theme
      }
    },
    basculer() {
      const sombreActif =
        this.theme === 'sombre' ||
        (this.theme === 'systeme' && globalThis.matchMedia?.('(prefers-color-scheme: dark)').matches)
      this.choisir(sombreActif ? 'clair' : 'sombre')
    },
  },
})
