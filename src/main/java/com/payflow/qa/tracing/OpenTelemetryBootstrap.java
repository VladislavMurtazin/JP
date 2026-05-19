package com.payflow.qa.tracing;

import com.payflow.qa.config.AppConfig;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Configures OTLP exporter to Jaeger (or any OTLP collector). */
public final class OpenTelemetryBootstrap {

  private static final Logger LOG = LoggerFactory.getLogger(OpenTelemetryBootstrap.class);
  private static volatile boolean initialized;
  private static volatile boolean enabled;

  private OpenTelemetryBootstrap() {}

  public static boolean isEnabled() {
    return enabled;
  }

  public static void init() {
    if (initialized) {
      return;
    }
    synchronized (OpenTelemetryBootstrap.class) {
      if (initialized) {
        return;
      }
      String endpoint = AppConfig.getInstance().getOtelExporterEndpoint();
      if (endpoint == null
          || endpoint.isBlank()
          || "none".equalsIgnoreCase(endpoint.trim())) {
        LOG.info("OpenTelemetry exporter disabled");
        enabled = false;
        initialized = true;
        return;
      }

      OtlpGrpcSpanExporter exporter =
          OtlpGrpcSpanExporter.builder().setEndpoint(endpoint).build();

      Resource resource =
          Resource.getDefault()
              .merge(
                  Resource.builder()
                      .put("service.name", "payflow-recurring-tests")
                      .put("deployment.environment", AppConfig.getInstance().getEnvName())
                      .build());

      SdkTracerProvider tracerProvider =
          SdkTracerProvider.builder()
              .addSpanProcessor(BatchSpanProcessor.builder(exporter).build())
              .setResource(resource)
              .build();

      OpenTelemetrySdk sdk =
          OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).buildAndRegisterGlobal();

      Runtime.getRuntime().addShutdownHook(new Thread(sdk::close));
      LOG.info("OpenTelemetry OTLP exporter -> {}", endpoint);
      enabled = true;
      initialized = true;
    }
  }
}
