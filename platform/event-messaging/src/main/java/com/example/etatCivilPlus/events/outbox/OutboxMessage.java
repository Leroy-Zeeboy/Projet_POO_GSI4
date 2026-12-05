package com.example.etatCivilPlus.events.outbox;

import java.util.UUID;

record OutboxMessage(UUID id, String transport, String destination, String key, String body, int attempts) {}
