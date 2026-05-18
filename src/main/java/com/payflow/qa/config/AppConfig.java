package com.payflow.qa.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads environment-specific YAML configuration (dev/staging/prod). */
public final class AppConfig {

  private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);
  private static final ObjectMapper MAPPER =
      new ObjectMapper(new YAMLFactory()).registerModule(new JavaTimeModule());

  private static volatile AppConfig instance;

  private String baseUrl;
  private String apiBaseUrl;
  private String uiBaseUrl;
  private Duration defaultTimeout;
  private Duration apiTimeout;
  private String jwtSecret;
  private String jwtIssuer;
  private int parallelThreads;
  private boolean headless;
  private boolean zapEnabled;
  private String zapHost;
  private int zapPort;
  private long apiP95ThresholdMs;
  private boolean useMockSut = true;
  private String testitBaseUrl;
  private String testitProjectId;
  private String otelExporterEndpoint;
  private String jdbcUrl;

  private AppConfig() {}

  public static AppConfig getInstance() {
    if (instance == null) {
      synchronized (AppConfig.class) {
        if (instance == null) {
          instance = load();
        }
      }
    }
    return instance;
  }

  /** For tests: reset singleton between parallel suites if needed. */
  public static void reset() {
    instance = null;
  }

  private static AppConfig load() {
    String env = ProfileManager.currentEnv();
    String resource = "application-" + env + ".yml";
    LOG.info("Loading configuration from {}", resource);
    try (InputStream in =
        AppConfig.class.getClassLoader().getResourceAsStream(resource)) {
      if (in == null) {
        throw new IllegalStateException("Config file not found: " + resource);
      }
      AppConfig config = MAPPER.readValue(in, AppConfig.class);
      config.applyEnvOverrides();
      LOG.info(
          "Config loaded: env={}, mockSut={}, api={}, ui={}, headless={}",
          env,
          config.useMockSut,
          config.apiBaseUrl,
          config.uiBaseUrl,
          config.headless);
      return config;
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load config: " + resource, e);
    }
  }

  private void applyEnvOverrides() {
  if (System.getenv("PAYFLOW_API_URL") != null) {
      apiBaseUrl = System.getenv("PAYFLOW_API_URL");
    }
    if (System.getenv("PAYFLOW_UI_URL") != null) {
      uiBaseUrl = System.getenv("PAYFLOW_UI_URL");
    }
    if (System.getenv("HEADLESS") != null) {
      headless = Boolean.parseBoolean(System.getenv("HEADLESS"));
    }
    if (System.getenv("PAYFLOW_USE_MOCK") != null) {
      useMockSut = Boolean.parseBoolean(System.getenv("PAYFLOW_USE_MOCK"));
    }
    if (System.getenv("PAYFLOW_DB_URL") != null) {
      jdbcUrl = System.getenv("PAYFLOW_DB_URL");
    }
    if (System.getenv("OTEL_EXPORTER_OTLP_ENDPOINT") != null) {
      otelExporterEndpoint = System.getenv("OTEL_EXPORTER_OTLP_ENDPOINT");
    }
  }

  public String getEnvName() {
    return ProfileManager.currentEnv();
  }

  public boolean isUseMockSut() {
    return useMockSut;
  }

  public String getTestitBaseUrl() {
    return testitBaseUrl;
  }

  public String getTestitProjectId() {
    return testitProjectId != null ? testitProjectId : "payflow-recurring";
  }

  public String getOtelExporterEndpoint() {
    return otelExporterEndpoint;
  }

  public String getJdbcUrl() {
    return jdbcUrl;
  }

  public String getBaseUrl() {
    return Objects.requireNonNullElse(baseUrl, apiBaseUrl);
  }

  public String getApiBaseUrl() {
    return apiBaseUrl;
  }

  public String getUiBaseUrl() {
    return uiBaseUrl;
  }

  public Duration getDefaultTimeout() {
    return defaultTimeout != null ? defaultTimeout : Duration.ofSeconds(30);
  }

  public Duration getApiTimeout() {
    return apiTimeout != null ? apiTimeout : Duration.ofSeconds(15);
  }

  public String getJwtSecret() {
    return jwtSecret;
  }

  public String getJwtIssuer() {
    return jwtIssuer;
  }

  public int getParallelThreads() {
    return parallelThreads > 0 ? parallelThreads : 2;
  }

  public boolean isHeadless() {
    return headless;
  }

  public boolean isZapEnabled() {
    return zapEnabled;
  }

  public String getZapHost() {
    return zapHost;
  }

  public int getZapPort() {
    return zapPort;
  }

  public long getApiP95ThresholdMs() {
    return apiP95ThresholdMs > 0 ? apiP95ThresholdMs : 500L;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public void setApiBaseUrl(String apiBaseUrl) {
    this.apiBaseUrl = apiBaseUrl;
  }

  public void setUiBaseUrl(String uiBaseUrl) {
    this.uiBaseUrl = uiBaseUrl;
  }

  public void setDefaultTimeout(Duration defaultTimeout) {
    this.defaultTimeout = defaultTimeout;
  }

  public void setApiTimeout(Duration apiTimeout) {
    this.apiTimeout = apiTimeout;
  }

  public void setJwtSecret(String jwtSecret) {
    this.jwtSecret = jwtSecret;
  }

  public void setJwtIssuer(String jwtIssuer) {
    this.jwtIssuer = jwtIssuer;
  }

  public void setParallelThreads(int parallelThreads) {
    this.parallelThreads = parallelThreads;
  }

  public void setHeadless(boolean headless) {
    this.headless = headless;
  }

  public void setZapEnabled(boolean zapEnabled) {
    this.zapEnabled = zapEnabled;
  }

  public void setZapHost(String zapHost) {
    this.zapHost = zapHost;
  }

  public void setZapPort(int zapPort) {
    this.zapPort = zapPort;
  }

  public void setApiP95ThresholdMs(long apiP95ThresholdMs) {
    this.apiP95ThresholdMs = apiP95ThresholdMs;
  }

  public void setUseMockSut(boolean useMockSut) {
    this.useMockSut = useMockSut;
  }

  public void setTestitBaseUrl(String testitBaseUrl) {
    this.testitBaseUrl = testitBaseUrl;
  }

  public void setTestitProjectId(String testitProjectId) {
    this.testitProjectId = testitProjectId;
  }

  public void setOtelExporterEndpoint(String otelExporterEndpoint) {
    this.otelExporterEndpoint = otelExporterEndpoint;
  }

  public void setJdbcUrl(String jdbcUrl) {
    this.jdbcUrl = jdbcUrl;
  }
}
