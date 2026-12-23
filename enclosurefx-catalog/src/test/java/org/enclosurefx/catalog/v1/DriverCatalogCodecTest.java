package org.enclosurefx.catalog.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

final class DriverCatalogCodecTest {
  @Test
  void roundTripPreservesDriverAndV1Envelope() throws Exception {
    var entry = new DriverCatalogEntry(
        new DriverId(UUID.fromString("d5a7b078-9c64-4946-9a37-8765a1a505bd")),
        DriverSource.SYSTEM, TestDrivers.eighteenSound10NW650Supplied());

    var codec = new DriverCatalogCodec();
    var output = new ByteArrayOutputStream();
    codec.write(output, List.of(entry));

    var json = output.toString(StandardCharsets.UTF_8);
    assertTrue(json.contains("\"enclosurefx-driver-catalog\""));
    assertTrue(json.contains("\"version\""));
    assertEquals(List.of(entry), codec.read(
        new ByteArrayInputStream(output.toByteArray())));
  }

  @Test
  void refusesUnexpectedCatalogFormatBeforeUsingEntries() {
    var codec = new DriverCatalogCodec();
    var json = "{\"format\":\"enclosurefx-workspace\",\"version\":1,\"drivers\":[]}";
    assertThrows(IllegalArgumentException.class,
        () -> codec.read(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))));
  }
}
