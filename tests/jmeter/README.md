# JMeter — charge de la recherche (CdC 6.1)

Objectif : 95e centile inférieur à 1,5 s avec 10 000 annonces indexées. Propriétaire : Gildas.

```bash
# 1. Indexer 10 000 annonces de test dans l'Elasticsearch de DEV ou TEST (jamais en PROD)
python3 tests/jmeter/generer-annonces.py 10000 > /tmp/annonces.ndjson
curl -s -H 'Content-Type: application/x-ndjson' -XPOST http://localhost:9200/_bulk --data-binary @/tmp/annonces.ndjson > /dev/null

# 2. Lancer le plan (sans interface) et produire le rapport HTML
jmeter -n -t tests/jmeter/recherche.jmx -Jhote=localhost -Jport=8080 -Jutilisateurs=50 -Jduree=300 \
  [-Jjeton=<JWT ETUDIANT_INSCRIT>] -l /tmp/recherche.jtl -e -o /tmp/rapport-recherche
```

Lire le 95e centile (« 95th pct ») dans `/tmp/rapport-recherche/index.html`. Le parcours appelle le catalogue public
(campus, type, budget aléatoires), le compteur par campus et, si un jeton est fourni, la carte des inscrits.
