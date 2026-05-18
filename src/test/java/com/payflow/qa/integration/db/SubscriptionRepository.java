package com.payflow.qa.integration.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubscriptionRepository {

  private static final Logger LOG = LoggerFactory.getLogger(SubscriptionRepository.class);

  private final Connection connection;

  public SubscriptionRepository(Connection connection) {
    this.connection = connection;
  }

  public void insert(
      String externalId, String userId, String merchantId, double amount, String currency) {
    String sql =
        """
        INSERT INTO subscriptions (external_id, user_id, merchant_id, amount, currency, schedule_every, schedule_day)
        VALUES (?, ?, ?, ?, ?, 'MONTH', 15)
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, externalId);
      ps.setString(2, userId);
      ps.setString(3, merchantId);
      ps.setDouble(4, amount);
      ps.setString(5, currency);
      ps.executeUpdate();
      LOG.debug("Inserted subscription {}", externalId);
    } catch (Exception e) {
      throw new IllegalStateException("Insert failed", e);
    }
  }

  public Optional<String> findStatusByExternalId(String externalId) {
    String sql = "SELECT status FROM subscriptions WHERE external_id = ?";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, externalId);
      ResultSet rs = ps.executeQuery();
      if (rs.next()) {
        return Optional.of(rs.getString("status"));
      }
      return Optional.empty();
    } catch (Exception e) {
      throw new IllegalStateException("Query failed", e);
    }
  }
}
