/** recherche-service : catalogue public (E01), sans jeton. */
import { api } from '../client'
import type { CampusResume, CartePublique, Equipement, FiltresCatalogue, PageCartesInscrits, PageCartesPubliques } from '../types'

export const rechercherCatalogue = (filtres: FiltresCatalogue) =>
  api<PageCartesPubliques>('/api/catalogue/logements', { requete: { ...filtres } })

export const lireCartePublique = (id: string) => api<CartePublique>(`/api/catalogue/logements/${id}`)

export const listerCampus = () => api<CampusResume[]>('/api/catalogue/campus')

/** Recherche des inscrits (EF-22) : mêmes filtres, plus les équipements. */
export const rechercherInscrit = (filtres: FiltresCatalogue & { equipements?: Equipement[] }) =>
  api<PageCartesInscrits>('/api/catalogue/inscrits/logements', { requete: { ...filtres } })
