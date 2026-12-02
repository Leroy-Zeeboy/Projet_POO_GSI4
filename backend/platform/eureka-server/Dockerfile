FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY common common
COPY platform/eureka-server platform/eureka-server
RUN mvn -pl platform/eureka-server -am -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/platform/eureka-server/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","app.jar"]
