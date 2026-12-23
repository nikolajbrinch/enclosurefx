package org.enclosurefx.application.tools.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.zip.GZIPInputStream;
import org.enclosurefx.catalog.v1.DriverCatalogCodec;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.junit.jupiter.api.Test;

/** The extraction must preserve the format of the existing shipped bundle. */
final class BundledDriverCatalogCompatibilityTest {
  @Test
  void existingBundledCatalogStillDecodes() throws Exception {
    try (var source = BundledDriverCatalogCompatibilityTest.class.getResourceAsStream(
        "/drivers/bundled-drivers.json.gz")) {
      assertNotNull(source, "The application bundle must remain on the runtime classpath");
      try (var gzip = new GZIPInputStream(source)) {
        var entries = new DriverCatalogCodec().read(gzip);
        assertEquals(2897, entries.size());
        assertTrue(entries.stream().allMatch(entry -> entry.source() == DriverSource.SYSTEM));
        assertEquals(entries.size(), entries.stream().map(DriverCatalogEntry::id).distinct().count());
      }
    }
  }
}
