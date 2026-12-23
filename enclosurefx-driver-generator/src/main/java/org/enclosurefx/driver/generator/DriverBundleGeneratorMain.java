package org.enclosurefx.driver.generator;

import java.nio.file.Files;
import java.nio.file.Path;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;

/** CLI: generate-driver-catalog.sh <candidate.json.gz> [--include-matt]. */
public final class DriverBundleGeneratorMain {
  private DriverBundleGeneratorMain() {}

  public static void main(String[] args) throws Exception {
    if (args.length < 1 || args.length > 2
        || args.length == 2 && !"--include-matt".equals(args[1])) {
      throw new IllegalArgumentException(
          "Usage: DriverBundleGeneratorMain <output.json.gz> [--include-matt]");
    }
    var output = Path.of(args[0]);
    if (output.getParent() != null) {
      Files.createDirectories(output.getParent());
    }
    var entries = new DriverBundleGenerator().collect(args.length == 2);
    try (var stream = Files.newOutputStream(output)) {
      new DriverBundleCodec().writeCompressed(stream, entries);
    }
    System.out.println("Generated candidate bundle with " + entries.size()
        + " drivers: " + output);
  }
}
