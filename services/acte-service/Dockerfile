# ---- Runtime stage only ----
# JAR pré-compilé sur l'hôte par 'mvn install' dans start.sh
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY services/acte-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
