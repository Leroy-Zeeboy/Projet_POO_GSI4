#!/usr/bin/env bash
# notification-service : e-mails SMTP sur candidature.soumise, paiement.confirme, dossier.rejete, sans doublon.
# Prérequis : notification-service lancé avec NOTIFICATION_DEV_EVENEMENTS=true, Keycloak, SMTP dans .env.local.
# Variables : NOTIF (défaut http://localhost:8086), DEST (adresse qui reçoit ; sinon question)
source "$(dirname "$0")/lib.sh"

NOTIF="${NOTIF:-http://localhost:8086}"
if [ -z "${DEST:-}" ] && [ -t 0 ]; then
  read -rp "Adresse qui reçoit les e-mails [paulomasse17@gmail.com] : " DEST
fi
DEST="${DEST:-paulomasse17@gmail.com}"
[[ "$DEST" =~ ^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$ ]] || { echo "Adresse invalide : $DEST" >&2; exit 1; }
curl -s "$NOTIF/actuator/health" | grep -q UP || { echo "notification-service ne répond pas sur $NOTIF" >&2; exit 1; }

uuid() { cat /proc/sys/kernel/random/uuid; }
evt() {  # evt <nom> <json> [en-tête] -> code HTTP
  curl -s -o "$TMP/rep" -w '%{http_code}' -X POST "$NOTIF/api/notifications/dev/$1" \
    -H 'Content-Type: application/json' ${3:+-H "$3"} -d "$2"
}
liste() { curl -s "$NOTIF/api/notifications?candidatureId=$CID&size=50" -H "$AG"; }
nb() { liste | jq '.content | length'; }

CID=$(uuid); E1=$(uuid); E2=$(uuid); E3=$(uuid); CONC=$(uuid); NOW=$(date -Iseconds)
NUM="CC-TEST-$RANDOM"
soumise='{"eventId":"'$E1'","type":"candidature.soumise","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","numero":"'$NUM'","candidatId":"'$(uuid)'","concoursId":"'$CONC'","etablissementId":"'$(uuid)'","fraisInscription":25000,"telephone":"+237677000011","email":"'$DEST'"}}'

etape "Protections"
noter "route de dev sans jeton" 401 "$(evt candidature.soumise "$soumise")"
noter "route de dev refusée au candidat" 403 "$(evt candidature.soumise "$soumise" "$A")"
noter "liste sans jeton" 401 "$(curl -s -o /dev/null -w '%{http_code}' "$NOTIF/api/notifications")"

etape "Candidature soumise -> accusé de réception"
c=$(evt candidature.soumise "$soumise" "$AG")
[ "$c" = 404 ] && { echo "Route absente : NOTIFICATION_DEV_EVENEMENTS=true dans .env.local, puis relancer le service" >&2; exit 1; }
noter "événement accepté" 204 "$c"
noter "SMS + e-mail créés" 2 "$(nb)"
noter "même événement renvoyé : accepté" 204 "$(evt candidature.soumise "$soumise" "$AG")"
noter "même événement : aucun doublon" 2 "$(nb)"

etape "Paiement confirmé"
p='{"eventId":"'$E2'","type":"paiement.confirme","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","paiementId":"'$(uuid)'","montant":25000,"operateur":"MTN_MOMO"}}'
noter "événement accepté" 204 "$(evt paiement.confirme "$p" "$AG")"
noter "2 messages de plus" 4 "$(nb)"

etape "Dossier rejeté"
r='{"eventId":"'$E3'","type":"dossier.rejete","version":1,"occurredAt":"'$NOW'","data":{"candidatureId":"'$CID'","numero":"'$NUM'","candidatId":"x","concoursId":"'$CONC'"}}'
noter "événement accepté" 204 "$(evt dossier.rejete "$r" "$AG")"
noter "2 messages de plus" 6 "$(nb)"

etape "Envoi SMTP"
sleep 2
noter "e-mails ENVOYE" 3 "$(liste | jq '[.content[] | select(.canal=="EMAIL" and .statut=="ENVOYE")] | length')"

echo
echo "Regarde la boîte de $DEST : 3 e-mails ConcoursCam (reçu, paiement, rejet)."
echo "Non testé ici : le parcours réel candidature -> Kafka -> e-mail (voir la démo)."
echo "Bilan notification : $OK ok, $KO échec(s)"
[ "$KO" = 0 ]
