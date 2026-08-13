FROM maven:3.9.3-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY . .
RUN mvn -f sharing-service/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /workspace/sharing-service/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app/app.jar"]
