package org.enclosurefx.serialization.v1.catalog;

import java.util.Objects;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.serialization.v1.driver.DriverDocumentMapper;

public final class DriverCatalogEntryDocumentMapper {

  private final DriverDocumentMapper driverMapper;
  private final DriverCatalogDataDocumentMapper catalogMapper = new DriverCatalogDataDocumentMapper();

  public DriverCatalogEntryDocumentMapper(DriverDocumentMapper driverMapper) {
    this.driverMapper = Objects.requireNonNull(driverMapper);
  }

  public DriverCatalogEntryDocument toDocument(DriverCatalogEntry entry) {
    return new DriverCatalogEntryDocument(
        entry.id().value(),
        entry.source().name(),
        driverMapper.toDocument(entry.driver()),
        catalogMapper.toDocument(entry.catalogData())
    );
  }

  public DriverCatalogEntry toDomain(DriverCatalogEntryDocument document) {
    return new DriverCatalogEntry(
        new DriverId(document.id()),
        parseSource(document.source()),
        driverMapper.toDomain(document.driver()),
        catalogMapper.toDomain(document.catalogData())
    );
  }

  /** Read the historical BUNDLED spelling as SYSTEM. */
  private static DriverSource parseSource(String source) {
    return switch (source) {
      case "BUNDLED", "SYSTEM" -> DriverSource.SYSTEM;
      case "USER" -> DriverSource.USER;
      default -> throw new IllegalArgumentException("Unknown driver source: " + source);
    };
  }
}
