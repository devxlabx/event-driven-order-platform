-- Migration V2 : Création de la table order_items
-- Auteur : Yassim BEN HADDOU

CREATE TABLE IF NOT EXISTS order_items (
    id          UUID            NOT NULL,
    order_id    UUID            NOT NULL,
    product_id  VARCHAR(255)    NOT NULL,
    quantity    INTEGER         NOT NULL,
    unit_price  NUMERIC(19, 4)  NOT NULL,

    CONSTRAINT pk_order_items PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT chk_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_items_unit_price CHECK (unit_price >= 0)
);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);

COMMENT ON TABLE order_items IS 'Articles inclus dans une commande';
COMMENT ON COLUMN order_items.order_id IS 'Clé étrangère vers la commande parente';
COMMENT ON COLUMN order_items.product_id IS 'Référence vers l''identifiant du produit dans le catalogue';
COMMENT ON COLUMN order_items.quantity IS 'Quantité commandée (strictement positive)';
COMMENT ON COLUMN order_items.unit_price IS 'Prix unitaire au moment de la commande';
