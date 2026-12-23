package org.enclosurefx.application.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;

/** Integrates the shared bundle format with application-owned driver persistence. */
public final class DriverBundleService {
  private final DriverService drivers;
  private final DriverBundleCodec codec = new DriverBundleCodec();

  public DriverBundleService(DriverService drivers) {
    this.drivers = Objects.requireNonNull(drivers);
  }

  /** Import the shipped gzip bundle without changing any USER drivers. */
  public void importSystemCompressed(InputStream input) throws IOException {
    synchronizeSystem(codec.readCompressed(input));
  }

  /** Import uncompressed bundle JSON, useful for testing and external tools. */
  public void importSystem(InputStream input) throws IOException {
    synchronizeSystem(codec.read(input));
  }

  /** Export USER drivers in the same format as a standard distribution bundle. */
  public void exportUsersCompressed(OutputStream output) throws IOException {
    codec.writeCompressed(output, drivers.findBySource(DriverSource.USER));
  }

  private void synchronizeSystem(List<DriverCatalogEntry> entries) {
    if (entries.stream().anyMatch(e -> e.source() != DriverSource.SYSTEM)) {
      throw new IllegalArgumentException("SYSTEM bundle contains a USER driver");
    }
    if (entries.stream().map(DriverCatalogEntry::id).distinct().count() != entries.size()) {
      throw new IllegalArgumentException("Bundle contains duplicate driver IDs");
    }
    drivers.synchronize(DriverSource.SYSTEM, entries);
  }
}
