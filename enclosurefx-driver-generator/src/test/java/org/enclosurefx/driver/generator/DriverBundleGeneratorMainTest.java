package org.enclosurefx.driver.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.driver.catalog.domain.CatalogDriverType;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class DriverBundleGeneratorMainTest {
  @TempDir Path temp;

  @Test
  void rejectsLegacyInvocationWithoutTouchingAnExistingCandidate() throws Exception {
    var output = temp.resolve("candidate.json.gz");
    Files.writeString(output, "previous candidate");
    assertThrows(IllegalArgumentException.class,
        () -> DriverBundleGeneratorMain.main(new String[]{output.toString()}));
    assertThrows(IllegalArgumentException.class,
        () -> DriverBundleGeneratorMain.main(new String[]{output.toString(), "--include-matt"}));
    assertEquals("previous candidate", Files.readString(output));
  }

  @Test
  void buildsCandidateFromExplicitMasterData() throws Exception {
    var master = temp.resolve("master data");
    var drivers = master.resolve("drivers/example");
    Files.createDirectories(drivers);
    Files.writeString(master.resolve("catalog-rules.json"), """
        {"format":"enclosurefx-catalog-rules","version":1,"include":{"status":["verified"]}}
        """);
    Files.writeString(drivers.resolve("reference.json"), """
        {"format":"enclosurefx-driver","version":1,"type":"driver",
         "manufacturer":"Example","model":"Reference","status":"verified",
         "verifiedBy":["manufacturer"],"nominalImpedance":{"value":"8","unit":"ohm"},
         "default":"published",
         "datasets":[{"id":"published","kind":"datasheet",
                      "origin":{"format":"datasheet-pdf"},
                      "parameters":{"fs":{"value":"45","unit":"Hz"},
                                    "re":{"value":"5.6","unit":"ohm"},
                                    "qes":{"value":"0.4"},"qms":{"value":"5"},
                                    "vas":{"value":"30","unit":"l"},
                                    "sd":{"value":"300","unit":"cm2"},
                                    "xmax":{"value":"5","unit":"mm"}}}]}
        """);
    var output = temp.resolve("out/candidate.json.gz");
    DriverBundleGeneratorMain.main(new String[]{output.toString(), "--master-data", master.toString()});
    assertTrue(Files.isRegularFile(output));
    try (var input = Files.newInputStream(output)) {
      var entries = new DriverBundleCodec().readCompressed(input);
      assertEquals(1, entries.size());
      var entry = entries.getFirst();
      assertEquals(DriverSource.SYSTEM, entry.source());
      assertEquals("Reference", entry.driver().model());
      assertEquals(CatalogDriverType.DRIVER, entry.catalogData().type());
      assertEquals("published", entry.catalogData().defaultDatasetId());
    }
  }

  @Test
  void invalidMasterDataDoesNotCreateACandidate() throws Exception {
    var output = temp.resolve("out/candidate.json.gz");
    assertThrows(IOException.class,
        () -> DriverBundleGeneratorMain.main(
            new String[]{output.toString(), "--master-data", temp.resolve("missing").toString()}));
    assertFalse(Files.exists(output));
    assertFalse(Files.exists(output.getParent()));
  }
}
