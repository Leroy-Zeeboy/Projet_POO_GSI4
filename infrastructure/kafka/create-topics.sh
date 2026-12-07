#!/bin/sh
# Crée les topics de documentation/evenements.md. Usage : create-topics.sh <bootstrap>
set -e
BOOTSTRAP="${1:-localhost:9092}"
until /opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BOOTSTRAP" --list >/dev/null 2>&1; do sleep 2; done
for TOPIC in bailleur.valide bailleur.suspendu bailleur.a-corriger etudiant.inscrit paiement.confirme paiement.echoue annonce.publiee annonce.modifiee annonce.statut-change visite.demandee visite.decidee dossier.depose dossier.decide chambre.reservee bail.signe bail.termine loyer.paye retrait.effectue panne.signalee incident.statut-change candidature.attribuee reservation.annulee paiement.rembourse loyer.relance loyer.en-retard caution.restituee cite.caution-restituee; do
  /opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BOOTSTRAP" --create --if-not-exists --topic "$TOPIC" --partitions 3 --replication-factor 1
done
echo "Topics LogeCampus créés."
