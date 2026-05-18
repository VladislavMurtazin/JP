package com.payflow.qa.logging;

import java.util.UUID;
import org.slf4j.MDC;

/** Manages correlation ID in SLF4J MDC for traceable logs across test steps. */
public final class CorrelationIdFilter {

  public static final String CORRELATION_ID_KEY = "correlationId";

  private CorrelationIdFilter() {}

  public static String start() {
    String id = UUID.randomUUID().toString().substring(0, 8);
    MDC.put(CORRELATION_ID_KEY, id);
    return id;
  }

  public static void clear() {
    MDC.remove(CORRELATION_ID_KEY);
  }
}
