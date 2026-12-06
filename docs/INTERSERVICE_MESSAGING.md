# Communications interservices

## Appels synchrones (OpenFeign)

Les clients Feign sont centralisés dans `platform/service-clients` et utilisés par les adaptateurs des services. Les délais par défaut sont de 2 s pour l'établissement de la connexion et de 3 s pour la lecture. Une ressource distante absente est renvoyée comme `404`; une indisponibilité ou un délai dépassé comme `503`. Aucun service ne lit directement la base d'un autre service.

| Appelant | Service appelé | Utilisation |
| --- | --- | --- |
| `declaration-service` | `citoyen-service` | Vérifier le citoyen et récupérer ses coordonnées pour les notifications |
| `declaration-service` | `referentiel-service` | Vérifier le type de déclaration lorsqu'une liste de types est configurée |
| `acte-service` | `declaration-service` | Vérifier qu'une déclaration est prête à être signée et correspond au citoyen |
| `acte-service` | `citoyen-service` | Vérifier le citoyen et récupérer ses coordonnées |
| `acte-service` | `referentiel-service` | Vérifier le type d'acte lorsqu'une liste de types est configurée |
| `document-service` | `acte-service` | Vérifier l'acte, son citoyen et son statut avant de générer une copie |
| `paiement-service` | `acte-service` | Vérifier l'acte avant d'accepter une demande de copie et obtenir ses données pour le PDF |

La vérification de type reste permissive si le référentiel `TYPE_ACTE` est vide ; dès qu'il contient des entrées, seul un code actif correspondant est accepté. Les clients transmettent le bearer token entrant quand il existe.

Le cycle potentiel `declaration-service → document-service → acte-service → declaration-service` est supprimé. La validation d'une déclaration ne consulte plus la liste des documents d'un citoyen : ce parcours ne vérifiait pas de pièces liées à la déclaration et ne pouvait pas établir leur propriété. Les documents restent associés à un citoyen, et les services `paiement-service` et `document-service` contrôlent l'acte dans les parcours de copie où son état signé et actif est requis. Pour lier et contrôler les pièces justificatives d'une déclaration, il faudra introduire une référence explicite `declarationId` et une projection événementielle, plutôt que réintroduire l'appel cyclique.

## Événements Kafka

Tous les événements partagent le topic `etatcivil.business-events.v1`. L'enveloppe version 1 porte `eventId` (UUID), `eventType`, `version`, `occurredAt` (UTC), `producer` et `payload`. Un consommateur qui reçoit une version qu'il ne prend pas en charge échoue explicitement. Les producteurs écrivent l'événement dans `event_outbox` dans la même transaction que le changement métier ; le publisher publie ensuite et retente les échecs avec un backoff exponentiel plafonné. Chaque consommateur inscrit l'identifiant reçu dans `event_inbox` dans sa transaction afin de rendre le traitement idempotent.

| Événement | Producteur | Consommateurs effectifs |
| --- | --- | --- |
| `naissance.declaree` | `declaration-service` | `citoyen-service`, `audit-service` |
| `deces.declare` | `declaration-service` | `audit-service` |
| `mariage.declare` | `declaration-service` | `audit-service` |
| `acte.signe` | `acte-service` | `declaration-service`, `citoyen-service`, `verification-service`, `audit-service` |
| `mention.ajoutee` | `acte-service` | `audit-service` |
| `acte.revoque` | `acte-service` | `citoyen-service`, `verification-service`, `audit-service` |
| `paiement.confirme` | `paiement-service` | `audit-service` |
| `document.genere` | `document-service` | `paiement-service`, `audit-service` |
| `audit.evenement` | services métier | `audit-service` |

Les consommateurs d'audit indexent avec `eventId` comme identifiant, ce qui empêche les doublons en cas de republication. `verification-service` projette l'état de validité dans Redis ; `declaration-service` marque la déclaration liée à un acte signé comme `SIGNEE` ; `paiement-service` passe la demande liée au document généré à `DOCUMENT_GENERE`. `citoyen-service` ne crée pas un citoyen à partir d'une déclaration de naissance : le contrat ne contient pas tous les attributs requis. Il projette plutôt les références d'actes et de déclarations reçues dans sa propre base, avec idempotence, et actualise l'état d'un acte lors d'une révocation. Cette vue est consultable via `GET /api/citoyens/{id}/evenements-etat-civil`.

Les événements de déclaration portent `declarationId`, le type, le numéro, la date, le statut, le `citoyenId` et un instantané du nom, des prénoms et du lieu/date de naissance. L'événement `acte.signe` porte l'identifiant d'acte, de déclaration et de citoyen, le numéro, le numéro national, le type et le statut. Les événements de paiement/document identifient la demande, l'acte et le citoyen lorsque disponibles. Les événements d'audit contiennent `aggregateType`, `aggregateId` et `action`.

## Commandes RabbitMQ

Les commandes sont publiées sur l'échange durable `etatcivil.commands`, avec une enveloppe versionnée (`commandId`, `commandType`, `version`, `submittedAt`, `producer`, `payload`). Les publications sont persistantes et confirmées par le broker. Les files sont durables ; chaque file a sa DLQ dédiée. Le conteneur RabbitMQ accuse automatiquement réception après le succès du listener. Il effectue deux retries au maximum après le premier essai, avec backoff exponentiel, puis transfère le message en DLQ après échec.

| File | Producteurs | Consommateur et effet |
| --- | --- | --- |
| `generation.pdf` | `acte-service`, `paiement-service`, `document-service` | `document-service` génère un PDF, le stocke dans MinIO et publie `document.genere` |
| `notifications.sms` | `declaration-service`, `acte-service`, `paiement-service` | `notification-service` appelle la passerelle SMS configurée |
| `notifications.email` | `declaration-service`, `acte-service`, `paiement-service` | `notification-service` envoie l'e-mail via SMTP |
| `generation.pdf.dlq` | DLQ | Messages PDF qui ont épuisé les tentatives |
| `notifications.sms.dlq` | DLQ | Messages SMS qui ont épuisé les tentatives |
| `notifications.email.dlq` | DLQ | Messages e-mail qui ont épuisé les tentatives |

Les commandes sont inscrites dans l'outbox transactionnelle avec l'opération métier ; les traitements RabbitMQ dédupliquent les commandes avec `commandId`. Les identifiants de corrélation sont conservés dans le message et l'outbox pour le suivi des erreurs.

## Configuration et exécution

Kafka, RabbitMQ, les URL Feign et les paramètres des passerelles sont configurés hors du code applicatif. Les bibliothèques `event-contracts`, `event-messaging` et `service-clients` sont des dépendances intégrées aux images des services, pas des processus autonomes à lancer dans Docker Compose.

Les rôles Keycloak sont exposés dans Spring Security sous la forme `ROLE_<NOM>` par la gateway et les services Resource Server. Leur présence dans le contexte d'authentification n'applique pas à elle seule une autorisation ; aucune restriction par rôle n'est activée avant validation de la matrice métier et du périmètre de mairie/citoyen.

Chaque service JPA utilise sa propre base PostgreSQL : `acte_db`, `citoyen_db`, `declaration_db`, `document_db`, `paiement_db`, `notification_db` et `referentiel_db`. `verification-service` utilise Redis et `audit-service` Elasticsearch ; aucune base PostgreSQL ne leur est allouée.

Pour exécuter les flux de bout en bout, démarrer l'infrastructure et les services via Docker Compose, fournir les identifiants de développement requis, puis exercer les API avec un JWT Keycloak. Une compilation Maven ne valide pas les connexions réelles à Kafka, RabbitMQ, PostgreSQL, Redis, Elasticsearch, MinIO, SMTP ou à la passerelle SMS.
