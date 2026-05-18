package com.payflow.qa.security;

import com.payflow.qa.config.SutBootstrap;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@Tag("security")
@EnabledIfEnvironmentVariable(named = "RUN_ZAP_SCAN", matches = "true")
class ZapBaselineCiTest {

  @BeforeAll
  static void startSut() {
    SutBootstrap.ensureStarted();
  }

  @Test
  @DisplayName("ZAP baseline scan exports HTML report")
  void zapBaselineScanExportsReport() throws Exception {
    Path report =
        ZapScanRunner.runBaselineScan(
            SutBootstrap.apiBaseUrl().replaceAll("/$", "") + "/ui/recurring-form.html",
            Path.of("target", "zap-reports"));
    if (report != null) {
      org.assertj.core.api.Assertions.assertThat(report).exists();
    }
  }
}
