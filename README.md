# PayFlow Recurring Payments — Test Framework

Senior-level automation framework for the **Recurring Payments** module (FinTech PayFlow).

**Repository:** [github.com/VladislavMurtazin/JP](https://github.com/VladislavMurtazin/JP)

## Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21, Kotlin (API DSL) |
| UI | Playwright Java (headless in CI/Docker) |
| API | RestAssured + Kotlin DSL |
| DB | Testcontainers PostgreSQL + Flyway |
| Contracts | Pact JVM |
| Reports | Allure |
| Build | Maven |

## Prerequisites

### Windows (автоустановка, без winget)

```powershell
powershell -ExecutionPolicy Bypass -File scripts\setup-windows.ps1
```

Скрипт скачает в `.tools/`: **JDK 21 (Temurin)**, **Maven 3.9.9**, **Maven Wrapper**, установит Playwright и прогонит smoke API-тестов.

Дальше используйте только wrapper:

```powershell
.\mvnw.cmd clean verify
```

### Вручную

1. **JDK 21** — `java -version` → `21.x`
2. **Maven 3.9+** или `mvnw` / `mvnw.cmd`
3. **Playwright:** `mvnw exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args=install`
4. **Docker** (optional) — Testcontainers DB + E2E

> **Note:** `dev` → WireMock mock SUT. `staging` → реальные URL из YAML (`useMockSut: false`).

## Интеграции

| Фича | Как включить |
|------|----------------|
| **TestIT TMS** | `TESTIT_URL`, `TESTIT_PRIVATE_TOKEN`, аннотация `@TmsLink("TC-RP-101")` |
| **Jaeger traces** | `OTEL_EXPORTER_OTLP_ENDPOINT=http://localhost:4317` (или `none` чтобы отключить) |
| **Staging SUT** | `mvnw test -Pstaging -Denv=staging` + `PAYFLOW_USE_MOCK=false` |
| **SonarQube** | `mvnw sonar:sonar -Dsonar.token=$SONAR_TOKEN` |
| **ZAP scan** | `RUN_ZAP_SCAN=true mvnw test -Dtest=ZapBaselineCiTest` |

## Quick start

```bash
# Default profile: dev (WireMock on random port)
./mvnw clean verify

# By tag
mvn test -Papi-only
mvn test -Pui-only
mvn test -Pintegration   # requires Docker
mvn test -Pcontract
mvn test -Psecurity

# Environment
mvn clean verify -Pstaging -Denv=staging
```

## Profiles

| Profile | Purpose |
|---------|---------|
| `dev` (default) | Local WireMock + headless UI |
| `staging` / `prod` | External URLs from YAML |
| `api-only` / `ui-only` | Filter by JUnit `@Tag` |

Configuration: `src/main/resources/application-{env}.yml`

Override via env:

- `PAYFLOW_ENV` / `-Denv=`
- `PAYFLOW_API_URL`, `PAYFLOW_UI_URL`
- `HEADLESS=true|false`
- `LOG_LEVEL=DEBUG`

## Project layout

```
src/main/java/com/payflow/qa/     # Config, extensions, security, metrics
src/main/kotlin/.../dsl/          # Kotlin API DSL
src/test/java/.../ui/             # Page Object + Screenplay + UI tests
src/test/java/.../api/            # API clients, security, contracts
src/test/java/.../integration/db/ # Testcontainers + JDBC
docker/                           # Dockerfile, compose, ZAP policy
.github/workflows/ci.yml          # Matrix: browser × env
```

## Docker

```bash
docker compose -f docker/docker-compose.yml run --rm tests
```

## Allure

```bash
mvn clean verify
mvn allure:serve
```

## CI

GitHub Actions: matrix **chromium/firefox** × **dev/staging**, Allure + failure artifacts.

## Documentation

- [ADR-001: Screenplay + Page Object](docs/adr/001-screenplay-and-page-object.md)
- [Runbook: CI failures](docs/RUNBOOK.md)

## Cursor IDE

Rules: `.cursor/rules/payflow-sdet.mdc`  
VS Code/Java: `.vscode/settings.json` — update `java.jdt.ls.java.home` to your JDK 21 path.

## Git workflow (assignment)

```bash
git checkout -b feature/recurring-framework-bootstrap
# work in logical commits
git push -u origin feature/recurring-framework-bootstrap
```

Suggested commit sequence:

1. `chore: init maven project and gitignore`
2. `feat: add core config, extensions and logging`
3. `feat: add kotlin api dsl and api tests`
4. `feat: add playwright ui framework and tests`
5. `feat: add testcontainers db and pact contracts`
6. `feat: add security checks and docker ci pipeline`
7. `docs: add readme adr and runbook`
