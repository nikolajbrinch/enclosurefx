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
    var dataset = new DriverCatalogData.Dataset("source", "database", input, Map.of(),
        null, List.of(), Map.of(), null, Map.of());
    values.add("second");
    input.put("new", "value");
    assertEquals(List.of("first"), dataset.origin().get("variants"));
    assertTrue(dataset.origin().containsKey("version"));
    assertFalse(dataset.origin().containsKey("new"));
    assertThrows(UnsupportedOperationException.class, () -> dataset.origin().put("new", "value"));
  }
}
