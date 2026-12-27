package org.enclosurefx.driver.generator.masterdata;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/** Opt-in: validate the actual external checkout without depending on it in normal builds. */
final class FullMasterCatalogTest {
  @Test
  @EnabledIfSystemProperty(named = "driverDataDir", matches = ".+")
  void validatesEveryMasterFileAndDataset() throws Exception {
    var selection = new MasterCatalogReader().read(Path.of(System.getProperty("driverDataDir")));
    assertFalse(selection.total().isEmpty(), "Master data checkout must not be empty");
  }
}
