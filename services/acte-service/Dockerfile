FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
ARG SERVICE_MODULE=acte-service
COPY . .
RUN mvn -B -Dmaven.test.skip=true -pl services/${SERVICE_MODULE} -am package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/services/acte-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
