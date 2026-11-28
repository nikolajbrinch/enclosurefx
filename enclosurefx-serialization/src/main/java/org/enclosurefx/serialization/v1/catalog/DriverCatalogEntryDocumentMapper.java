package org.enclosurefx.serialization.v1.catalog;


import java.util.Objects;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.serialization.v1.driver.DriverDocumentMapper;

public final class DriverCatalogEntryDocumentMapper {

  private final DriverDocumentMapper driverMapper;

  public DriverCatalogEntryDocumentMapper(
      DriverDocumentMapper driverMapper
  ) {
    this.driverMapper = Objects.requireNonNull(driverMapper);
  }

  public DriverCatalogEntryDocument toDocument(
      DriverCatalogEntry entry
  ) {
    return new DriverCatalogEntryDocument(
        entry.id().value(),
        entry.source().name(),
        driverMapper.toDocument(entry.driver())
    );
  }

  public DriverCatalogEntry toDomain(DriverCatalogEntryDocument document) {
    return new DriverCatalogEntry(
        new DriverId(document.id()),
        parseSource(document.source()),
        driverMapper.toDomain(document.driver())
    );
  }

  /**
   * XXX: Get rid of bundled
   *
   * @param source
   * @return
   */
  private static DriverSource parseSource(String source) {
    return switch (source) {
      case "BUNDLED", "SYSTEM" -> DriverSource.SYSTEM;
      case "USER" -> DriverSource.USER;
      default -> throw new IllegalArgumentException(
          "Unknown driver source: " + source
      );
    };
  }

}
