-- Migration V2 : Création de la table de la timeline des événements de saga
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS saga_events (
    id           UUID        NOT NULL,
    order_id     UUID        NOT NULL,
    event_type   VARCHAR(100) NOT NULL,
    event_id     VARCHAR(100) NOT NULL,
    occurred_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    service_name VARCHAR(100),
    payload      TEXT,

    CONSTRAINT pk_saga_events PRIMARY KEY (id)
);

-- Index pour les requêtes de timeline par commande
CREATE INDEX IF NOT EXISTS idx_saga_events_order_id ON saga_events (order_id);

-- Index pour le tri chronologique dans la timeline
CREATE INDEX IF NOT EXISTS idx_saga_events_occurred_at ON saga_events (order_id, occurred_at ASC);

-- Contrainte de référence vers les sagas (soft — pas de FK pour flexibilité)
CREATE INDEX IF NOT EXISTS idx_saga_events_event_type ON saga_events (event_type);

COMMENT ON TABLE saga_events IS 'Timeline des événements de chaque saga de commande';
COMMENT ON COLUMN saga_events.id IS 'Identifiant unique de l entrée de timeline';
COMMENT ON COLUMN saga_events.order_id IS 'Identifiant de la commande associée';
COMMENT ON COLUMN saga_events.event_type IS 'Type de l événement reçu';
COMMENT ON COLUMN saga_events.event_id IS 'Identifiant original de l événement source';
COMMENT ON COLUMN saga_events.service_name IS 'Service ayant émis l événement';
COMMENT ON COLUMN saga_events.payload IS 'Données brutes de l événement en JSON';
