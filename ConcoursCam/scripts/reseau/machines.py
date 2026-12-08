#!/usr/bin/env python3
"""Machines du cluster k3s : utilisateur, état, adresses, liaison réseau, services.

Usage :
  machines.py                          affiche les tableaux
  machines.py noter MACHINE UTILISATEUR   mémorise le compte d'une machine
"""
import getpass
import ipaddress
import json
import os
import shutil
import subprocess
import sys

KUBECONFIG = os.environ.get("K3S_KUBECONFIG", os.path.expanduser("~/.kube/k3s-concourscam.yaml"))
COMPTES = os.path.expanduser("~/.config/concourscam/machines.json")


def sh(cmd):
    try:
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=20)
    except (OSError, subprocess.TimeoutExpired):
        return ""
    return r.stdout if r.returncode == 0 else ""


def kube(*args):
    out = sh(["kubectl", "--kubeconfig", KUBECONFIG, *args, "-o", "json"])
    return json.loads(out) if out else None


def lire_comptes():
    try:
        with open(COMPTES) as f:
            return json.load(f)
    except (OSError, ValueError):
        return {}


def noter(machine, utilisateur):
    comptes = lire_comptes()
    comptes[machine] = utilisateur
    os.makedirs(os.path.dirname(COMPTES), exist_ok=True)
    with open(COMPTES, "w") as f:
        json.dump(comptes, f, indent=2)
    print(f"✔ {machine} : utilisateur {utilisateur}")


def liaison(ip):
    """(interface, ip source, réseau) utilisés par ce PC pour joindre ip."""
    itfs = json.loads(sh(["ip", "-j", "addr"]) or "[]")
    locales = [(i["ifname"], a["local"], a["prefixlen"])
               for i in itfs for a in i.get("addr_info", []) if a.get("family") == "inet"]
    dev = src = "?"
    for d, adresse, _ in locales:
        if adresse == ip:
            dev, src = d, ip
    if dev == "?":
        route = json.loads(sh(["ip", "-j", "route", "get", ip]) or "[]")
        if route:
            dev, src = route[0].get("dev", "?"), route[0].get("prefsrc", "?")
    for d, adresse, prefixe in locales:
        if d == dev and adresse == src:
            return dev, src, str(ipaddress.ip_interface(f"{src}/{prefixe}").network)
    return dev, src, "?"


def type_liaison(dev):
    base = f"/sys/class/net/{dev}"
    if dev == "?":
        return "?"
    if os.path.isdir(base + "/wireless"):
        return "Wi-Fi"
    if dev.startswith(("tap", "tun", "veth", "br", "docker", "virbr", "flannel", "cni")):
        return "Virtuel"
    if os.path.exists(base + "/device"):
        return "Ethernet"
    return "Autre"


def nom_reseau(dev):
    """Nom de la connexion (nom du Wi-Fi par exemple), si NetworkManager le connaît."""
    out = sh(["nmcli", "-g", "GENERAL.CONNECTION", "device", "show", dev]).strip()
    return out if out and out != "--" else "-"


def tableau(titre, entetes, lignes):
    larg = [max(len(str(x)) for x in col) for col in zip(entetes, *lignes)]

    def ligne(valeurs):
        return "│" + "│".join(f" {str(v).ljust(l)} " for v, l in zip(valeurs, larg)) + "│"

    def sep(g, m, d):
        return g + m.join("─" * (l + 2) for l in larg) + d

    print("\n" + titre)
    if sum(larg) + 3 * len(larg) + 1 > shutil.get_terminal_size().columns:
        # Terminal trop étroit : une fiche par ligne.
        marge = max(len(e) for e in entetes)
        for valeurs in lignes:
            print("─" * (marge + 20))
            for entete, v in zip(entetes, valeurs):
                print(f"  {entete.ljust(marge)} : {v}")
        return
    print(sep("┌", "┬", "┐"))
    print(ligne(entetes))
    print(sep("├", "┼", "┤"))
    for valeurs in lignes:
        print(ligne(valeurs))
    print(sep("└", "┴", "┘"))


def en_go(memoire):
    if memoire.endswith("Ki"):
        return f"{int(memoire[:-2]) / 1048576:.1f} Go"
    return memoire


def main():
    noeuds = kube("get", "nodes")
    if not noeuds:
        print("✘ le cluster ne répond pas (config :", KUBECONFIG + ")")
        sys.exit(1)
    reponse = kube("-n", "concourscam", "get", "pods")
    if reponse is None:
        print("⚠ impossible de lire les services")
    pods = (reponse or {"items": []})["items"]
    comptes = lire_comptes()

    services = []
    for p in pods:
        etats = p["status"].get("containerStatuses", [])
        total = len(p["spec"].get("containers", []))
        prets = sum(1 for c in etats if c.get("ready"))
        phase = p["status"].get("phase", "?")
        if phase == "Succeeded":
            continue
        if p["metadata"].get("deletionTimestamp"):
            etat = "… arrêt en cours"
        elif total and prets == total:
            etat = "● prêt"
        else:
            etat = "○ pas prêt"
        nom = p["metadata"].get("labels", {}).get("app") or p["metadata"]["name"]
        services.append([p["spec"].get("nodeName", "?"), nom, etat,
                         sum(c.get("restartCount", 0) for c in etats)])

    machines, reseaux = [], []
    for numero, n in enumerate(noeuds["items"], 1):
        nom = n["metadata"]["name"]
        ip = next((a["address"] for a in n["status"]["addresses"] if a["type"] == "InternalIP"), "?")
        pret = any(c["type"] == "Ready" and c["status"] == "True" for c in n["status"]["conditions"])
        role = "serveur" if "node-role.kubernetes.io/control-plane" in n["metadata"].get("labels", {}) else "agent"
        dev, src, res = liaison(ip)
        ici = src == ip
        utilisateur = getpass.getuser() if ici else comptes.get(nom, "?")
        etiquette = nom + (" (ce PC)" if ici else "")
        machines.append([numero, etiquette, utilisateur, role, "● prête" if pret else "○ injoignable", ip,
                         en_go(n["status"]["capacity"]["memory"]), n["status"]["capacity"]["cpu"],
                         sum(1 for s in services if s[0] == nom)])
        reseaux.append([numero, etiquette, "-" if ici else src, ip, dev, type_liaison(dev), nom_reseau(dev), res])

    tableau("MACHINES DU CLUSTER",
            ["N°", "MACHINE", "UTILISATEUR", "RÔLE", "ÉTAT", "ADRESSE IP", "RAM", "CPU", "SERVICES"], machines)
    tableau("RÉSEAU (liaison vue depuis ce PC)",
            ["N°", "MACHINE", "IP SOURCE", "IP DESTINATION", "INTERFACE", "TYPE", "CONNEXION", "RÉSEAU"], reseaux)
    tableau("SERVICES PAR MACHINE", ["MACHINE", "SERVICE", "ÉTAT", "REDÉMARRAGES"], sorted(services))


if __name__ == "__main__":
    if len(sys.argv) == 4 and sys.argv[1] == "noter":
        noter(sys.argv[2], sys.argv[3])
    else:
        main()
