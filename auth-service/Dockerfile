FROM maven:3.9.3-eclipse-temurin-17 AS builder
WORKDIR /workspace
# Copy entire repo to allow Maven to resolve parent POM and multi-module build
COPY . .
# Build only the auth-service module
RUN mvn -f auth-service/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
# Copy the built jar for auth-service
COPY --from=builder /workspace/auth-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
