#!/usr/bin/env python3
"""Génère ce qu'il faut pour ajouter services/<nom> au cluster. Usage : ajouter-service.py <nom> <postgres|mongodb|aucune>"""
import glob, os, re, secrets, sys, yaml

nom, base = sys.argv[1], sys.argv[2]
court = nom.removesuffix('-service')
ident = court.replace('-', '_')
dossier = f'services/{nom}'
dockerfile = f'{dossier}/Dockerfile'
if not os.path.exists(dockerfile) or 'FROM' not in open(dockerfile).read():
    sys.exit(f'{dockerfile} est vide : écris-le avant (modèle : services/concours-service/Dockerfile).')

def lire(p): return open(p).read() if os.path.exists(p) else ''
conf = lire(f'{dossier}/src/main/resources/application.yml')
java = ''.join(lire(p) for p in glob.glob(f'{dossier}/src/main/java/**/*.java', recursive=True))

m = re.search(r'^server:\s*\n\s+port:\s*(\d+)', conf, re.M)
port = int(m.group(1)) if m else int(input('Port du service : '))

def var(n, v): return {'name': n, 'value': v}
def sec(n, k): return {'name': n, 'valueFrom': {'secretKeyRef': {'name': 'concourscam-secrets', 'key': k}}}
def env_de(prop): return re.sub(r'[.-]', '_', prop).upper()
def port_de(s):
    r = re.search(r'^server:\s*\n\s+port:\s*(\d+)', lire(f'services/{s}/src/main/resources/application.yml'), re.M)
    return r.group(1) if r else '8080'

env = []
for prop in sorted(set(re.findall(r'\$\{([a-z-]+\.jwk-set-uri):', java))):
    env.append(var(env_de(prop), 'http://keycloak:8080/realms/concourscam/protocol/openid-connect/certs'))
for prop, cible in sorted(set(re.findall(r'\$\{([a-z-]+\.([a-z-]+-service)-url):', java))):
    env.append(var(env_de(prop), f'http://{cible}:{port_de(cible)}'))
for prefixe in sorted(set(re.findall(r'\$\{([a-z-]+)\.minio\.endpoint', java))):
    P = env_de(prefixe)
    env += [var(f'{P}_MINIO_ENDPOINT', 'http://minio:9000'), sec(f'{P}_MINIO_ACCESS_KEY', 'MINIO_ROOT_USER'),
            sec(f'{P}_MINIO_SECRET_KEY', 'MINIO_ROOT_PASSWORD')]

cle = f'{ident.upper()}_DB_PASSWORD'
if base == 'postgres':
    env += [var('SPRING_DATASOURCE_URL', f'jdbc:postgresql://postgresql:5432/{ident}_db'),
            var('SPRING_DATASOURCE_USERNAME', f'{ident}_user'), sec('SPRING_DATASOURCE_PASSWORD', cle)]
    # Mot de passe (.env, hors Git), modèle, script d'initialisation et variables de PostgreSQL
    for fichier, valeur in (('.env', secrets.token_hex(16)), ('.env.example', 'concourscam')):
        t = lire(fichier)
        if not re.search(rf'^{cle}=', t, re.M):
            open(fichier, 'w').write(t.rstrip('\n') + f'\n{cle}={valeur}\n')
    init = glob.glob('infra/postgres/init/*.sh')[0]
    t = lire(init)
    if not re.search(rf'^create_db\s+{ident}_db\s', t, re.M):
        open(init, 'w').write(t.rstrip('\n') + f'\ncreate_db {ident}_db {ident}_user "${cle}"\n')
    p = 'k8s/base/postgresql/statefulset.yaml'
    s = yaml.safe_load(lire(p))
    e = s['spec']['template']['spec']['containers'][0]['env']
    if not any(x['name'] == cle for x in e):
        e.append(sec(cle, cle))
        open(p, 'w').write(yaml.safe_dump(s, sort_keys=False, width=200))
elif base == 'mongodb':
    env += [sec('MONGO_ROOT_USER', 'MONGO_ROOT_USER'), sec('MONGO_ROOT_PASSWORD', 'MONGO_ROOT_PASSWORD'),
            var('SPRING_DATA_MONGODB_URI',
                f'mongodb://$(MONGO_ROOT_USER):$(MONGO_ROOT_PASSWORD)@mongodb:27017/{ident}_db?authSource=admin')]

def ecrire(p, d):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, 'w').write(yaml.safe_dump(d, sort_keys=False, width=200))

d = f'k8s/base/services/{nom}'
ecrire(f'{d}/service.yaml', {'apiVersion': 'v1', 'kind': 'Service', 'metadata': {'name': nom},
    'spec': {'selector': {'app': nom}, 'ports': [{'port': port, 'targetPort': port}]}})
ecrire(f'{d}/deployment.yaml', {'apiVersion': 'apps/v1', 'kind': 'Deployment',
    'metadata': {'name': nom, 'labels': {'tier': 'app'}},
    'spec': {'replicas': 1, 'selector': {'matchLabels': {'app': nom}}, 'template': {
        'metadata': {'labels': {'app': nom}}, 'spec': {'enableServiceLinks': False, 'containers': [{
            'name': nom, 'image': f'concourscam/{nom}:dev', 'imagePullPolicy': 'IfNotPresent',
            'ports': [{'containerPort': port}], 'envFrom': [{'configMapRef': {'name': 'global'}}], 'env': env,
            'readinessProbe': {'tcpSocket': {'port': port}, 'initialDelaySeconds': 20, 'periodSeconds': 5},
            'resources': {'requests': {'cpu': '50m', 'memory': '256Mi'}, 'limits': {'memory': '640Mi'}}}]}}}})

p = 'k8s/base/kustomization.yaml'
k = yaml.safe_load(lire(p))
k['resources'] += [r for r in (f'services/{nom}/service.yaml', f'services/{nom}/deployment.yaml') if r not in k['resources']]
ecrire(p, k)
print(f'✔ {nom} ajouté (port {port}, base : {base})')
if 'gateway.url.' + court not in lire('services/gateway/src/main/java/cm/concourscam/gateway/RoutesConfig.java'):
    print(f'⚠ Aucune route vers {nom} dans la gateway : ajoute-la dans RoutesConfig.java.')
