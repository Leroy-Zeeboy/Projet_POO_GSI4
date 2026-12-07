# ---- Runtime stage only ----
# JAR pré-compilé sur l'hôte par 'mvn install' dans start.sh
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY platform/config-server/target/*.jar app.jar
COPY config-repo ./config-repo
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
