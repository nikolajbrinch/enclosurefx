package org.enclosurefx.driver.catalog.domain.identity;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CatalogIdentityResolverTest {
  private final CatalogIdentityResolver resolver =
      new CatalogIdentityResolver(new ManufacturerNormalizer(), new DriverModelNormalizer());

  @Test void manufacturerAliasesProduceSameIdentity() {
    assertEquals(resolver.manufacturerHash("18Sound"), resolver.manufacturerHash("Eighteen Sound"));
    assertEquals("manufacturer:v1:eighteen_sound", resolver.manufacturerKey("18 Sound"));
  }

  @Test void driverIdentityNormalizesModelAndImpedance() {
    assertEquals("driver:v1:eighteen_sound|10nw650|8",
        resolver.driverKey("18Sound", "10NW650", new BigDecimal("8.0")));
    assertEquals(resolver.driverHash("18Sound", "10NW650", new BigDecimal("8")),
        resolver.driverHash("Eighteen Sound", "10 NW 650", new BigDecimal("8.0")));
  }

  @Test void rejectsMissingIdentityComponents() {
    assertThrows(IllegalArgumentException.class, () -> resolver.manufacturerKey("  "));
    assertThrows(IllegalArgumentException.class,
        () -> resolver.driverKey("18Sound", "", new BigDecimal("8")));
  }

  @Test void hashesAreSha256Hex() {
    assertEquals(64, resolver.manufacturerHash("B&C").length());
  }
}
