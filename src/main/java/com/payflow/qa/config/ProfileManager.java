package com.payflow.qa.config;

/** Resolves active environment profile from system property or env variable. */
public final class ProfileManager {

  private static final String ENV_KEY = "env";
  private static final String DEFAULT_ENV = "dev";

  private ProfileManager() {}

  public static String currentEnv() {
    String fromProp = System.getProperty(ENV_KEY);
    if (fromProp != null && !fromProp.isBlank()) {
      return fromProp.trim();
    }
    String fromEnv = System.getenv("PAYFLOW_ENV");
    if (fromEnv != null && !fromEnv.isBlank()) {
      return fromEnv.trim();
    }
    return DEFAULT_ENV;
  }
}
