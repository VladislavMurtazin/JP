package com.payflow.qa.integration.e2e;

import com.payflow.qa.integration.db.SubscriptionRepository;
import com.payflow.qa.tracing.TracedStep;
import com.payflow.qa.ui.model.RecurringPaymentData;
import java.sql.Connection;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bridges UI flow to DB assertions when mock SUT has no real persistence.
 * On staging with real SUT, only DB verification is used (backend writes rows).
 */
public final class E2eSubscriptionBridge {

  private static final Logger LOG = LoggerFactory.getLogger(E2eSubscriptionBridge.class);

  private E2eSubscriptionBridge() {}

  public static String recordAfterUiCreate(
      RecurringPaymentData data, String userId, String merchantId, Connection connection) {
    return TracedStep.step(
        "Persist subscription to DB after UI create",
        () -> {
          String externalId = "sub_e2e_" + UUID.randomUUID().toString().substring(0, 8);
          double amount = Double.parseDouble(data.amount());
          new SubscriptionRepository(connection)
              .insert(externalId, userId, merchantId, amount, data.currency());
          LOG.info("E2E bridge recorded subscription {}", externalId);
          return externalId;
        });
  }
}
