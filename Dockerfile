# Image d'exécution légère (JRE seulement, pas de JDK complet)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Sécurité : l'application ne tourne pas en root
RUN addgroup -S app && adduser -S app -G app

# Le .jar est construit avant par "mvn clean package" (en local ou dans la pipeline)
COPY target/cyberwatch.jar app.jar

USER app
EXPOSE 8090

# Docker vérifie régulièrement que l'application répond
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD wget -qO- http://localhost:8090/api/stats > /dev/null || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
