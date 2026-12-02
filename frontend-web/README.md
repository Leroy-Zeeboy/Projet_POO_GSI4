# frontend-web — LogeCampus

Site Vue 3 : espaces bailleur (B01–B09), administration (A01–A04), cité (G01–G03) et parcours de découverte étudiant (E01–E04). Propriétaire : Loïc (G01–G03 : Abigaël).

```bash
npm ci
npm run dev     # http://localhost:5173, /api redirigé vers la passerelle :8080
npm run lint
npm run test
npm run build
```

- Un écran = un fichier `src/views/<espace>/<ID><Nom>.vue` et une route nommée par son ID.
- Composants communs dans `src/components/` (carte logement, pastille de statut, fenêtre de flux, carte montant).
- Avant la disponibilité du backend, travailler contre les contrats OpenAPI avec des bouchons.
