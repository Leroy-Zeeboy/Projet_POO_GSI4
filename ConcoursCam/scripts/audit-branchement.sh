#!/usr/bin/env bash
# Audit en lecture seule : chaque service de services/ est-il branché partout ? Usage : ./scripts/audit-branchement.sh
# Colonnes : Dockerfile écrit | Compose | manifestes K8s + kustomization | conc.sh | dev.sh | menu k8s | script de test
cd "$(dirname "$0")/.."
ok() { [ "$1" = 1 ] && printf '%-9s' "ok" || printf '%-9s' "MANQUE"; }
ligne() { grep -h "^$1=" "$2" 2>/dev/null | head -1; }
printf '%-24s %-6s %-9s%-9s%-9s%-9s%-9s%-9s%-9s\n' service port docker compose k8s conc.sh dev.sh menu-k8s test
manques=0
for d in services/*/; do
  s=$(basename "$d"); [ -f "$d/pom.xml" ] || [ -f "$d/Dockerfile" ] || continue
  court=${s%-service}
  port=$(sed -n '/^server:/,/^[a-z]/s/^ *port: *\([0-9]*\).*/\1/p' "$d/src/main/resources/application.yml" 2>/dev/null | head -1)
  dk=0; grep -qs FROM "$d/Dockerfile" && dk=1
  cp=0; grep -qs "^  $s:" docker-compose.yml && cp=1
  k8=0
  for base in "k8s/base/services/$s" "k8s/base/$s"; do
    [ -s "$base/deployment.yaml" ] && [ -s "$base/service.yaml" ] && grep -q "${base#k8s/base/}/deployment.yaml" k8s/base/kustomization.yaml && k8=1
  done
  cs=0; ligne SERVICES scripts/conc.sh | grep -qw -- "$s" && cs=1
  dv=0; ligne SERVICES scripts/dev.sh | grep -qw -- "$s" && dv=1
  mk=0; grep -qsw -- "$s" scripts/menu/k8s.sh && mk=1
  ts=0; { ls scripts/test/*"$court"* >/dev/null 2>&1 || [ -f "$d/tester.sh" ]; } && ts=1
  printf '%-24s %-6s ' "$s" "${port:-?}"; ok $dk; ok $cp; ok $k8; ok $cs; ok $dv; ok $mk; ok $ts; echo
  for v in $dk $cp $k8 $cs $dv $mk; do [ "$v" = 1 ] || manques=$((manques+1)); done
done
echo; echo "Cases manquantes (hors tests) : $manques"
echo "Prêts pour 'conc.sh demarrer dev' : $(ligne PRETS scripts/conc.sh)"
