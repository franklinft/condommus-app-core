FROM --platform=$BUILDPLATFORM gradle:8.10-jdk23 AS build

WORKDIR /workspace

COPY gradlew gradle.properties settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
COPY app ./app
RUN chmod +x gradlew
RUN ./gradlew :app:bootJar --no-daemon
RUN cp /workspace/app/build/libs/*-SNAPSHOT.jar /workspace/app/app.jar

FROM eclipse-temurin:23-jre

WORKDIR /app

ENV JAVA_OPTS=""
ENV SERVER_PORT=8080

COPY --from=build /workspace/app/app.jar /app/app.jar

RUN mkdir -p /app/logs && chown 10001:10001 /app/logs

USER 10001
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
