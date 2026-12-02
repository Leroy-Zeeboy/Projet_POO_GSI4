FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY platform/config-server platform/config-server
RUN mvn -pl platform/config-server -am -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/platform/config-server/target/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","app.jar"]
