package org.enclosurefx.driver.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.junit.jupiter.api.Test;

final class DriverBundleGeneratorTest {
  @Test
  void buildsCandidateWithoutDatabaseAndWithStableIds() throws Exception {
    var generator = new DriverBundleGenerator();
    var entries = generator.collect(false);
    assertTrue(entries.size() > 2000, "WinISD and VituixCAD catalogs must load");
    assertTrue(entries.stream().allMatch(e -> e.source() == DriverSource.SYSTEM));
    assertEquals(entries.size(),
        new HashSet<>(entries.stream().map(e -> e.id()).toList()).size());
    assertEquals(entries.stream().map(e -> e.id()).toList(),
        generator.collect(false).stream().map(e -> e.id()).toList());
  }
}
