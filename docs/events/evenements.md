# Contrats d'événements Kafka & RabbitMQ — VoyageCam

Enveloppe commune à tous les messages Kafka :
`{ "eventId": "uuid", "type": "...", "version": "1.0", "occurredAt": "ISO-8601 UTC", "data": { ... } }`

| Broker | Topic / Queue | Producteur | Consommateur(s) | Payload `data` |
| :--- | :--- | :--- | :--- | :--- |
| Kafka | `siege.bloque` | `trajet-service` | `reservation-service` | `departId, siegeNumero, reservationId, expireAt` |
| Kafka | `paiement.confirme` | `paiement-service` | `reservation-service` | `paiementId, reservationId, montant, mode, dateDepart` |
| Kafka | `billet.emis` | `reservation-service` | `embarquement-service`, `notification-service` | `billetId, departId, siegeNumero, passager, qr` |
| Kafka | `billet.annule` | `reservation-service` | `embarquement-service` | `billetId, departId, siegeNumero` |
| Kafka | `passager.embarque` | `embarquement-service` | `reservation-service` | `billetId, departId, scanneAt` |
| RabbitMQ | `siege.expiration.delay` $\rightarrow$ `siege.expiration` | `trajet-service` | `trajet-service` | `departId, siegeNumero, reservationId` (TTL 10 min + DLQ) |
