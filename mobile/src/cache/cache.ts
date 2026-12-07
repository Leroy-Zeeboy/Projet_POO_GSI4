// Cache local (3G, hors ligne) : chaque entrée garde sa date d'écriture et sa durée de vie.
// Jamais de jeton ni de numéro Mobile Money dans le cache (AGENTS.md, section 10).

export interface Stockage {
  getItem(cle: string): Promise<string | null>
  setItem(cle: string, valeur: string): Promise<void>
  removeItem(cle: string): Promise<void>
  getAllKeys(): Promise<readonly string[]>
}

type Entree<T> = { valeur: T; ecritLe: number; ttlMs: number }

export type LectureCache<T> = { valeur: T; perime: boolean }

export interface Cache {
  lire<T>(cle: string): Promise<LectureCache<T> | null>
  ecrire<T>(cle: string, valeur: T, ttlMs: number): Promise<void>
  vider(): Promise<void>
}

const PREFIXE = 'logecampus.cache.'

export function creerCache(stockage: Stockage, maintenant: () => number = Date.now): Cache {
  return {
    async lire<T>(cle: string) {
      const brut = await stockage.getItem(PREFIXE + cle)
      if (brut === null) return null
      try {
        const entree = JSON.parse(brut) as Entree<T>
        return { valeur: entree.valeur, perime: maintenant() - entree.ecritLe > entree.ttlMs }
      } catch {
        await stockage.removeItem(PREFIXE + cle)
        return null
      }
    },
    async ecrire<T>(cle: string, valeur: T, ttlMs: number) {
      const entree: Entree<T> = { valeur, ecritLe: maintenant(), ttlMs }
      await stockage.setItem(PREFIXE + cle, JSON.stringify(entree))
    },
    async vider() {
      const cles = await stockage.getAllKeys()
      await Promise.all(cles.filter((cle) => cle.startsWith(PREFIXE)).map((cle) => stockage.removeItem(cle)))
    },
  }
}

/** Stockage en mémoire, pour les tests et le mode bouchon. */
export function stockageMemoire(): Stockage {
  const donnees = new Map<string, string>()
  return {
    getItem: async (cle) => donnees.get(cle) ?? null,
    setItem: async (cle, valeur) => {
      donnees.set(cle, valeur)
    },
    removeItem: async (cle) => {
      donnees.delete(cle)
    },
    getAllKeys: async () => [...donnees.keys()],
  }
}
