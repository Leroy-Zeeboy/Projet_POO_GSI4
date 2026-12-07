#!/bin/sh
# Crée les comptes de démonstration (DEV et TEST uniquement), mot de passe lu dans DEMO_MOT_DE_PASSE.
# Usage : voir infrastructure/keycloak/README.md
set -eu
: "${DEMO_MOT_DE_PASSE:?DEMO_MOT_DE_PASSE est obligatoire (jamais versionné)}"
KC=/opt/keycloak/bin/kcadm.sh
$KC config credentials --server http://localhost:8180 --realm master \
  --user "${KC_BOOTSTRAP_ADMIN_USERNAME:-admin}" --password "${KC_BOOTSTRAP_ADMIN_PASSWORD:?}"

creer() { # identifiant e-mail rôle...
  nom=$1; email=$2; shift 2
  $KC create users -r logecampus -s username="$nom" -s email="$email" -s enabled=true -s emailVerified=true 2>/dev/null \
    || echo "Compte $nom déjà présent"
  $KC set-password -r logecampus --username "$nom" --new-password "$DEMO_MOT_DE_PASSE"
  for role in "$@"; do $KC add-roles -r logecampus --uname "$nom" --rolename "$role"; done
}

creer etudiant.demo   etudiant.demo@exemple.test   ETUDIANT
creer inscrit.demo    inscrit.demo@exemple.test    ETUDIANT ETUDIANT_INSCRIT
creer bailleur.demo   bailleur.demo@exemple.test   BAILLEUR
creer gestionnaire.demo gestionnaire.demo@exemple.test GESTIONNAIRE_CITE
creer admin.demo      admin.demo@exemple.test      ADMIN
echo "Comptes de démonstration prêts."
