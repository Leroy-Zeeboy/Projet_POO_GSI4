#!/usr/bin/env bash
# Vérifie que paiement-service tourne, que sa base est prête et que les protections répondent. Usage : ./verifier.sh
# Pour le parcours complet des paiements simulés (MTN MoMo et Orange Money) : ./tester.sh
set -uo pipefail
BASE="${BASE:-http://localhost:8083}"
echec=0

sante=$(curl -s "$BASE/actuator/health" || true)
case "$sante" in
  *'"UP"'*) echo "ok     service : UP" ;;
  *) echo "ECHEC  service : ne répond pas (le lancer avec ./lancer.sh)"; echec=1 ;;
esac

n=$(docker exec pg-concours psql -U concours -d paiement_db -tAc \
  "SELECT count(*) FROM information_schema.tables WHERE table_name IN ('paiement','candidature_connue','evenement_traite')" 2>/dev/null || echo 0)
n="${n//[[:space:]]/}"
if [ "$n" = "3" ]; then
  echo "ok     base : les 3 tables sont présentes"
else
  echo "ECHEC  base : tables manquantes (la base démarre avec ./lancer.sh)"; echec=1
fi

# Les deux contrôles suivants n'ont pas besoin de jeton.
code=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$BASE/api/paiements" -H 'Content-Type: application/json' -d '{}' || echo 000)
if [ "$code" = "401" ]; then echo "ok     sécurité : POST /api/paiements sans jeton -> 401"
else echo "ECHEC  sécurité : POST /api/paiements sans jeton a répondu $code (attendu 401)"; echec=1; fi

code=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$BASE/api/webhooks/paiements/MTN_MOMO" \
  -H 'Content-Type: application/json' -H 'X-Signature: 0000' -d '{"reference":"x","resultat":"SUCCES"}' || echo 000)
if [ "$code" = "401" ]; then echo "ok     webhook : mauvaise signature -> 401"
else echo "ECHEC  webhook : mauvaise signature a répondu $code (attendu 401)"; echec=1; fi

# Kafka : sans lui, une confirmation de paiement répond 503. Simple avertissement.
if (exec 3<>/dev/tcp/localhost/9092) 2>/dev/null; then echo "ok     kafka : localhost:9092 répond"
else echo "ATTENTION kafka : rien sur localhost:9092 (les confirmations de paiement répondront 503)"; fi

exit "$echec"
