-- Migration V3 : Création de la table d'idempotence des événements traités
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS processed_events (
    event_id      VARCHAR(100) NOT NULL,
    event_type    VARCHAR(100) NOT NULL,
    processed_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_processed_events PRIMARY KEY (event_id)
);

CREATE INDEX IF NOT EXISTS idx_processed_events_processed_at ON processed_events (processed_at);

COMMENT ON TABLE processed_events IS 'Table d idempotence pour garantir le traitement unique des événements Kafka';
