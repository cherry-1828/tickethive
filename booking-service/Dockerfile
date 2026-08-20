FROM eclipse-temurin:21-jre
WORKDIR /app
COPY booking-service/target/booking-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
