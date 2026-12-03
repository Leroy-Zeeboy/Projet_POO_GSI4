#!/bin/bash

SERVERS=(
    annuaire
    config-server
    gateway
    acte-service
    citoyen-service 
    declaration-service
    document-service
    paiement-service
    verification-service
    audit-service
    referentiel-service
    notification-service
)
SERVER_NAMES=()
MODULES=()
PIDS=()

usage() {
    echo "Usage : $0 <serveur> [serveur ... | tous]"
    echo "Serveurs : annuaire, config-server, gateway, acte-service, citoyen-service,"
    echo "           declaration-service, document-service, paiement-service,"
    echo "           verification-service, audit-service, referentiel-service,"
    echo "           notification-service, tous"
}

add_server() {
    local name module

    case "$1" in
        annuaire|discovery-server)
            name=annuaire
            module=platform/discovery-server
            ;;
        config|config-server)
            name=config-server
            module=platform/config-server
            ;;
        gateway|api-gateway)
            name=gateway
            module=platform/api-gateway
            ;;
        acte|acte-service)
            name=acte-service
            module=services/acte-service
            ;;
        citoyen|citoyen-service)
            name=citoyen-service
            module=services/citoyen-service
            ;;
        declaration|declaration-service)
            name=declaration-service
            module=services/declaration-service
            ;;
        document|document-service)
            name=document-service
            module=services/document-service
            ;;
        paiement|paiement-service)
            name=paiement-service
            module=services/paiement-service
            ;;
        verification|verification-service)
            name=verification-service
            module=services/verification-service
            ;;
        audit|audit-service)
            name=audit-service
            module=services/audit-service
            ;;
        referentiel|referentiel-service)
            name=referentiel-service
            module=services/referentiel-service
            ;;
        notification|notification-service)
            name=notification-service
            module=services/notification-service
            ;;
        *)
            echo "Serveur inconnu : $1" >&2
            return 1
            ;;
    esac

    for existing in "${SERVER_NAMES[@]}"; do
        if [ "$existing" = "$name" ]; then
            return 0
        fi
    done

    SERVER_NAMES+=("$name")
    MODULES+=("$module")
}

if [ "$#" -eq 0 ]; then
    usage
    exit 1
fi

for requested in "$@"; do
    case "$requested" in
        tous|all)
            for server in "${SERVERS[@]}"; do
                add_server "$server" || exit 1
            done
            ;;
        *)
            add_server "$requested" || {
                usage
                exit 1
            }
            ;;
    esac
done

cd "$(dirname "$0")" || exit 1

for i in "${!SERVER_NAMES[@]}"; do
    echo "Démarrage de ${SERVER_NAMES[$i]} (${MODULES[$i]})..."
    mvn -pl "${MODULES[$i]}" spring-boot:run &
    PIDS+=("$!")
done

EXIT_CODE=0
for pid in "${PIDS[@]}"; do
    wait "$pid" || EXIT_CODE=1
done

exit "$EXIT_CODE"
