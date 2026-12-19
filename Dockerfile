# syntax=docker/dockerfile:1

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace/app
COPY app/ ./
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew --no-daemon clean bootJar
RUN jar_file="$(find build/libs -maxdepth 1 -type f -name 'app-*.jar' ! -name '*-plain.jar' | head -n 1)" \
    && test -n "$jar_file" \
    && cp "$jar_file" /workspace/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 --no-create-home --shell /usr/sbin/nologin appuser
COPY --from=build --chown=appuser:appuser /workspace/app.jar /app/app.jar
USER appuser
ENV PORT=8080
ENV APP_DATASOURCE_URL="jdbc:h2:mem:calendar;DB_CLOSE_DELAY=-1"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
