package org.enclosurefx.driver.catalog.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class DriverCatalogDataTest {
  @Test
  void copiesNestedSupplementalSourceData() {
    var values = new ArrayList<Object>(List.of("first"));
    var input = new LinkedHashMap<String, Object>();
    input.put("variants", values);
    input.put("version", null);
    input.put("format", "web-page");
    var dataset = new DriverCatalogData.Dataset("source", DriverCatalogData.DatasetKind.DATASHEET,
        DriverCatalogData.Origin.fromFields(input), Map.of(),
        null, List.of(), Map.of(), null, Map.of());
    values.add("second");
    input.put("new", "value");
    assertEquals(List.of("first"), dataset.origin().attributes().get("variants"));
    assertTrue(dataset.origin().attributes().containsKey("version"));
    assertFalse(dataset.origin().attributes().containsKey("new"));
    assertThrows(UnsupportedOperationException.class, () -> dataset.origin().attributes().put("new", "value"));
  }

  @Test
  void rejectsRetiredEncodingInSupplementalOriginData() {
    var error = assertThrows(IllegalArgumentException.class, () -> new DriverCatalogData.Origin(
        DriverCatalogData.OriginFormat.WEB_PAGE, null, Map.of("encoding", "utf-8")));
    assertTrue(error.getMessage().contains("origin.encoding"));
    assertTrue(error.getMessage().contains("utf-8"));
  }
}
