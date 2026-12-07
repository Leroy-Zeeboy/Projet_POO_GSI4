# ---- Runtime stage only ----
# JAR pré-compilé sur l'hôte par 'mvn install' dans start.sh
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY platform/api-gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
