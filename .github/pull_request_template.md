## Objet

<!-- Une phrase : ce que change cette PR et pourquoi. -->

## Exigences couvertes

<!-- EF-xx, RG-xx, écran (E01, B03…). -->

## Zones partagées touchées

- [ ] Aucune
- [ ] `backend/commun/`
- [ ] Contrat OpenAPI (`openapi.yaml`)
- [ ] Schéma d'événement ou `documentation/evenements.md`
- [ ] Migration Flyway

<!-- Si une case autre que « Aucune » est cochée : relecture de Gildas. -->

## Vérifications

- [ ] Tests du module modifié lancés (commande et résultat ci-dessous)
- [ ] RG-02 : aucun `telephone`, `numeroMobileMoney`, `numeroRetrait` dans les DTO, réponses, événements ou logs touchés
- [ ] Montants en FCFA entiers (`MontantFcfa` / entier), aucune valeur métier en dur
- [ ] Documentation de `documentation/` mise à jour si un contrat, une exigence ou une décision change

```
<!-- commande lancée et résultat -->
```

## Reste à faire / non vérifié
