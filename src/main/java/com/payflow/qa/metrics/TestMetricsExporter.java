package com.payflow.qa.metrics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Exports test duration and flaky counters in Prometheus text format. */
public final class TestMetricsExporter {

  private static final Logger LOG = LoggerFactory.getLogger(TestMetricsExporter.class);
  private static final ConcurrentHashMap<String, List<Long>> DURATIONS = new ConcurrentHashMap<>();
  private static final AtomicInteger FLAKY_COUNT = new AtomicInteger();

  private TestMetricsExporter() {}

  public static void recordDuration(String testName, long durationMs) {
    DURATIONS.computeIfAbsent(testName, k -> new ArrayList<>()).add(durationMs);
  }

  public static void recordFlakyRetry() {
    FLAKY_COUNT.incrementAndGet();
  }

  public static void exportTo(Path outputFile) throws IOException {
    StringBuilder sb = new StringBuilder();
    sb.append("# HELP payflow_test_duration_ms Test duration in milliseconds\n");
    sb.append("# TYPE payflow_test_duration_ms gauge\n");
    for (var entry : DURATIONS.entrySet()) {
      long last = entry.getValue().get(entry.getValue().size() - 1);
      sb.append("payflow_test_duration_ms{test=\"")
          .append(sanitize(entry.getKey()))
          .append("\"} ")
          .append(last)
          .append("\n");
    }
    sb.append("# HELP payflow_test_flaky_retries_total Flaky test retries\n");
    sb.append("# TYPE payflow_test_flaky_retries_total counter\n");
    sb.append("payflow_test_flaky_retries_total ").append(FLAKY_COUNT.get()).append("\n");
    Files.writeString(outputFile, sb.toString());
    LOG.info("Metrics exported to {}", outputFile);
  }

  private static String sanitize(String name) {
    return name.replace("\"", "\\\"").replace("\n", "");
  }
}
