package com.payflow.qa.integration.db;

import org.flywaydb.core.Flyway;
import com.payflow.qa.BaseTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Tag("integration")
@Testcontainers(disabledWithoutDocker = true)
public abstract class DbTestBase extends BaseTest {

  private static final Logger LOG = LoggerFactory.getLogger(DbTestBase.class);

  @Container
  protected static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:15-alpine")
          .withDatabaseName("payflow_test")
          .withUsername("test")
          .withPassword("test");

  static {
    POSTGRES.start();
    Flyway.configure()
        .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
        .locations("classpath:db/migration")
        .load()
        .migrate();
    LOG.info("PostgreSQL ready: {}", POSTGRES.getJdbcUrl());
  }

  @BeforeEach
  void truncateTables() throws Exception {
    try (var conn = POSTGRES.createConnection("");
        var stmt = conn.createStatement()) {
      stmt.execute("TRUNCATE TABLE subscriptions, audit_log RESTART IDENTITY CASCADE");
    }
  }

  @AfterAll
  static void logShutdown() {
    LOG.info("DB tests finished; container stopped by Testcontainers lifecycle");
  }

  protected String jdbcUrl() {
    return POSTGRES.getJdbcUrl();
  }
}
