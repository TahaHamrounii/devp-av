FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY training-service/pom.xml training-service/pom.xml
COPY fitness-service/pom.xml fitness-service/pom.xml
COPY fitness-service/src fitness-service/src
RUN mvn -pl fitness-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/fitness-service/target/fitness-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
