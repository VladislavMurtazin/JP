package com.payflow.qa;

import com.payflow.qa.extension.TestDataExtension;
import com.payflow.qa.extension.TestLifecycleExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith({TestLifecycleExtension.class, TestDataExtension.class})
public abstract class BaseTest {

  @BeforeEach
  void injectTestData() {
    TestDataExtension.injectFields(this);
  }
}
