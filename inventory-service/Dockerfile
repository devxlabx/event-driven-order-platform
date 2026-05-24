# =====================================================
# Dockerfile multi-stage pour inventory-service
# Stage 1 : Build Maven
# Stage 2 : Image de production allégée
# =====================================================

FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copie des fichiers de configuration Maven
COPY pom.xml .
COPY src ./src

# Construction du JAR sans les tests (déjà exécutés en CI)
RUN apk add --no-cache maven && mvn clean package -DskipTests

# =====================================================
# Stage 2 : Image de production
# =====================================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Utilisateur non-root pour la sécurité
RUN addgroup -S inventory && adduser -S inventory -G inventory

# Copie du JAR depuis le stage builder
COPY --from=builder /app/target/inventory-service-*.jar app.jar

USER inventory

# Port du service
EXPOSE 8082

# Point d'entrée avec options JVM optimisées pour les conteneurs
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
