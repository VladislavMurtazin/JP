package com.payflow.qa.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.payflow.qa.config.AppConfig;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/** Creates JWT tokens for API authentication in tests. */
public final class JwtTokenFactory {

  private JwtTokenFactory() {}

  public static String createToken(String userId, String merchantId) {
    AppConfig config = AppConfig.getInstance();
    Algorithm algorithm = Algorithm.HMAC256(config.getJwtSecret());
    return JWT.create()
        .withIssuer(config.getJwtIssuer())
        .withSubject(userId)
        .withClaim("merchantId", merchantId)
        .withClaim("role", "merchant_admin")
        .withIssuedAt(Instant.now())
        .withExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
        .sign(algorithm);
  }

  public static String createTokenForUser(String userId) {
    return createToken(userId, "MERCHANT_DEFAULT");
  }

  public static String createExpiredToken(String userId) {
    AppConfig config = AppConfig.getInstance();
    Algorithm algorithm = Algorithm.HMAC256(config.getJwtSecret());
    return JWT.create()
        .withIssuer(config.getJwtIssuer())
        .withSubject(userId)
        .withIssuedAt(Instant.now().minus(2, ChronoUnit.HOURS))
        .withExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
        .sign(algorithm);
  }
}
