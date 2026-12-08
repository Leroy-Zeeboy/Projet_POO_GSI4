#!/usr/bin/env python3
"""Génère contrat-final.md (ce que le front doit appeler) depuis contracts/openapi/*.yaml.
Usage : python3 scripts/generer-contrat-final.py [URL_PUBLIQUE] [sortie.md]
        URL_PUBLIQUE : adresse du tunnel (défaut : variable VITRINE_URL, sinon http://localhost:8090)."""
import glob, os, re, sys, yaml

RACINE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
DIR = os.environ.get('CONTRATS_DIR', os.path.join(RACINE, 'contracts', 'openapi'))
URL = (sys.argv[1] if len(sys.argv) > 1 else os.environ.get('VITRINE_URL', 'http://localhost:8090')).rstrip('/')
SORTIE = sys.argv[2] if len(sys.argv) > 2 else os.path.join(RACINE, 'contrat-final.md')
METHODES = ('get', 'post', 'put', 'patch', 'delete')
cache = {}

def charge(f):
    if f not in cache:
        with open(os.path.join(DIR, f), encoding='utf-8') as h:
            cache[f] = yaml.safe_load(h) or {}
    return cache[f]

def suivre(ref, f):
    fichier, _, chemin = ref.partition('#')
    if fichier:
        f = os.path.basename(fichier)
    n = charge(f)
    for p in [x for x in chemin.split('/') if x]:
        n = n[p.replace('~1', '/').replace('~0', '~')]
    return n, f

def deref(n, f):
    vus = set()
    while isinstance(n, dict) and '$ref' in n and n['$ref'] not in vus:
        vus.add(n['$ref'])
        n, f = suivre(n['$ref'], f)
    return n, f

def libelle(s, f):
    if not isinstance(s, dict):
        return '?'
    nom = s['$ref'].split('/')[-1] if '$ref' in s else None
    r, g = deref(s, f)
    if not isinstance(r, dict):
        return nom or '?'
    if 'enum' in r:
        return ' \\| '.join(str(v) for v in r['enum'])
    if r.get('type') == 'array':
        return 'liste de ' + libelle(r.get('items', {}), g)
    if r.get('properties') or 'allOf' in r:
        return nom or 'objet'
    t = r.get('type', 'objet')
    return t + (' (%s)' % r['format'] if r.get('format') else '')

def champs(s, f):
    """[(nom, type, requis, description)] d'un schéma objet (allOf aplati)."""
    r, g = deref(s, f)
    if not isinstance(r, dict):
        return []
    if r.get('type') == 'array':
        return champs(r.get('items', {}), g)
    out, requis = [], set(r.get('required', []))
    for sous in r.get('allOf', []):
        out += champs(sous, g)
    for nom, p in (r.get('properties') or {}).items():
        d, _ = deref(p, g)
        desc = (d.get('description', '') if isinstance(d, dict) else '') or (p.get('description', '') if isinstance(p, dict) else '')
        out.append((nom, libelle(p, g), nom in requis, ' '.join(desc.split())))
    return out

def table_champs(lst):
    if not lst:
        return ''
    l = ['| Champ | Type | Obligatoire | Description |', '|---|---|---|---|']
    for nom, t, req, desc in lst:
        l.append('| `%s` | %s | %s | %s |' % (nom, t, 'oui' if req else 'non', desc.replace('|', '\\|')))
    return '\n'.join(l) + '\n'

def corps(contenu, f):
    c, g = deref(contenu or {}, f)
    for _, m in (c.get('content') or {}).items():
        if m.get('schema') is not None:
            return m['schema'], g
    return None, g

def route(chemin, meth, op, parametres_chemin, f):
    s = ['### `%s %s`' % (meth.upper(), chemin), '']
    if op.get('summary'):
        s += [op['summary'], '']
    roles = op.get('x-roles')
    if chemin.startswith('/api/webhooks'):
        s += ['**Réservé aux opérateurs Mobile Money** (signature HMAC dans `X-Signature`) : le front ne l\'appelle pas.', '']
    elif roles:
        s += ['**Rôle :** ' + ', '.join(roles), '']
    else:
        s += ['**Rôle :** voir la description (route publique si aucun jeton n\'est exigé).', '']
    if op.get('description'):
        s += [' '.join(op['description'].split()), '']
    params = []
    for p in list(parametres_chemin) + list(op.get('parameters', [])):
        r, _ = deref(p, f)
        sch = r.get('schema', {})
        params.append((r.get('name', '?'), r.get('in', '?'), 'oui' if r.get('required') else 'non', libelle(sch, f), ' '.join((r.get('description') or '').split())))
    if params:
        s += ['| Paramètre | Où | Obligatoire | Type | Description |', '|---|---|---|---|---|']
        s += ['| `%s` | %s | %s | %s | %s |' % p for p in params] + ['']
    sch, g = corps(op.get('requestBody'), f)
    if sch is not None:
        s += ['**Corps de la requête (JSON) :**', '', table_champs(champs(sch, g)) or '(libre)\n']
    s += ['**Réponses :**', '']
    for code, rep in (op.get('responses') or {}).items():
        r, g = deref(rep, f)
        s.append('- **%s** : %s' % (code, ' '.join((r.get('description') or '').split())))
        if str(code).startswith('2'):
            sch, g2 = corps(r, g)
            if sch is not None:
                s += ['', table_champs(champs(sch, g2))]
    return '\n'.join(s) + '\n'

services, total = [], 0
for chemin_fichier in sorted(glob.glob(os.path.join(DIR, '*-service.yaml'))):
    f = os.path.basename(chemin_fichier)
    doc = charge(f)
    blocs, n = [], 0
    for chemin, item in (doc.get('paths') or {}).items():
        pc = item.get('parameters', [])
        for meth in METHODES:
            if meth in item:
                blocs.append(route(chemin, meth, item[meth], pc, f)); n += 1
    titre = (doc.get('info') or {}).get('title', f[:-5])
    services.append((f[:-5], titre, n, blocs)); total += n

L = ['# Contrat final : ce que le front doit appeler', '',
     'Fichier **généré** par `scripts/generer-contrat-final.py` à partir de `contracts/openapi/` : ne pas le modifier à la main.', '',
     '## Adresse et authentification', '',
     '- **Adresse de base** (tout passe par la gateway) : `%s`' % URL,
     '- Toutes les routes sont sous `/api/...`. Format : JSON (`Content-Type: application/json`).',
     '- **Jeton :** chaque route non publique exige `Authorization: Bearer <jeton>`. Le jeton vient de Keycloak (royaume `concourscam`, client `concourscam-web`).',
     '- **Rôles :** `candidat` ou `agent`. Un rôle non autorisé reçoit 403 ; une ressource d\'un autre candidat est introuvable (404).', '']
common = charge('common.yaml') if os.path.exists(os.path.join(DIR, 'common.yaml')) else {}
for nom, sch in ((common.get('components') or {}).get('schemas') or {}).items():
    if re.search('erreur|problem', nom, re.I):
        L += ['## Format des erreurs (`%s`)' % nom, '', table_champs(champs(sch, 'common.yaml'))]
L += ['## Services', '', '| Service | Routes |', '|---|---|']
L += ['| [%s](#%s) | %d |' % (nom, nom, n) for nom, _, n, _ in services]
L += ['', '**Total : %d routes.**' % total, '']
for nom, titre, n, blocs in services:
    L += ['## %s' % nom, '', '%s' % titre, ''] + blocs
open(SORTIE, 'w', encoding='utf-8').write('\n'.join(L) + '\n')
print('%s écrit : %d services, %d routes, adresse %s' % (os.path.relpath(SORTIE), len(services), total, URL))
