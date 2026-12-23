package org.enclosurefx.driver.io.bundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

final class DriverBundleCodecTest {
  private final DriverBundleCodec codec = new DriverBundleCodec();

  @Test
  void roundTripsExistingV1DocumentAndGzip() throws Exception {
    var entry = new DriverCatalogEntry(DriverId.create(), DriverSource.SYSTEM,
        TestDrivers.eighteenSound10NW650Supplied());
    var entries = List.of(entry);

    var bytes = new ByteArrayOutputStream();
    codec.write(bytes, entries);
    assertTrue(bytes.toString(StandardCharsets.UTF_8)
        .contains("\"enclosurefx-driver-catalog\""));
    assertEquals(entries, codec.read(new ByteArrayInputStream(bytes.toByteArray())));

    var zipped = new ByteArrayOutputStream();
    codec.writeGzip(zipped, entries);
    assertEquals(entries, codec.readGzip(new ByteArrayInputStream(zipped.toByteArray())));
  }

  @Test
  void rejectsUnexpectedFormat() {
    var json = "{\"format\":\"enclosurefx-workspace\",\"version\":1,\"drivers\":[]}";
    assertThrows(IllegalArgumentException.class, () -> codec.read(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))));
  }
}
