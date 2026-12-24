package org.enclosurefx.driver.io.bundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

final class DriverBundleCodecTest {
  private final DriverBundleCodec codec = new DriverBundleCodec();

  @Test
  void roundTripsJsonAndCompressedBundle() throws Exception {
    var entries = List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM,
        TestDrivers.eighteenSound10NW650Supplied()));
    var json = new ByteArrayOutputStream();
    codec.write(json, entries);
    assertTrue(json.toString(StandardCharsets.UTF_8)
        .contains("\"enclosurefx-driver-catalog\""));
    assertEquals(entries, codec.read(new ByteArrayInputStream(json.toByteArray())));

    var gzip = new ByteArrayOutputStream();
    codec.writeCompressed(gzip, entries);
    assertEquals(entries, codec.readCompressed(new ByteArrayInputStream(gzip.toByteArray())));
  }

  @Test
  void readsLegacyVersionOneWithoutCatalogData() throws Exception {
    var entries = List.of(new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM,
        TestDrivers.eighteenSound10NW650Supplied()));
    var json = new ByteArrayOutputStream();
    codec.write(json, entries);
    var legacy = json.toString(StandardCharsets.UTF_8)
        .replaceFirst("\"version\"\\s*:\\s*2", "\"version\":1")
        .replaceFirst(",\\s*\"catalogData\"\\s*:\\s*null", "");
    assertTrue(legacy.contains("\"version\":1"));
    assertTrue(!legacy.contains("\"catalogData\""));
    assertEquals(entries, codec.read(new ByteArrayInputStream(legacy.getBytes(StandardCharsets.UTF_8))));
  }

  @Test
  void rejectsWrongEnvelope() {
    var wrong = "{\"format\":\"enclosurefx-workspace\",\"version\":1,\"drivers\":[]}";
    assertThrows(IllegalArgumentException.class,
        () -> codec.read(new ByteArrayInputStream(wrong.getBytes(StandardCharsets.UTF_8))));
  }
}

