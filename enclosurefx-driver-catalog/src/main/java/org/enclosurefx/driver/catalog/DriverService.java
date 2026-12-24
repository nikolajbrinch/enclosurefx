package org.enclosurefx.driver.catalog;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.driver.persistence.repositories.DriverRepository;
import org.enclosurefx.driver.persistence.repositories.ManufacturerRepository;

/**
 * Service boundary for driver catalog operations.
 *
 * <p>Transaction boundaries belong to this service; repository implementations
 * and database lifecycle are supplied by the application.
 */
public final class DriverService {
  private final DriverRepository repository;
  private final ManufacturerRepository manufacturers;
  private final Consumer<Runnable> transaction;

  public DriverService(DriverRepository repository, ManufacturerRepository manufacturers,
      Consumer<Runnable> transaction) {
    this.repository = Objects.requireNonNull(repository);
    this.manufacturers = Objects.requireNonNull(manufacturers);
    this.transaction = Objects.requireNonNull(transaction);
  }

  public List<DriverCatalogEntry> findBySource(DriverSource source) {
    Objects.requireNonNull(source);
    return repository.findAll().stream().filter(entry -> entry.source() == source).toList();
  }

  public List<DriverCatalogEntry> findAll() {
    return repository.findAll();
  }

  public Optional<DriverCatalogEntry> findById(DriverId id) {
    return repository.findById(id);
  }

  public List<DriverId> findIdsBySource(DriverSource source) {
    return repository.findIdsBySource(source);
  }

  public Optional<DriverId> findMatchingId(DriverSource source, Driver driver) {
    return repository.findMatchingId(source, driver);
  }

  public long count() {
    return repository.count();
  }

  public DriverId save(DriverSource source, Driver driver) {
    var result = new DriverId[1];
    transaction.accept(() -> result[0] = repository.save(source, driver, manufacturers.ensure(source, driver.manufacturer())));
    return result[0];
  }

  public DriverId save(DriverCatalogEntry entry) {
    var result = new DriverId[1];
    transaction.accept(() -> result[0] = repository.save(entry, manufacturers.ensure(entry.source(), entry.driver().manufacturer())));
    return result[0];
  }

  public void update(DriverCatalogEntry entry) {
    transaction.accept(() -> repository.update(entry, manufacturers.ensure(entry.source(), entry.driver().manufacturer())));
  }

  public void delete(DriverId id) {
    transaction.accept(() -> repository.delete(id));
  }

  public void deleteBySource(DriverSource source) {
    transaction.accept(() -> repository.deleteBySource(source));
  }

  /**
   * Apply a catalog snapshot atomically while retaining IDs of matching drivers.
   * No repository implementation details are exposed to callers.
   */
  public void synchronize(DriverSource source, List<DriverCatalogEntry> entries) {
    Objects.requireNonNull(source);
    var snapshot = List.copyOf(entries);
    if (snapshot.stream().anyMatch(entry -> entry.source() != source)) {
      throw new IllegalArgumentException("Catalog contains drivers from another source");
    }
    transaction.accept(() -> {
      var retained = new java.util.HashSet<DriverId>();
      for (var entry : snapshot) {
        var existing = repository.findMatchingId(source, entry.driver());
        if (existing.isPresent()) {
          var id = existing.orElseThrow();
          repository.update(new DriverCatalogEntry(id, source, entry.driver(), entry.catalogData()),
              manufacturers.ensure(source, entry.driver().manufacturer()));
          retained.add(id);
        } else {
          retained.add(repository.save(source, entry.driver(), entry.catalogData(),
              manufacturers.ensure(source, entry.driver().manufacturer())));
        }
      }
      for (var id : repository.findIdsBySource(source)) {
        if (!retained.contains(id)) {
          repository.delete(id);
        }
      }
    });
  }
}
