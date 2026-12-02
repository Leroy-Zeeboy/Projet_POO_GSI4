import { createRouter, createWebHistory } from 'vue-router'

/** Un écran = une route, nommée par son identifiant (documentation/interfaces.md, section 3). */
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/catalogue' },
  {
    path: '/catalogue',
    redirect: '/catalogue/e01',
    children: [
      { path: 'e01', name: 'E01', component: () => import('@/views/catalogue/E01Catalogue.vue') },
      { path: 'e02', name: 'E02', component: () => import('@/views/catalogue/E02Inscription500Fcfa.vue') },
      { path: 'e03', name: 'E03', component: () => import('@/views/catalogue/E03FicheDtaille.vue') },
      { path: 'e04', name: 'E04', component: () => import('@/views/catalogue/E04Paiement.vue') },
    ],
  },
  {
    path: '/bailleur',
    redirect: '/bailleur/b01',
    children: [
      { path: 'b01', name: 'B01', component: () => import('@/views/bailleur/B01CrationDuCompte.vue') },
      { path: 'b02', name: 'B02', component: () => import('@/views/bailleur/B02StatutDeVrification.vue') },
      { path: 'b03', name: 'B03', component: () => import('@/views/bailleur/B03PublierUnLogement.vue') },
      { path: 'b04', name: 'B04', component: () => import('@/views/bailleur/B04MesAnnonces.vue') },
      { path: 'b05', name: 'B05', component: () => import('@/views/bailleur/B05DossiersReus.vue') },
      { path: 'b06', name: 'B06', component: () => import('@/views/bailleur/B06Visites.vue') },
      { path: 'b07', name: 'B07', component: () => import('@/views/bailleur/B07Baux.vue') },
      { path: 'b08', name: 'B08', component: () => import('@/views/bailleur/B08SoldeEtRetraits.vue') },
      { path: 'b09', name: 'B09', component: () => import('@/views/bailleur/B09Incidents.vue') },
    ],
  },
  {
    path: '/admin',
    redirect: '/admin/a01',
    children: [
      { path: 'a01', name: 'A01', component: () => import('@/views/admin/A01ValidationDesBailleurs.vue') },
      { path: 'a02', name: 'A02', component: () => import('@/views/admin/A02CompteDeCollecte.vue') },
      { path: 'a03', name: 'A03', component: () => import('@/views/admin/A03Modration.vue') },
      { path: 'a04', name: 'A04', component: () => import('@/views/admin/A04TableauDeBord.vue') },
    ],
  },
  {
    path: '/cite',
    redirect: '/cite/g01',
    children: [
      { path: 'g01', name: 'G01', component: () => import('@/views/cite/G01SessionDeCandidatures.vue') },
      { path: 'g02', name: 'G02', component: () => import('@/views/cite/G02ClassementEtAttribution.vue') },
      { path: 'g03', name: 'G03', component: () => import('@/views/cite/G03EtatsDesLieux.vue') },
    ],
  },
  ],
})

export default router
