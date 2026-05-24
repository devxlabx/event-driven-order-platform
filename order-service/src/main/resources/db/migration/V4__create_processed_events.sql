-- Migration V4 : Création de la table processed_events (Idempotence)
-- Auteur : Yassim BEN HADDOU
--
-- Cette table assure l'idempotence des consommateurs Kafka.
-- Avant de traiter un événement entrant, le service vérifie que son
-- eventId unique n'est pas déjà enregistré dans cette table.

CREATE TABLE IF NOT EXISTS processed_events (
    event_id      UUID         NOT NULL,
    event_type    VARCHAR(100) NOT NULL,
    processed_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_processed_events PRIMARY KEY (event_id)
);

COMMENT ON TABLE processed_events IS 'Registre des événements Kafka déjà traités pour garantir l''idempotence';
COMMENT ON COLUMN processed_events.event_id IS 'Identifiant unique de l''événement (eventId de l''enveloppe DomainEvent)';
COMMENT ON COLUMN processed_events.event_type IS 'Type de l''événement traité';
COMMENT ON COLUMN processed_events.processed_at IS 'Horodatage du traitement';
