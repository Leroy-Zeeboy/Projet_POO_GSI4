#!/usr/bin/env python3
"""Génère un fichier bulk Elasticsearch de N annonces pour le test de charge de la recherche (CdC 6.1).

Usage : python3 generer-annonces.py 10000 > annonces.ndjson
        curl -s -H 'Content-Type: application/x-ndjson' -XPOST http://localhost:9200/_bulk --data-binary @annonces.ndjson
Les documents suivent le format de l'index « annonces » de recherche-service (aucun champ confidentiel).
"""
import json
import random
import sys
import uuid

CAMPUS = {"YAOUNDE_1": (3.86, 11.50), "DOUALA": (4.05, 9.70), "DSCHANG": (5.44, 10.05),
          "BUEA": (4.15, 9.24), "SOA": (3.97, 11.59)}
TYPES = ["CHAMBRE", "STUDIO", "APPARTEMENT", "MINI_CITE"]
EQUIPEMENTS = ["EAU_INCLUSE", "EAU_COURANTE", "FORAGE", "ELECTRICITE_PREPAYEE", "COMPTEUR_INDIVIDUEL",
               "DOUCHE_INTERNE", "ESPACE_CUISINE", "GARDIEN", "SECURITE_24H", "PARKING"]


def main():
    n = int(sys.argv[1]) if len(sys.argv) > 1 else 10000
    alea = random.Random(42)
    for i in range(n):
        campus = alea.choice(list(CAMPUS))
        lat, lon = CAMPUS[campus]
        ident = str(uuid.UUID(int=alea.getrandbits(128)))
        doc = {
            "logementId": ident, "bailleurId": str(uuid.UUID(int=alea.getrandbits(128))),
            "titre": f"Logement de test {i}", "type": alea.choice(TYPES), "campus": campus,
            "distanceMinutes": alea.randint(2, 45), "loyerMensuelFcfa": alea.randrange(10000, 120001, 500),
            "verifie": alea.random() < 0.7, "visiteDisponible": alea.random() < 0.5,
            "placesRestantes": alea.randint(0, 3), "equipements": alea.sample(EQUIPEMENTS, alea.randint(0, 5)),
            "position": {"lat": lat + alea.uniform(-0.05, 0.05), "lon": lon + alea.uniform(-0.05, 0.05)},
            "statut": "PUBLIEE", "bailleurSuspendu": False,
        }
        print(json.dumps({"index": {"_index": "annonces", "_id": ident}}))
        print(json.dumps(doc, ensure_ascii=False))


if __name__ == "__main__":
    main()
