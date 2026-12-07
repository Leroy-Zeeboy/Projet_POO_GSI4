# ---- Runtime stage only ----
# Les JARs sont pré-compilés sur l'hôte par 'mvn install' dans start.sh
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
ARG SERVICE_MODULE
ARG SERVICE_PORT
# Force cache invalidation quand SERVICE_MODULE change
RUN echo "Building service: ${SERVICE_MODULE}"
COPY services/${SERVICE_MODULE}/target/*.jar app.jar
EXPOSE ${SERVICE_PORT}
ENTRYPOINT ["java", "-jar", "app.jar"]
