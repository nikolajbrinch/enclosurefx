package org.enclosurefx.driver.generator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.generator.masterdata.MasterCatalogReader;
import org.enclosurefx.driver.generator.masterdata.MasterDriverMapper;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;

/** Offline CLI; never installs a bundle into the application. */
public final class DriverBundleGeneratorMain {
  private DriverBundleGeneratorMain() {}

  public static void main(String[] args) throws Exception {
    boolean master = args.length == 3 && "--master-data".equals(args[1]);
    boolean legacy = args.length == 1 || args.length == 2 && "--include-matt".equals(args[1]);
    if (!master && !legacy) {
      throw new IllegalArgumentException(
          "Usage: DriverBundleGeneratorMain <output.json.gz> [--include-matt | --master-data <directory>]");
    }
    var output = Path.of(args[0]);
    if (output.getParent() != null) {
      Files.createDirectories(output.getParent());
    }
    List<DriverCatalogEntry> entries;
    if (master) {
      var selection = new MasterCatalogReader().read(Path.of(args[2]));
      var mapper = new MasterDriverMapper();
      entries = selection.drivers().stream().map(mapper::toEntry).toList();
      System.out.println("Master data status counts: " + selection.total());
      System.out.println("Included status counts: " + selection.included());
    } else {
      entries = new DriverBundleGenerator().collect(args.length == 2);
    }
    try (var stream = Files.newOutputStream(output)) {
      new DriverBundleCodec().writeCompressed(stream, entries);
    }
    System.out.println("Generated candidate bundle with " + entries.size()
        + " drivers: " + output);
  }
}
