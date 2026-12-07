# ---- Runtime stage only ----
# JAR pré-compilé sur l'hôte par 'mvn install' dans start.sh
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY platform/discovery-server/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
