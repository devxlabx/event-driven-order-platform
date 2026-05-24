-- Migration V1 : Création de la table des états de saga
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS saga_states (
    order_id        UUID        NOT NULL,
    current_step    VARCHAR(40) NOT NULL,
    status          VARCHAR(20) NOT NULL,
    last_event_type VARCHAR(100),
    failure_reason  TEXT,
    started_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at    TIMESTAMP WITH TIME ZONE,
    version         BIGINT      NOT NULL DEFAULT 0,

    CONSTRAINT pk_saga_states PRIMARY KEY (order_id),
    CONSTRAINT chk_saga_states_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'FAILED')),
    CONSTRAINT chk_saga_states_step CHECK (
        current_step IN (
            'ORDER_CREATED',
            'STOCK_RESERVED',
            'PAYMENT_AUTHORIZED',
            'SHIPPING_CREATED',
            'CONFIRMED',
            'STOCK_RESERVATION_FAILED',
            'PAYMENT_FAILED'
        )
    )
);

-- Index pour les requêtes de filtrage par statut
CREATE INDEX IF NOT EXISTS idx_saga_states_status ON saga_states (status);

-- Index pour le tri chronologique
CREATE INDEX IF NOT EXISTS idx_saga_states_started_at ON saga_states (started_at DESC);

COMMENT ON TABLE saga_states IS 'État courant de chaque saga de commande';
COMMENT ON COLUMN saga_states.order_id IS 'Identifiant de la commande (clé primaire)';
COMMENT ON COLUMN saga_states.current_step IS 'Étape courante de la saga';
COMMENT ON COLUMN saga_states.status IS 'Statut global : IN_PROGRESS, COMPLETED, FAILED';
COMMENT ON COLUMN saga_states.version IS 'Version pour le verrouillage optimiste';
