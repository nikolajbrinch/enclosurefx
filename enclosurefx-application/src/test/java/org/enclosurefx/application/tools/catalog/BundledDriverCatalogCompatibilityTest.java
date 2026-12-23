package org.enclosurefx.application.tools.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;
import org.junit.jupiter.api.Test;

/** New bundle I/O must continue reading the original shipped catalog unmodified. */
final class BundledDriverCatalogCompatibilityTest {
  @Test
  void existingBundledCatalogStillDecodes() throws Exception {
    try (var source = BundledDriverCatalogCompatibilityTest.class.getResourceAsStream(
        "/drivers/bundled-drivers.json.gz")) {
      assertNotNull(source, "The original bundled resource must remain available");
      var entries = new DriverBundleCodec().readGzip(source);
      assertEquals(2897, entries.size());
      assertTrue(entries.stream().allMatch(entry -> entry.source() == DriverSource.SYSTEM));
      assertEquals(entries.size(), entries.stream().map(DriverCatalogEntry::id).distinct().count());
    }
  }
}
