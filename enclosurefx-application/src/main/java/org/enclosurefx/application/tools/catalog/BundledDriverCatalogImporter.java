package org.enclosurefx.application.tools.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.driver.io.bundle.DriverBundleCodec;

/** Applies a distribution bundle to the local driver database. */
public final class BundledDriverCatalogImporter {
  private final DriverService driverService;
  private final DriverBundleCodec bundles = new DriverBundleCodec();

  public BundledDriverCatalogImporter(DriverService driverService) {
    this.driverService = Objects.requireNonNull(driverService);
  }

  /** For streams that already contain uncompressed v1 bundle JSON. */
  public void importFrom(InputStream inputStream) throws IOException {
    synchronize(bundles.read(inputStream));
  }

  /** Read the shipped .json.gz through the shared bundle codec. */
  public void importCompressedFrom(InputStream inputStream) throws IOException {
    synchronize(bundles.readGzip(inputStream));
  }

  private void synchronize(List<DriverCatalogEntry> entries) {
    if (entries.stream().anyMatch(entry -> entry.source() != DriverSource.SYSTEM)) {
      throw new IllegalArgumentException("Bundled catalog contains non-SYSTEM drivers");
    }
    if (entries.stream().map(DriverCatalogEntry::id).distinct().count() != entries.size()) {
      throw new IllegalArgumentException("Bundled catalog contains duplicate driver IDs");
    }
    driverService.synchronize(DriverSource.SYSTEM, entries);
  }
}
