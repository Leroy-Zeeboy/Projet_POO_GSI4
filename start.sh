#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="$ROOT_DIR/.env"
COMPOSE_FILE="$ROOT_DIR/infra/docker-compose.yml"

cd "$ROOT_DIR"

if ! command -v mvn >/dev/null 2>&1; then
    echo "Erreur : Maven (mvn) est requis pour installer et compiler les modules." >&2
    exit 1
fi

if ! command -v docker >/dev/null 2>&1 || ! docker compose version >/dev/null 2>&1; then
    echo "Erreur : Docker avec le plugin Docker Compose est requis." >&2
    exit 1
fi

if [[ ! -f "$ENV_FILE" ]]; then
    echo "Erreur : le fichier .env est absent. Crée-le et définis KEYCLOAK_ADMIN_PASSWORD." >&2
    exit 1
fi

if ! docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" config --quiet; then
    echo "Erreur : la configuration Compose ou une variable requise dans .env est invalide." >&2
    exit 1
fi

echo "Installation des modules et dépendances Maven (tests désactivés)..."
mvn -B -Dmaven.test.skip=true install

echo "Téléchargement des images des dépendances externes..."
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" pull \
    postgres rabbitmq redis kafka mongodb elasticsearch minio keycloak

echo "Construction des images applicatives et démarrage de la stack..."
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --build

echo "État des conteneurs :"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps

echo "Terminé. Gateway : http://localhost:8080"
