package org.enclosurefx.application.tools.importing;

import java.util.Comparator;
import java.util.List;
import org.enclosurefx.domain.catalog.DriverCatalogEntry;
import org.enclosurefx.domain.catalog.DriverSource;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.application.services.DriverService;

public final class DriverSanitizer {

  private final DriverService repository;
  private final DriverIdentityResolver identityResolver;
  private final DriverQualityScorer qualityScorer;

  public DriverSanitizer(
      DriverService repository,
      DriverIdentityResolver identityResolver,
      DriverQualityScorer qualityScorer) {
    this.repository = repository;
    this.identityResolver = identityResolver;
    this.qualityScorer = qualityScorer;
  }

  public void sanitize() {
    var entries =
        repository.findIdsBySource(DriverSource.SYSTEM)
            .stream()
            .map(this::load)
            .map(this::canonicalize)
            .toList();

    identityResolver
        .findDuplicates(entries)
        .forEach(this::sanitizeGroup);
  }

  private DriverCatalogEntry load(DriverId id) {
    return repository.findById(id).orElseThrow();
  }

  private DriverCatalogEntry canonicalize(DriverCatalogEntry entry) {
    var canonical = identityResolver.canonicalize(entry);

    if (!canonical.equals(entry)) {
      repository.update(canonical);
    }

    return canonical;
  }

  private void sanitizeGroup(List<DriverCatalogEntry> group) {
    var best = group.stream()
        .max(Comparator.comparingInt(entry -> qualityScorer.score(entry.driver())))
        .orElseThrow();

    var sanitized = identityResolver.canonicalize(best, group);

    repository.update(sanitized);

    group.stream()
        .filter(entry -> !entry.id().equals(best.id()))
        .forEach(entry -> repository.delete(entry.id()));
  }
}
