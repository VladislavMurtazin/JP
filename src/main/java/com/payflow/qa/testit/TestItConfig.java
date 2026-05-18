package com.payflow.qa.testit;

import com.payflow.qa.config.AppConfig;

/** TestIT TMS connection settings (from env or application YAML). */
public final class TestItConfig {

  private TestItConfig() {}

  public static String baseUrl() {
    String env = System.getenv("TESTIT_URL");
    if (env != null && !env.isBlank()) {
      return env.replaceAll("/$", "");
    }
    return AppConfig.getInstance().getTestitBaseUrl();
  }

  public static String apiToken() {
    return System.getenv("TESTIT_PRIVATE_TOKEN");
  }

  public static String projectId() {
    String env = System.getenv("TESTIT_PROJECT_ID");
    return env != null ? env : AppConfig.getInstance().getTestitProjectId();
  }

  public static boolean isEnabled() {
    return apiToken() != null
        && !apiToken().isBlank()
        && baseUrl() != null
        && !baseUrl().isBlank();
  }
}
