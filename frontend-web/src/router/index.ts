import { createRouter, createWebHistory, type RouteLocationNormalized } from 'vue-router'
import { useSession, type Role } from '@/stores/session'

declare module 'vue-router' {
  interface RouteMeta {
    /** Rôles autorisés (l'un d'eux suffit) ; absent = écran public. */
    roles?: Role[]
    titre?: string
    navigation?: { nom: string; texte: string }[]
  }
}

const Espace = () => import('@/layouts/EspaceAvecNavigation.vue')

/** Un écran = une route, nommée par son identifiant (documentation/interfaces.md, section 3). */
const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/', redirect: '/catalogue' },
    {
      path: '/catalogue',
      redirect: '/catalogue/e01',
      children: [
        { path: 'e01', name: 'E01', component: () => import('@/views/catalogue/E01Catalogue.vue'), meta: { titre: 'Catalogue' } },
        { path: 'e02', name: 'E02', component: () => import('@/views/catalogue/E02Inscription500Fcfa.vue'), meta: { titre: 'Inscription 500 FCFA', roles: ['ETUDIANT'] } },
        { path: 'e03/:logementId', name: 'E03', component: () => import('@/views/catalogue/E03FicheDetaillee.vue'), props: true, meta: { titre: 'Fiche détaillée' } },
        { path: 'e04', name: 'E04', component: () => import('@/views/catalogue/E04Paiement.vue'), meta: { titre: 'Paiement', roles: ['ETUDIANT_INSCRIT'] } },
      ],
    },
    {
      path: '/bailleur',
      component: Espace,
      redirect: '/bailleur/b02',
      meta: {
        roles: ['BAILLEUR'],
        titre: 'Espace bailleur',
        navigation: [
          { nom: 'B02', texte: 'Compte et vérification' },
          { nom: 'B03', texte: 'Publier' },
          { nom: 'B04', texte: 'Mes annonces' },
          { nom: 'B06', texte: 'Visites' },
          { nom: 'B05', texte: 'Dossiers reçus' },
          { nom: 'B07', texte: 'Baux' },
          { nom: 'B08', texte: 'Solde et retraits' },
          { nom: 'B09', texte: 'Incidents' },
        ],
      },
      children: [
        { path: 'b01', name: 'B01', component: () => import('@/views/bailleur/B01CreationDuCompte.vue'), meta: { titre: 'Création du compte', roles: ['ETUDIANT'] } },
        { path: 'b02', name: 'B02', component: () => import('@/views/bailleur/B02StatutDeVerification.vue'), meta: { titre: 'Statut de vérification' } },
        { path: 'b03', name: 'B03', component: () => import('@/views/bailleur/B03PublierUnLogement.vue'), meta: { titre: 'Publier un logement' } },
        { path: 'b04', name: 'B04', component: () => import('@/views/bailleur/B04MesAnnonces.vue'), meta: { titre: 'Mes annonces' } },
        { path: 'b05', name: 'B05', component: () => import('@/views/bailleur/B05DossiersRecus.vue'), meta: { titre: 'Dossiers reçus' } },
        { path: 'b06', name: 'B06', component: () => import('@/views/bailleur/B06Visites.vue'), meta: { titre: 'Visites' } },
        { path: 'b07', name: 'B07', component: () => import('@/views/bailleur/B07Baux.vue'), meta: { titre: 'Baux' } },
        { path: 'b08', name: 'B08', component: () => import('@/views/bailleur/B08SoldeEtRetraits.vue'), meta: { titre: 'Solde et retraits' } },
        { path: 'b09', name: 'B09', component: () => import('@/views/bailleur/B09Incidents.vue'), meta: { titre: 'Incidents' } },
      ],
    },
    {
      path: '/admin',
      component: Espace,
      redirect: '/admin/a01',
      meta: {
        roles: ['ADMIN'],
        titre: 'Administration',
        navigation: [
          { nom: 'A01', texte: 'Validation des bailleurs' },
          { nom: 'A02', texte: 'Compte de collecte' },
          { nom: 'A03', texte: 'Modération' },
          { nom: 'A04', texte: 'Tableau de bord' },
        ],
      },
      children: [
        { path: 'a01', name: 'A01', component: () => import('@/views/admin/A01ValidationDesBailleurs.vue'), meta: { titre: 'Validation des bailleurs' } },
        { path: 'a02', name: 'A02', component: () => import('@/views/admin/A02CompteDeCollecte.vue'), meta: { titre: 'Compte de collecte' } },
        { path: 'a03', name: 'A03', component: () => import('@/views/admin/A03Moderation.vue'), meta: { titre: 'Modération' } },
        { path: 'a04', name: 'A04', component: () => import('@/views/admin/A04TableauDeBord.vue'), meta: { titre: 'Tableau de bord' } },
      ],
    },
    {
      path: '/cite',
      component: Espace,
      redirect: '/cite/g01',
      meta: {
        roles: ['GESTIONNAIRE_CITE'],
        titre: 'Cité universitaire',
        navigation: [
          { nom: 'G01', texte: 'Session de candidatures' },
          { nom: 'G02', texte: 'Classement et attribution' },
          { nom: 'G03', texte: 'États des lieux' },
        ],
      },
      children: [
        { path: 'g01', name: 'G01', component: () => import('@/views/cite/G01SessionDeCandidatures.vue') },
        { path: 'g02', name: 'G02', component: () => import('@/views/cite/G02ClassementEtAttribution.vue') },
        { path: 'g03', name: 'G03', component: () => import('@/views/cite/G03EtatsDesLieux.vue') },
      ],
    },
    { path: '/inscription', name: 'C01', component: () => import('@/views/compte/C01CreerUnCompte.vue'), meta: { titre: 'Créer un compte' } },
    { path: '/connexion', name: 'Connexion', component: () => import('@/views/ConnexionRequise.vue'), meta: { titre: 'Connexion' } },
    { path: '/connexion/retour', name: 'ConnexionRetour', component: () => import('@/views/ConnexionRetour.vue') },
    { path: '/:chemin(.*)*', name: 'Introuvable', component: () => import('@/views/PageIntrouvable.vue'), meta: { titre: 'Page introuvable' } },
  ],
})

/** Contrôle d'accès de l'interface ; la passerelle et chaque service revérifient les rôles. */
export function accesAutorise(route: RouteLocationNormalized, roles: Role[]): boolean {
  const requis = route.matched.flatMap((r) => r.meta.roles ?? [])
  return requis.length === 0 || requis.some((r) => roles.includes(r))
}

router.beforeEach((vers) => {
  const session = useSession()
  if (accesAutorise(vers, session.roles)) return true
  return { name: 'Connexion', query: { suite: vers.fullPath, refus: session.connecte ? '1' : undefined } }
})

router.afterEach((vers) => {
  document.title = vers.meta.titre ? `${vers.meta.titre} — LogeCampus` : 'LogeCampus'
})

export default router
