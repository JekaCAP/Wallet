FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY target/wallet-service-1.0-SNAPSHOT.jar wallet-service.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","wallet-service.jar"]