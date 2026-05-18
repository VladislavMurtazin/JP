# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS deps
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

FROM deps AS build
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM mcr.microsoft.com/playwright/java:v1.49.0-jammy AS runner
WORKDIR /app
COPY --from=build /app/pom.xml .
COPY --from=build /app/src ./src
COPY --from=deps /root/.m2 /root/.m2

ENV HEADLESS=true
ENV PAYFLOW_ENV=dev
ENV CI=true

RUN mvn -B -q exec:java \
  -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install --with-deps chromium firefox"

CMD ["mvn", "-B", "clean", "verify", "-Denv=dev", "-Dheadless=true"]
