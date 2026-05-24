-- Migration V1 : Création de la table des notifications
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS notifications (
    id          UUID        NOT NULL,
    order_id    UUID        NOT NULL,
    channel     VARCHAR(20) NOT NULL,
    type        VARCHAR(30) NOT NULL,
    payload     TEXT,
    status      VARCHAR(20) NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT chk_notifications_channel CHECK (channel IN ('EMAIL', 'SMS', 'PUSH')),
    CONSTRAINT chk_notifications_type CHECK (type IN ('ORDER_CONFIRMED', 'ORDER_CANCELLED', 'PAYMENT_FAILED')),
    CONSTRAINT chk_notifications_status CHECK (status IN ('PENDING', 'SENT', 'FAILED'))
);

-- Index pour les requêtes par commande
CREATE INDEX IF NOT EXISTS idx_notifications_order_id ON notifications (order_id);

-- Index pour les requêtes par statut
CREATE INDEX IF NOT EXISTS idx_notifications_status ON notifications (status);

-- Index pour le tri chronologique
CREATE INDEX IF NOT EXISTS idx_notifications_created_at ON notifications (created_at DESC);

COMMENT ON TABLE notifications IS 'Journal des notifications envoyées aux clients';
COMMENT ON COLUMN notifications.id IS 'Identifiant unique de la notification';
COMMENT ON COLUMN notifications.order_id IS 'Identifiant de la commande associée';
COMMENT ON COLUMN notifications.channel IS 'Canal de diffusion : EMAIL, SMS, PUSH';
COMMENT ON COLUMN notifications.type IS 'Type de notification : ORDER_CONFIRMED, ORDER_CANCELLED, PAYMENT_FAILED';
COMMENT ON COLUMN notifications.payload IS 'Contenu JSON de la notification';
COMMENT ON COLUMN notifications.status IS 'Statut : PENDING, SENT, FAILED';
