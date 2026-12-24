package org.enclosurefx.application.workspace.serialization.v1.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.serialization.v1.catalog.BundledDriverCatalogDocument;
import org.enclosurefx.serialization.v1.catalog.DriverCatalogEntryDocumentMapper;
import org.enclosurefx.test.domain.TestDrivers;
import org.enclosurefx.serialization.v1.serialization.ObjectMapperFactory;
import org.enclosurefx.serialization.v1.driver.DriverDocumentMapperFactory;
import org.junit.jupiter.api.Test;

class BundledDriverCatalogSerializationTest {

  @Test
  void roundTripsBundledDriverCatalog() throws Exception {
    var objectMapper = ObjectMapperFactory.create();
    var driverDocumentMapper = DriverDocumentMapperFactory.create();
    var catalogEntryDocumentMapper = new DriverCatalogEntryDocumentMapper(driverDocumentMapper);

    var originalEntry =
        new DriverCatalogEntry(
            new DriverId(UUID.fromString("d5a7b078-9c64-4946-9a37-8765a1a505bd")),
            DriverSource.SYSTEM,
            TestDrivers.eighteenSound10NW650Supplied()
        );

    var originalDocument = new BundledDriverCatalogDocument("enclosurefx-driver-catalog",
        1,
        List.of(catalogEntryDocumentMapper.toDocument(originalEntry))
    );

    var json = objectMapper.writeValueAsString(originalDocument);

    var restoredDocument = objectMapper.readValue(json, BundledDriverCatalogDocument.class);

    assertEquals(originalDocument, restoredDocument);

    var restoredEntry = catalogEntryDocumentMapper.toDomain(restoredDocument.drivers().getFirst());

    assertEquals(originalEntry, restoredEntry);
  }
}
