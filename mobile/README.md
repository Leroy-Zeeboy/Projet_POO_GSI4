# mobile — LogeCampus

Application React Native (Expo) de l'étudiant : écrans E01 à E16. Propriétaire : Patricia.

```bash
npm install
npx expo install --fix   # aligne les versions sur le SDK Expo installé
npx expo start           # puis « a » pour Android
npm run lint
npm test
```

- Un écran = `src/screens/<ID><Nom>.tsx`. Onglets : Catalogue, Visites, Dossier, Paiements, Plus.
- Sur l'émulateur Android, la passerelle locale est `http://10.0.2.2:8080` (voir `app.json`).
- Penser à la 3G : images compressées, pagination, cache local.
