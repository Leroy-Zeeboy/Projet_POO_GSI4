FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
ARG SERVICE_MODULE
COPY . .
RUN mvn -B -Dmaven.test.skip=true -pl services/${SERVICE_MODULE} -am package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
ARG SERVICE_MODULE
ARG SERVICE_PORT
COPY --from=build /app/services/${SERVICE_MODULE}/target/*.jar app.jar
EXPOSE ${SERVICE_PORT}
ENTRYPOINT ["java", "-jar", "app.jar"]
