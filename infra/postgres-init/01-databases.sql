SELECT 'CREATE DATABASE acte_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'acte_db')\gexec

SELECT 'CREATE DATABASE citoyen_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'citoyen_db')\gexec

SELECT 'CREATE DATABASE declaration_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'declaration_db')\gexec

SELECT 'CREATE DATABASE document_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'document_db')\gexec

SELECT 'CREATE DATABASE paiement_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'paiement_db')\gexec

SELECT 'CREATE DATABASE notification_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'notification_db')\gexec

SELECT 'CREATE DATABASE referentiel_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'referentiel_db')\gexec
