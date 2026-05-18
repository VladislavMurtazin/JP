package com.payflow.qa.security;

import com.payflow.qa.config.AppConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.awaitility.Awaitility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Runs ZAP baseline spider and exports HTML report for CI artifacts. */
public final class ZapScanRunner {

  private static final Logger LOG = LoggerFactory.getLogger(ZapScanRunner.class);

  private ZapScanRunner() {}

  public static Path runBaselineScan(String targetUrl, Path reportDir) throws Exception {
    ZapScanClient client = new ZapScanClient();
    if (!client.isAvailable()) {
      LOG.warn("ZAP daemon unavailable — skipping scan");
      return null;
    }
    Files.createDirectories(reportDir);
    client.spiderUrl(targetUrl);
    Awaitility.await()
        .atMost(Duration.ofMinutes(3))
        .pollInterval(Duration.ofSeconds(5))
        .until(() -> client.isSpiderComplete());

    Path report = reportDir.resolve("zap-baseline-report.html");
    client.downloadHtmlReport(report);
    LOG.info("ZAP report saved to {}", report);
    return report;
  }

  public static Path runFromConfig() throws Exception {
    if (!AppConfig.getInstance().isZapEnabled()) {
      LOG.info("ZAP disabled in config");
      return null;
    }
    String target = AppConfig.getInstance().getUiBaseUrl();
    return runBaselineScan(target, Path.of("target", "zap-reports"));
  }
}
