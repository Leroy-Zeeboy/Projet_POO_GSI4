#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="$ROOT_DIR/.env"
COMPOSE_FILE="$ROOT_DIR/infra/docker-compose.yml"

cd "$ROOT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Erreur : Maven (mvn) est requis." >&2; exit 1
fi
if ! command -v docker >/dev/null 2>&1 || ! docker compose version >/dev/null 2>&1; then
    echo "Erreur : Docker avec Compose est requis." >&2; exit 1
fi
if [[ ! -f "$ENV_FILE" ]]; then
    echo "Erreur : le fichier .env est absent." >&2; exit 1
fi
if ! docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" config --quiet; then
    echo "Erreur : configuration Compose invalide." >&2; exit 1
fi

echo "=== 1/3 Compilation Maven UNE SEULE FOIS (tests désactivés) ==="
mvn -B -Dmaven.test.skip=true install

echo "=== 2/3 Téléchargement images de base ==="
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" pull \
    postgres rabbitmq redis kafka mongodb elasticsearch minio keycloak

echo "=== 3/3 Build images Docker (copie JARs pré-compilés) + démarrage ==="
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --build

echo "État des conteneurs :"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps
echo "Terminé. Gateway : http://localhost:8080"