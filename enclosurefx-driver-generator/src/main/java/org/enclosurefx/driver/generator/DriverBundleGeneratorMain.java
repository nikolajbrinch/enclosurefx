package org.enclosurefx.driver.generator;

import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.driver.generator.masterdata.MasterCatalogReader;
import org.enclosurefx.driver.generator.masterdata.MasterDriverMapper;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;

/** Offline CLI; never installs a bundle into the application. */
public final class DriverBundleGeneratorMain {
  private DriverBundleGeneratorMain() {}

  public static void main(String[] args) throws Exception {
    if (args.length != 3 || !"--master-data".equals(args[1])
        || args[0].isBlank() || args[2].isBlank()) {
      throw new IllegalArgumentException(
          "Usage: DriverBundleGeneratorMain <output.json.gz> --master-data <directory>");
    }

    var output = Path.of(args[0]);
    var selection = new MasterCatalogReader().read(Path.of(args[2]));
    var mapper = new MasterDriverMapper();
    var entries = selection.drivers().stream().map(mapper::toEntry).toList();
    System.out.println("Master data status counts: " + selection.total());
    System.out.println("Included status counts: " + selection.included());

    if (output.getParent() != null) {
      Files.createDirectories(output.getParent());
    }
    try (var stream = Files.newOutputStream(output)) {
      new DriverBundleCodec().writeCompressed(stream, entries);
    }
    System.out.println("Generated candidate bundle with " + entries.size()
        + " drivers: " + output);
  }
}
