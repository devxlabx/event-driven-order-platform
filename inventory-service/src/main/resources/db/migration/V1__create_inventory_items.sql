-- =====================================================================
-- V1 : Création de la table inventory_items
-- =====================================================================
-- Stocke le stock disponible et réservé pour chaque produit.
-- Le productId est la clé primaire naturelle (identifiant fonctionnel).
-- =====================================================================

CREATE TABLE inventory_items (
    product_id          VARCHAR(100)    NOT NULL,
    product_name        VARCHAR(255)    NOT NULL,
    available_quantity  INTEGER         NOT NULL DEFAULT 0,
    reserved_quantity   INTEGER         NOT NULL DEFAULT 0,
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_inventory_items PRIMARY KEY (product_id),
    CONSTRAINT chk_available_quantity_positive CHECK (available_quantity >= 0),
    CONSTRAINT chk_reserved_quantity_positive  CHECK (reserved_quantity >= 0)
);

-- Index pour accélérer les recherches par productId (déjà couverte par la PK)
-- Index sur updated_at pour les requêtes de supervision
CREATE INDEX idx_inventory_items_updated_at ON inventory_items (updated_at DESC);

COMMENT ON TABLE inventory_items IS 'Stock disponible et réservé par produit';
COMMENT ON COLUMN inventory_items.product_id         IS 'Identifiant fonctionnel du produit (clé primaire)';
COMMENT ON COLUMN inventory_items.product_name       IS 'Nom descriptif du produit';
COMMENT ON COLUMN inventory_items.available_quantity IS 'Quantité disponible à la vente (non réservée)';
COMMENT ON COLUMN inventory_items.reserved_quantity  IS 'Quantité actuellement réservée par des commandes en cours';
COMMENT ON COLUMN inventory_items.updated_at         IS 'Horodatage de la dernière modification du stock';
