-- Migration V1 : Création de la table orders
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS orders (
    id          UUID        NOT NULL,
    customer_id UUID        NOT NULL,
    status      VARCHAR(30) NOT NULL,
    total_amount NUMERIC(19, 4) NOT NULL,
    currency    CHAR(3)     NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_orders PRIMARY KEY (id),
    CONSTRAINT chk_orders_status CHECK (
        status IN (
            'CREATED',
            'STOCK_RESERVED',
            'STOCK_REJECTED',
            'PAYMENT_AUTHORIZED',
            'PAYMENT_FAILED',
            'SHIPPING_CREATED',
            'CONFIRMED',
            'CANCELLED'
        )
    ),
    CONSTRAINT chk_orders_total_amount CHECK (total_amount >= 0)
);

CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at DESC);

COMMENT ON TABLE orders IS 'Table principale des commandes de la plateforme';
COMMENT ON COLUMN orders.id IS 'Identifiant unique de la commande (UUID v4)';
COMMENT ON COLUMN orders.customer_id IS 'Référence vers l''identifiant du client';
COMMENT ON COLUMN orders.status IS 'Statut courant de la commande dans la saga';
COMMENT ON COLUMN orders.currency IS 'Code devise ISO 4217 (EUR, USD, etc.)';
