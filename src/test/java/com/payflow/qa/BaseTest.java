package com.payflow.qa;

import com.payflow.qa.extension.TestDataExtension;
import com.payflow.qa.extension.TestLifecycleExtension;
import com.payflow.qa.testit.TestItExtension;
import com.payflow.qa.tracing.OpenTelemetryBootstrap;
import com.payflow.qa.tracing.TracingExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith({
  TestLifecycleExtension.class,
  TestDataExtension.class,
  TracingExtension.class,
  TestItExtension.class
})
public abstract class BaseTest {

  static {
    OpenTelemetryBootstrap.init();
  }

  @BeforeEach
  void injectTestData() {
    TestDataExtension.injectFields(this);
  }
}
