package org.enclosurefx.driver.catalog.domain.identity;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Stable, versioned catalog identities. Normalize names before deriving their keys.
 * Never change a v1 rule in place: add a new version and migrate persisted keys.
 */
public final class CatalogIdentityResolver {
  private final ManufacturerNormalizer manufacturers;
  private final DriverModelNormalizer models;

  public CatalogIdentityResolver(ManufacturerNormalizer manufacturers, DriverModelNormalizer models) {
    this.manufacturers = Objects.requireNonNull(manufacturers);
    this.models = Objects.requireNonNull(models);
  }

  public String manufacturerKey(String manufacturer) {
    var normalized = manufacturers.normalize(manufacturer);
    if (normalized == null) {
      throw new IllegalArgumentException("Manufacturer is required");
    }
    return "manufacturer:v1:" + canonical(normalized);
  }

  public String driverKey(String manufacturer, String model, BigDecimal impedance) {
    Objects.requireNonNull(impedance, "impedance");
    if (impedance.signum() <= 0 || impedance.stripTrailingZeros().scale() > 0) {
      throw new IllegalArgumentException("A positive integral nominal impedance is required");
    }
    int ohms = impedance.intValueExact();
    var normalizedModel = models.normalize(model, ohms);
    if (normalizedModel.isBlank()) {
      throw new IllegalArgumentException("Model is required");
    }
    return "driver:v1:" + manufacturerKey(manufacturer).substring("manufacturer:v1:".length())
        + "|" + canonical(normalizedModel) + "|" + impedance.stripTrailingZeros().toPlainString();
  }

  public String manufacturerHash(String manufacturer) {
    return hash(manufacturerKey(manufacturer));
  }

  public String driverHash(String manufacturer, String model, BigDecimal impedance) {
    return hash(driverKey(manufacturer, model, impedance));
  }

  private static String canonical(String value) {
    return value.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
  }

  public static String hash(String identity) {
    Objects.requireNonNull(identity, "identity");
    try {
      return HexFormat.of().formatHex(
          MessageDigest.getInstance("SHA-256").digest(identity.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 unavailable", e);
    }
  }
}
