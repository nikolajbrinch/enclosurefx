package org.enclosurefx.driver.catalog.domain;

import static org.enclosurefx.driver.catalog.domain.CatalogUnit.*;

import java.math.BigDecimal;
import java.util.Set;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.SourceQuantity;

/** Parameters in a master dataset, independent of the simulator's physical model. */
public enum CatalogParameter implements CatalogToken {
  FS("fs", HERTZ),
  RE("re", OHM),
  LE("le", MILLIHENRY, HENRY),
  QMS("qms"),
  QES("qes"),
  QTS("qts"),
  VAS("vas", LITRE, CUBIC_METRE),
  SD("sd", SQUARE_CENTIMETRE, SQUARE_METRE),
  XMAX("xmax", MILLIMETRE, METRE),
  MMS("mms", GRAM, KILOGRAM),
  CMS("cms", MILLIMETRE_PER_NEWTON, MICROMETRE_PER_NEWTON, METRE_PER_NEWTON),
  RMS("rms", KILOGRAM_PER_SECOND),
  BL("bl", TESLA_METRE),
  PE("pe", WATT);

  private final String token;
  private final Set<CatalogUnit> units;

  CatalogParameter(String token, CatalogUnit... units) {
    this.token = token;
    this.units = Set.of(units);
  }

  @Override
  public String token() {
    return token;
  }

  public void validateUnit(CatalogUnit unit) {
    if (unit == null ? !units.isEmpty() : !units.contains(unit)) {
      throw new IllegalArgumentException("Invalid unit for parameter " + token + ": "
          + CatalogToken.text(unit));
    }
  }

  public BigDecimal toSi(SourceQuantity quantity) {
    validateUnit(quantity.unit());
    return quantity.siValue();
  }
}
