# Build context is the repository root (see docker-compose usage), mirroring the original
# .NET Dockerfile's DockerfileContext = ..\..\..

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml pom.xml
COPY src/customer-contract/pom.xml src/customer-contract/pom.xml
COPY src/customer-domain/pom.xml src/customer-domain/pom.xml
COPY src/customer-application/pom.xml src/customer-application/pom.xml
COPY src/customer-infrastructure/pom.xml src/customer-infrastructure/pom.xml
COPY src/customer-api/pom.xml src/customer-api/pom.xml
RUN mvn -q -B dependency:go-offline -pl src/customer-api -am || true

COPY src src
RUN mvn -q -B -pl src/customer-api -am package -DskipTests

FROM eclipse-temurin:21-jre AS final
WORKDIR /app
EXPOSE 8080
COPY --from=build /workspace/src/customer-api/target/customer-api.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
