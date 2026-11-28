package org.enclosurefx.application.tools.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.List;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.serialization.v1.serialization.ObjectMapperFactory;
import org.enclosurefx.serialization.v1.catalog.BundledDriverCatalogDocument;
import org.enclosurefx.serialization.v1.catalog.DriverCatalogEntryDocumentMapper;
import org.enclosurefx.serialization.v1.driver.DriverDocumentMapperFactory;

public final class BundledDriverCatalogImporter {

  private static final String FORMAT = "enclosurefx-driver-catalog";
  private static final int VERSION = 1;

  private final DriverService driverService;
  private final DriverCatalogEntryDocumentMapper entryMapper = new DriverCatalogEntryDocumentMapper(DriverDocumentMapperFactory.create());

  public BundledDriverCatalogImporter(DriverService driverService) {
    this.driverService = Objects.requireNonNull(driverService);
  }

  public void importFrom(InputStream inputStream) throws IOException {

    var objectMapper = ObjectMapperFactory.create();

    var catalog = objectMapper.readValue(inputStream, BundledDriverCatalogDocument.class);

    validate(catalog);

    List<DriverCatalogEntry> entries = catalog.drivers().stream()
        .map(entryMapper::toDomain)
        .toList();
    if (entries.stream().anyMatch(entry -> entry.source() != DriverSource.SYSTEM)) {
      throw new IllegalArgumentException("Bundled catalog contains non-SYSTEM drivers");
    }
    if (entries.stream().map(DriverCatalogEntry::id).distinct().count() != entries.size()) {
      throw new IllegalArgumentException("Bundled catalog contains duplicate driver IDs");
    }

    driverService.synchronize(DriverSource.SYSTEM, entries);
  }

  private void validate(
      BundledDriverCatalogDocument catalog
  ) {
    if (!FORMAT.equals(catalog.format())) {
      throw new IllegalArgumentException(
          "Unsupported driver catalog format: "
              + catalog.format()
      );
    }

    if (catalog.version() != VERSION) {
      throw new IllegalArgumentException(
          "Unsupported driver catalog version: "
              + catalog.version()
      );
    }
  }
}
