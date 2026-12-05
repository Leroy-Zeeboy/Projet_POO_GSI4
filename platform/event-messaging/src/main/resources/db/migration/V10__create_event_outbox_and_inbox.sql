CREATE TABLE event_outbox (
    id UUID PRIMARY KEY,
    transport VARCHAR(16) NOT NULL,
    destination VARCHAR(200) NOT NULL,
    message_key VARCHAR(100) NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    available_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(1000),
    published_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT ck_event_outbox_transport CHECK (transport IN ('KAFKA', 'RABBIT'))
);

CREATE INDEX ix_event_outbox_due ON event_outbox (published_at, available_at, created_at);

CREATE TABLE event_inbox (
    consumer VARCHAR(100) NOT NULL,
    message_id UUID NOT NULL,
    message_type VARCHAR(100) NOT NULL,
    message_body TEXT NOT NULL,
    consumed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (consumer, message_id)
);
