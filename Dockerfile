FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY build/libs/pagamento_api-0.0.1-SNAPSHOT.jar /app/pagamento_api.jar

EXPOSE 8080

CMD ["java", "-jar", "/app/pagamento_api.jar"]