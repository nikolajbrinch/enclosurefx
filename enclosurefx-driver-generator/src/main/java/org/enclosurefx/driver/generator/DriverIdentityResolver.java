package org.enclosurefx.driver.generator;

import org.enclosurefx.driver.catalog.domain.identity.DriverModelNormalizer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.math.function.BigDecimalEvaluator;

public final class DriverIdentityResolver {

  private final DriverModelNormalizer modelNormalizer;
  private final BigDecimalEvaluator evaluator;

  public DriverIdentityResolver(
      DriverModelNormalizer modelNormalizer,
      BigDecimalEvaluator evaluator) {
    this.modelNormalizer = modelNormalizer;
    this.evaluator = evaluator;
  }

  public List<List<DriverCatalogEntry>> findDuplicates(List<DriverCatalogEntry> entries) {
    var groups = new HashMap<DriverKey, List<DriverCatalogEntry>>();

    for (var entry : entries) {
      var key = key(entry.driver());

      if (key == null) {
        continue;
      }

      groups.computeIfAbsent(key, ignored -> new ArrayList<>())
          .add(entry);
    }

    return groups.values()
        .stream()
        .filter(group -> group.size() > 1)
        .toList();
  }

  public BigDecimal impedance(Driver driver) {
    return driver.nominalImpedance()
        .optional()
        .map(NominalImpedance::ohms)
        .map(evaluator::apply)
        .map(BigDecimal::stripTrailingZeros)
        .orElse(null);
  }

  public DriverCatalogEntry canonicalize(DriverCatalogEntry entry) {
    var impedance = impedance(entry.driver());

    if (impedance == null || impedance.scale() > 0) {
      return entry;
    }

    var model = modelNormalizer.canonicalize(entry.driver().model(), impedance.intValueExact());

    if (model == null || model.isBlank() || model.equals(entry.driver().model())) {
      return entry;
    }

    return withModel(entry, model);
  }

  public DriverCatalogEntry canonicalize(DriverCatalogEntry entry, List<DriverCatalogEntry> group) {
    return withModel(entry, canonicalModel(group));
  }

  private DriverCatalogEntry withModel(DriverCatalogEntry entry, String model) {
    if (!(entry.driver() instanceof LoudspeakerDriver loudspeaker)) {
      throw new IllegalArgumentException("Unsupported driver type: " + entry.driver().getClass());
    }

    return new DriverCatalogEntry(
        entry.id(),
        entry.source(),
        new LoudspeakerDriver(
            loudspeaker.manufacturer(),
            model,
            loudspeaker.active(),
            loudspeaker.nominalDiameter(),
            loudspeaker.nominalImpedance(),
            loudspeaker.parameters(),
            loudspeaker.limits(),
            loudspeaker.characteristics()
        ),
        entry.catalogData()
    );
  }

  private DriverKey key(Driver driver) {
    var impedance = impedance(driver);

    if (impedance == null || impedance.scale() > 0) {
      return null;
    }

    var model = modelNormalizer.normalize(driver.model(), impedance.intValueExact());

    if (model == null || model.isBlank()) {
      return null;
    }

    return new DriverKey(normalizeManufacturer(driver.manufacturer()), model, impedance);
  }

  private String normalizeManufacturer(String value) {
    return value == null
        ? ""
        : value.trim().toLowerCase(Locale.ROOT);
  }

  private String canonicalModel(List<DriverCatalogEntry> group) {
    return group.stream()
        .map(DriverCatalogEntry::driver)
        .map(Driver::model)
        .filter(model -> model != null && !model.isBlank())
        .min(Comparator.comparingInt(this::modelNamePenalty)
            .thenComparingInt(String::length)
            .thenComparing(String.CASE_INSENSITIVE_ORDER))
        .orElseThrow();
  }

  private int modelNamePenalty(String model) {
    var penalty = 0;

    if (model.contains("_")) {
      penalty += 10;
    }

    if (model.contains("  ")) {
      penalty += 5;
    }

    if (!model.equals(model.trim())) {
      penalty += 5;
    }

    return penalty;
  }

  private record DriverKey(
      String manufacturer,
      String model,
      BigDecimal impedance) {

  }

}
