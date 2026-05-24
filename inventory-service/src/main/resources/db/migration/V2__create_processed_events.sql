-- =====================================================================
-- V2 : Création de la table processed_events
-- =====================================================================
-- Garantit l'idempotence des événements Kafka consommés.
-- Avant de traiter un événement, on vérifie que son eventId
-- n'est pas déjà présent dans cette table (protection contre les
-- re-livraisons Kafka en cas de redémarrage ou de rebalancement).
-- =====================================================================

CREATE TABLE processed_events (
    event_id        UUID            NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    processed_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_processed_events PRIMARY KEY (event_id)
);

-- Index pour les requêtes de supervision et de purge
CREATE INDEX idx_processed_events_processed_at ON processed_events (processed_at DESC);
CREATE INDEX idx_processed_events_event_type   ON processed_events (event_type);

COMMENT ON TABLE processed_events IS 'Registre des événements Kafka traités (idempotence)';
COMMENT ON COLUMN processed_events.event_id      IS 'Identifiant unique de l''événement (UUID)';
COMMENT ON COLUMN processed_events.event_type    IS 'Type de l''événement traité (ex: OrderCreatedEvent)';
COMMENT ON COLUMN processed_events.processed_at  IS 'Horodatage du traitement de l''événement';
