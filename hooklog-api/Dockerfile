FROM gradle:8.10.2-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY hooklog-api/build.gradle hooklog-api/build.gradle
COPY hooklog-api/src hooklog-api/src
RUN gradle :hooklog-api:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/hooklog-api/build/libs/*.jar /app/hooklog-api.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/hooklog-api.jar"]
