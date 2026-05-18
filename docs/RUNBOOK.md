# Runbook: PayFlow QA CI Failures

## 1. UI test failed — timeout / element not found

1. Download artifact `failure-artifacts-*` (screenshot + video).
2. Check Allure step — which Task failed.
3. Local repro: `mvn test -Dtest=RecurringPaymentUiTest -DHEADLESS=false`.
4. Verify `PAYFLOW_UI_URL` or WireMock stub HTML matches locators in `RecurringFormLocators`.

## 2. API test — 401/403

1. Confirm `-Denv=dev` uses WireMock (JWT secret in `application-dev.yml`).
2. For staging: ensure `PAYFLOW_JWT_SECRET` is set in CI secrets.
3. Check Allure REST attachment for Authorization header.

## 3. DB / Testcontainers failures

```
Could not find a valid Docker environment
```

- Enable Docker Desktop / Docker in CI runner.
- Tests are skipped with `disabledWithoutDocker = true` if Docker absent — integration tag only.

## 4. Flaky tests

- Check `Retry` annotation usage — metrics in `target/metrics/prometheus.txt` after run.
- Increase correlation ID log search in CI console.
- Do **not** add `Thread.sleep` — fix root cause with explicit waits.

## 5. Playwright in Docker

Ensure image includes browser deps:

```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps chromium"
```

Flags: `--no-sandbox`, `--disable-dev-shm-usage` (already in `PlaywrightSession`).

## 6. Pact contract failure

- Publish consumer pact from `target/pacts`
- Coordinate with backend team before breaking API changes
- Run: `mvn test -Pcontract`

## Escalation

| Severity | Action |
|----------|--------|
| Blocking CI on `main` | Notify QA lead + attach Allure ZIP |
| Single flaky | Create ticket, link correlation ID |
| Security (ZAP) | Review `docker/zap/reports`, do not merge critical findings |
