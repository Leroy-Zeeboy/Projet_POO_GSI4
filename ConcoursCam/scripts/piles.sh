#!/usr/bin/env bash
# Quelles piles tournent ? Conteneurs de développement (Docker), cluster kind, cluster k3s. Lecture seule.
noms="$(docker ps --format '{{.Names}}' 2>/dev/null)"
dev=$(printf '%s\n' "$noms" | grep -c -E '^(dev-|keycloak-dev$|pg-concours$|concourscam-[a-z]+-1$)')
kind=$(printf '%s\n' "$noms" | grep -c -x 'concourscam-control-plane')
k3s=$(systemctl is-active k3s 2>/dev/null)
echo "Conteneurs de développement (Docker) : $dev en marche"
echo "Cluster kind                         : $([ "$kind" -gt 0 ] && echo EN MARCHE || echo arrêté)"
echo "Cluster k3s                          : $k3s"
n=0; [ "$dev" -gt 0 ] && n=$((n+1)); [ "$kind" -gt 0 ] && n=$((n+1)); [ "$k3s" = active ] && n=$((n+1))
[ "$n" -gt 1 ] && echo "⚠ $n piles tournent ensemble : elles lancent les mêmes services, n'en garde qu'une."
free -h | awk '/^Mem/{print "RAM disponible : " $7}'
