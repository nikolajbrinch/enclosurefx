package org.enclosurefx.driver.persistence.repositories;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;

public interface DriverRepository
 {

  Optional<DriverCatalogEntry> findById(DriverId id);

  List<DriverCatalogEntry> findAll();

  long count();

  Optional<DriverId> findMatchingId(DriverSource source, Driver driver);

  List<DriverId> findIdsBySource(DriverSource source);

  default DriverId save(DriverSource source, Driver driver, UUID manufacturerId) {
    return save(source, driver, DriverCatalogData.empty(), manufacturerId);
  }

  /** Allocate a database ID and persist both the physical driver and its full catalog data. */
  DriverId save(DriverSource source, Driver driver, DriverCatalogData catalogData, UUID manufacturerId);

  DriverId save(DriverCatalogEntry entry, UUID manufacturerId);

  void update(DriverCatalogEntry entry, UUID manufacturerId);

  void delete(DriverId id);

  void deleteBySource(DriverSource driverSource);
}
