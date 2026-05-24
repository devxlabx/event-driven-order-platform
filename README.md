# Event-Driven Order Platform

Plateforme de gestion de commandes orientée événements, démontrant une architecture microservices distribuée avec Kafka.

## Pourquoi ce projet

Ce projet illustre la mise en œuvre de patterns avancés pour gérer des transactions distribuées sans coordination centralisée (2PC) :
- **Saga Pattern** : orchestration de workflows multi-services
- **Outbox Pattern** : garantie de publication atomique des événements
- **Event Sourcing** : traçabilité complète des états

## Stack Technique

- **Java 21** / Spring Boot 3.x
- **Apache Kafka** : messaging asynchrone
- **PostgreSQL** : persistance
- **Redis** : cache et état temporaire
- **Docker Compose** : orchestration locale

## Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              Kafka Topics                                   │
│  orders.events │ inventory.events │ payment.events │ shipping.events │ ... │
└───────┬───────────────┬────────────────┬────────────────┬───────────────────┘
        │               │                │                │
   ┌────▼────┐    ┌─────▼─────┐    ┌─────▼─────┐    ┌─────▼─────┐
   │  Order  │    │ Inventory │    │  Payment  │    │ Shipping  │
   │ Service │    │  Service  │    │  Service  │    │  Service  │
   └────┬────┘    └─────┬─────┘    └─────┬─────┘    └─────┬─────┘
        │               │                │                │
        └───────────────┴────────────────┴────────────────┘
                              │
                    ┌─────────▼─────────┐
                    │   PostgreSQL      │
                    │ (bases séparées)  │
                    └───────────────────┘
```

## Services

| Service | Port | Responsabilité |
|---------|------|----------------|
| order-service | 8081 | Création et suivi des commandes, Outbox pattern |
| inventory-service | 8082 | Gestion du stock, réservation, cache Redis |
| payment-service | 8083 | Simulation de paiement, taux d'échec configurable |
| shipping-service | 8084 | Création d'expéditions |
| notification-service | 8085 | Journal des notifications |
| saga-monitor-service | 8086 | Suivi centralisé des sagas |

## Flux Métier

### Flux Nominal
```
1. Client → POST /api/orders
2. order-service → OrderCreatedEvent
3. inventory-service → StockReservedEvent
4. payment-service → PaymentAuthorizedEvent
5. shipping-service → ShippingCreatedEvent
6. order-service → OrderConfirmedEvent
7. notification-service → NotificationSentEvent
```

### Flux d'Échec (Stock)
```
1. inventory-service → StockReservationFailedEvent
2. order-service → OrderCancelledEvent
3. notification-service → NotificationSentEvent (échec)
```

### Flux d'Échec (Paiement)
```
1. payment-service → PaymentFailedEvent
2. inventory-service → libération du stock réservé
3. order-service → OrderCancelledEvent
4. notification-service → NotificationSentEvent (échec)
```

## Topics Kafka

| Topic | Description |
|-------|-------------|
| orders.events | Événements de commande |
| inventory.events | Événements de stock |
| payment.events | Événements de paiement |
| shipping.events | Événements d'expédition |
| notification.events | Événements de notification |
| saga.events | Événements de suivi saga |

## Outbox Pattern

Implémenté dans `order-service` pour garantir la publication atomique :

```sql
-- Transaction unique
BEGIN;
  INSERT INTO orders (...);
  INSERT INTO outbox_events (aggregate_id, event_type, payload, status);
COMMIT;

-- Publisher asynchrone
SELECT * FROM outbox_events WHERE status = 'PENDING';
-- Publie sur Kafka
UPDATE outbox_events SET status = 'PUBLISHED', published_at = NOW();
```

## Saga Pattern

Saga chorégraphiée avec suivi centralisé via `saga-monitor-service` :
- Chaque service émet des événements suite à une action
- Le service suivant réagit à l'événement
- `saga-monitor-service` consolide l'état global

## Lancement

```bash
# Copier le fichier d'environnement
cp .env.example .env

# Démarrer tous les services
docker compose up --build

# Vérifier les services
docker compose ps
```

## URLs

| Service | Swagger UI |
|---------|------------|
| order-service | http://localhost:8081/swagger-ui.html |
| inventory-service | http://localhost:8082/swagger-ui.html |
| payment-service | http://localhost:8083/swagger-ui.html |
| shipping-service | http://localhost:8084/swagger-ui.html |
| notification-service | http://localhost:8085/swagger-ui.html |
| saga-monitor-service | http://localhost:8086/swagger-ui.html |
| Kafka UI | http://localhost:8090 |

## Exemples d'Appels API

Tous les appels nécessitent le header `X-API-Key: order-platform-key-2024`

```bash
# Initialiser le stock
curl -X POST http://localhost:8082/api/inventory/seed \
  -H "X-API-Key: order-platform-key-2024"

# Créer une commande
curl -X POST http://localhost:8081/api/orders \
  -H "X-API-Key: order-platform-key-2024" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "cust-001",
    "items": [
      {"productId": "PROD-001", "quantity": 2, "unitPrice": 29.99},
      {"productId": "PROD-002", "quantity": 1, "unitPrice": 49.99}
    ],
    "currency": "EUR"
  }'

# Consulter une commande
curl http://localhost:8081/api/orders/{orderId} \
  -H "X-API-Key: order-platform-key-2024"

# Consulter l'historique d'événements d'une commande
curl http://localhost:8081/api/orders/{orderId}/events \
  -H "X-API-Key: order-platform-key-2024"

# Consulter le stock
curl http://localhost:8082/api/inventory \
  -H "X-API-Key: order-platform-key-2024"

# Consulter l'état d'une saga
curl http://localhost:8086/api/sagas/{orderId} \
  -H "X-API-Key: order-platform-key-2024"

# Consulter la timeline d'une saga
curl http://localhost:8086/api/sagas/{orderId}/timeline \
  -H "X-API-Key: order-platform-key-2024"
```

## Configuration

### Taux d'échec paiement
```bash
# Dans .env
PAYMENT_FAILURE_RATE=0.2  # 20% d'échec
```

## Tests

```bash
# Lancer les tests d'un service
cd order-service
./mvnw test

# Avec Testcontainers (nécessite Docker)
./mvnw verify
```

## Auteur

**Yassim BEN HADDOU**
