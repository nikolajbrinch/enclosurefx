package org.enclosurefx.driver.catalog.domain;

import java.math.BigDecimal;

/** Source units, with the exact scale factors to SI. No aliases or guessing. */
public enum CatalogUnit implements CatalogToken {
  HERTZ("Hz", "1"),
  OHM("ohm", "1"),
  HENRY("H", "1"),
  MILLIHENRY("mH", "0.001"),
  LITRE("l", "0.001"),
  CUBIC_METRE("m3", "1"),
  SQUARE_CENTIMETRE("cm2", "0.0001"),
  SQUARE_METRE("m2", "1"),
  MILLIMETRE("mm", "0.001"),
  METRE("m", "1"),
  GRAM("g", "0.001"),
  KILOGRAM("kg", "1"),
  MILLIMETRE_PER_NEWTON("mm/N", "0.001"),
  MICROMETRE_PER_NEWTON("um/N", "0.000001"),
  METRE_PER_NEWTON("m/N", "1"),
  KILOGRAM_PER_SECOND("kg/s", "1"),
  TESLA_METRE("Tm", "1"),
  WATT("W", "1");

  private final String token;
  private final BigDecimal scale;

  CatalogUnit(String token, String scale) {
    this.token = token;
    this.scale = new BigDecimal(scale);
  }

  @Override
  public String token() {
    return token;
  }

  public BigDecimal toSi(BigDecimal value) {
    return value.multiply(scale);
  }
}
