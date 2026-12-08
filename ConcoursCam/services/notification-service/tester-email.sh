#!/usr/bin/env bash
# Teste le chemin par événement : un candidature.soumise produit un SMS et un e-mail réels,
# le même événement envoyé deux fois ne produit rien de plus, puis paiement et rejet.
# Usage : ./tester-email.sh      (service lancé avec ./lancer.sh, Keycloak lancé)
# Variables possibles : DEST (adresse qui reçoit les e-mails), MDP, CLIENT, TOKEN_AGENT.
cd "$(dirname "$0")"

B="${NOTIF_URL:-http://localhost:8086}"
KC="${KC:-http://localhost:8180/realms/concourscam/protocol/openid-connect/token}"
MONGO=mongo-notification
CONC=51ddc396-d9d6-467e-9059-1601b0b62422
LIB=../../scripts/test/lib.sh
TMP="$(mktemp)"
ECHECS=0
IDS=()

DEST="${DEST:-$(grep '^SPRING_MAIL_USERNAME=' .env.local 2>/dev/null | cut -d= -f2 | tr -d '"')}"
[ -n "$DEST" ] || { echo "ECHEC  adresse de réception inconnue. Relance : DEST=ton@adresse ./tester-email.sh"; exit 1; }

uid() { python3 -c 'import uuid;print(uuid.uuid4())'; }
mongo() { docker exec "$MONGO" mongosh --quiet notification_db --eval "$1" >/dev/null; }
nettoyer() {
  local liste; liste="$(printf "'%s'," "${IDS[@]}")"
  mongo "db.contacts.deleteMany({concoursId:'$CONC'}); db.notifications.deleteMany({concoursId:'$CONC'}); db.evenements_traites.deleteMany({_id:{\$in:[${liste%,}]}});" 2>/dev/null
}
trap 'nettoyer; rm -f "$TMP"' EXIT

if [ -z "${TOKEN_AGENT:-}" ]; then
  CLIENT="${CLIENT:-$(grep -ho 'client_id=[A-Za-z0-9_.-]*' "$LIB" 2>/dev/null | head -1 | cut -d= -f2)}"
  [ -n "$CLIENT" ] || { echo "ECHEC  client_id Keycloak introuvable. Relance : CLIENT=<client_id> ./tester-email.sh"; exit 1; }
  if [ -z "${MDP:-}" ]; then read -rsp "Mot de passe du compte agent1 : " MDP; echo; fi
  TOKEN_AGENT="$(curl -s -X POST "$KC" -d grant_type=password -d client_id="$CLIENT" -d username=agent1 \
    --data-urlencode "password=$MDP" | python3 -c 'import sys,json;print(json.load(sys.stdin).get("access_token",""))' 2>/dev/null)"
fi
[ -n "$TOKEN_AGENT" ] || { echo "ECHEC  jeton agent1 non obtenu (Keycloak lancé ? mot de passe ?)"; exit 1; }
curl -s "$B/actuator/health" | grep -q UP || { echo "ECHEC  le service ne répond pas sur $B (lance ./lancer.sh)"; exit 1; }

verifier() {
  if [ "$2" = "$3" ]; then printf "ok     %s\n" "$1"
  else printf "ECHEC  %s (attendu : %s, obtenu : %s)\n" "$1" "$2" "$3"; ECHECS=$((ECHECS+1)); fi
}
evenement() {  # evenement NOM JSON -> code HTTP
  curl -s -o "$TMP" -w '%{http_code}' -X POST "$B/api/notifications/dev/$1" \
    -H "Authorization: Bearer $TOKEN_AGENT" -H 'Content-Type: application/json' -d "$2"
}
nombre() {  # nombre de notifications de la candidature
  curl -s "$B/api/notifications?candidatureId=$CID&size=50" -H "Authorization: Bearer $TOKEN_AGENT" | jq '.content | length'
}

CID="$(uid)"; E1="$(uid)"; E2="$(uid)"; E3="$(uid)"; IDS=("$E1" "$E2" "$E3")
NOW="$(date -Iseconds)"

CODE="$(evenement candidature.soumise '{"eventId":"'$E1'","type":"candidature.soumise","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","numero":"CC-2027-009999","candidatId":"'$(uid)'","concoursId":"'$CONC'","etablissementId":"'$(uid)'","fraisInscription":25000,"telephone":"+237677000011","email":"'$DEST'"}}')"
if [ "$CODE" = "404" ]; then
  echo "ECHEC  route de développement absente : NOTIFICATION_DEV_EVENEMENTS=true dans .env.local, puis relance ./lancer.sh"; exit 1
fi
verifier "candidature.soumise : 204" 204 "$CODE"
verifier "accusé de réception : SMS + e-mail" 2 "$(nombre)"

CODE="$(evenement candidature.soumise '{"eventId":"'$E1'","type":"candidature.soumise","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","numero":"CC-2027-009999","candidatId":"x","concoursId":"'$CONC'","etablissementId":"x","fraisInscription":25000,"telephone":"+237677000011","email":"'$DEST'"}}')"
verifier "même événement renvoyé : accepté" 204 "$CODE"
verifier "même événement : aucun doublon" 2 "$(nombre)"

CODE="$(evenement paiement.confirme '{"eventId":"'$E2'","type":"paiement.confirme","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","paiementId":"'$(uid)'","montant":25000,"operateur":"MTN_MOMO"}}')"
verifier "paiement.confirme : 204" 204 "$CODE"
verifier "paiement : 2 messages de plus" 4 "$(nombre)"

CODE="$(evenement dossier.rejete '{"eventId":"'$E3'","type":"dossier.rejete","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","numero":"CC-2027-009999","candidatId":"x","concoursId":"'$CONC'"}}')"
verifier "dossier.rejete : 204" 204 "$CODE"
verifier "rejet : 2 messages de plus" 6 "$(nombre)"

ENV="$(curl -s "$B/api/notifications?candidatureId=$CID&size=50" -H "Authorization: Bearer $TOKEN_AGENT" | jq '[.content[] | select(.canal=="EMAIL" and .statut=="ENVOYE")] | length')"
verifier "e-mails ENVOYE (3 attendus)" 3 "$ENV"

echo
if [ $ECHECS -eq 0 ]; then echo "Tout passe. Regarde la boîte de $DEST : 3 e-mails ConcoursCam (reçu, paiement, rejet)."
else echo "$ECHECS test(s) en échec. Si l'e-mail est en ECHEC, lis les logs de ./lancer.sh (ligne « E-MAIL non envoyé »)."; fi
exit $ECHECS
