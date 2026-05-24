-- Migration V3 : Création de la table outbox_events (Outbox Pattern)
-- Auteur : Yassim BEN HADDOU
--
-- Cette table garantit la publication atomique des événements de domaine.
-- Les événements sont persistés dans la même transaction que l'agrégat,
-- puis publiés sur Kafka par le scheduler OutboxPublisherScheduler.

CREATE TABLE IF NOT EXISTS outbox_events (
    id            UUID         NOT NULL,
    aggregate_id  UUID         NOT NULL,
    event_type    VARCHAR(100) NOT NULL,
    event_version VARCHAR(10)  NOT NULL DEFAULT '1.0',
    payload       TEXT         NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    published_at  TIMESTAMPTZ,
    retry_count   INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_outbox_events PRIMARY KEY (id),
    CONSTRAINT chk_outbox_events_status CHECK (
        status IN ('PENDING', 'PUBLISHED', 'FAILED')
    ),
    CONSTRAINT chk_outbox_retry_count CHECK (retry_count >= 0)
);

CREATE INDEX IF NOT EXISTS idx_outbox_status ON outbox_events(status)
    WHERE status = 'PENDING';
CREATE INDEX IF NOT EXISTS idx_outbox_aggregate_id ON outbox_events(aggregate_id);
CREATE INDEX IF NOT EXISTS idx_outbox_created_at ON outbox_events(created_at ASC);

COMMENT ON TABLE outbox_events IS 'Table Outbox pour la publication atomique des événements de domaine vers Kafka';
COMMENT ON COLUMN outbox_events.aggregate_id IS 'Identifiant de l''agrégat source (ex: order_id)';
COMMENT ON COLUMN outbox_events.event_type IS 'Nom qualifié de l''événement (ex: OrderCreatedEvent)';
COMMENT ON COLUMN outbox_events.payload IS 'Corps de l''événement sérialisé en JSON';
COMMENT ON COLUMN outbox_events.status IS 'Statut de publication : PENDING, PUBLISHED ou FAILED';
COMMENT ON COLUMN outbox_events.retry_count IS 'Nombre de tentatives de publication échouées';
