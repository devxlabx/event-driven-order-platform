-- =====================================================================
-- V3 : Données initiales de démonstration
-- =====================================================================
-- Insère 10 produits de démonstration avec stock initial.
-- Ces données servent de base de référence pour les tests et démonstrations.
-- Peuvent être réinitialisées via POST /api/inventory/seed.
-- =====================================================================

INSERT INTO inventory_items (product_id, product_name, available_quantity, reserved_quantity, updated_at)
VALUES
    ('PROD-001', 'Laptop Pro 15"',                50,  0, NOW()),
    ('PROD-002', 'Souris ergonomique sans fil',   150, 0, NOW()),
    ('PROD-003', 'Clavier mécanique RGB',          75,  0, NOW()),
    ('PROD-004', 'Écran 4K 27 pouces',             30,  0, NOW()),
    ('PROD-005', 'Casque audio Bluetooth',        100, 0, NOW()),
    ('PROD-006', 'Webcam HD 1080p',                60,  0, NOW()),
    ('PROD-007', 'Hub USB-C 7 ports',             200, 0, NOW()),
    ('PROD-008', 'Disque SSD externe 1TB',         80,  0, NOW()),
    ('PROD-009', 'Tapis de souris XXL',           300, 0, NOW()),
    ('PROD-010', 'Lampe de bureau LED',           120, 0, NOW())
ON CONFLICT (product_id) DO NOTHING;
