# ──────────────────────────────────────────────
# Étape 1 : Build de l'application Maven
# ──────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Installation de Maven
RUN apk add --no-cache maven

# Copie des fichiers de dépendances pour tirer parti du cache Docker
COPY pom.xml .
RUN mvn dependency:go-offline -B -q 2>/dev/null || true

COPY src ./src

RUN mvn clean package -DskipTests -B && \
    mv target/order-service-*.jar target/app.jar

# ──────────────────────────────────────────────
# Étape 2 : Image d'exécution légère
# ──────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL maintainer="Yassim BEN HADDOU"
LABEL description="Order Service - Plateforme event-driven"

# Utilisateur non-root pour la sécurité
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

COPY --from=builder --chown=appuser:appgroup /app/target/app.jar app.jar

EXPOSE 8081

# Options JVM optimisées pour les conteneurs
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
