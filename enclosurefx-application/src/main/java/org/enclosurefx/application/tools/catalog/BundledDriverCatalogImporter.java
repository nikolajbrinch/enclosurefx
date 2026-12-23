package org.enclosurefx.application.tools.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.catalog.v1.DriverCatalogCodec;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;

/** Applies a validated catalog snapshot to the local driver database. */
public final class BundledDriverCatalogImporter {
  private final DriverService driverService;
  private final DriverCatalogCodec codec = new DriverCatalogCodec();

  public BundledDriverCatalogImporter(DriverService driverService) {
    this.driverService = Objects.requireNonNull(driverService);
  }

  public void importFrom(InputStream inputStream) throws IOException {
    var entries = codec.read(inputStream);
    if (entries.stream().anyMatch(entry -> entry.source() != DriverSource.SYSTEM)) {
      throw new IllegalArgumentException("Bundled catalog contains non-SYSTEM drivers");
    }
    if (entries.stream().map(DriverCatalogEntry::id).distinct().count() != entries.size()) {
      throw new IllegalArgumentException("Bundled catalog contains duplicate driver IDs");
    }
    driverService.synchronize(DriverSource.SYSTEM, entries);
  }
}
