# Build the jar first from the project root:  ./gradlew :server:fatJar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/sys-design-server.jar app.jar
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
