#!/usr/bin/env bash
# Associe une adresse e-mail à chaque candidat connu de candidature-service (table candidat).
# Usage : ./scripts/associer-emails.sh      (Entrée = garder l'adresse actuelle)
# Variables facultatives : PGC (conteneur, défaut pg-concours), PGU (utilisateur, défaut concours), DB_CANDIDATURE
set -uo pipefail
PGC="${PGC:-pg-concours}"; PGU="${PGU:-concours}"; DB="${DB_CANDIDATURE:-}"
psqlc() { docker exec -i "$PGC" psql -U "$PGU" "$@"; }

if [ -z "$DB" ]; then
  for d in $(psqlc -d postgres -tAc "SELECT datname FROM pg_database WHERE NOT datistemplate" 2>/dev/null); do
    [ "$(psqlc -d "$d" -tAc "SELECT to_regclass('public.candidat') IS NOT NULL" 2>/dev/null)" = t ] && { DB="$d"; break; }
  done
fi
[ -n "$DB" ] || { echo "Table candidat introuvable (conteneur $PGC lancé ? sinon : DB_CANDIDATURE=nom_base)"; exit 1; }
echo "Base : $DB"

mapfile -t LIGNES < <(psqlc -d "$DB" -tA -F'|' -c "SELECT id, coalesce(nom,''), coalesce(prenoms,''), coalesce(email,'') FROM candidat ORDER BY nom, prenoms")
[ "${#LIGNES[@]}" -gt 0 ] || { echo "Aucun candidat en base : connecte-toi d'abord avec candidat1 et enregistre son profil."; exit 1; }

n=0
for l in "${LIGNES[@]}"; do
  n=$((n+1)); IFS='|' read -r id nom prenoms actuel <<<"$l"
  echo; echo "Candidat $n : $nom $prenoms  (actuel : ${actuel:-aucune adresse})"
  while true; do
    read -rp "  Adresse e-mail : " e
    [ -z "$e" ] && { echo "  gardé"; break; }
    if [[ "$e" =~ ^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$ ]]; then
      printf "UPDATE candidat SET email = :'email' WHERE id = :'id';\n" | psqlc -d "$DB" -q -v email="$e" -v id="$id" \
        && echo "  ok : $e" || echo "  échec de l'écriture"
      break
    fi
    echo "  adresse invalide, recommence"
  done
done
echo; psqlc -d "$DB" -c "SELECT nom, prenoms, email FROM candidat ORDER BY nom"
