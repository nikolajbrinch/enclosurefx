package org.enclosurefx.driver.catalog.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Product and dataset information belonging to the catalog, not the physical
 * simulation model. Source measurements retain their original text and units.
 */
public record DriverCatalogData(
    VerificationStatus verificationStatus,
    List<String> aliases,
    List<String> verifiedBy,
    List<ProductCode> productCodes,
    SourceQuantity nominalImpedance,
    String defaultDatasetId,
    List<Dataset> datasets,
    List<Map<String, Object>> rejected,
    String note,
    Map<String, Object> attributes
) {

  public DriverCatalogData {
    Objects.requireNonNull(verificationStatus);
    aliases = List.copyOf(aliases);
    verifiedBy = List.copyOf(verifiedBy);
    productCodes = List.copyOf(productCodes);
    datasets = List.copyOf(datasets);
    rejected = rejected.stream().map(DriverCatalogData::immutableObject).toList();
    attributes = immutableObject(attributes);
    if (datasets.stream().map(Dataset::id).distinct().count() != datasets.size()) {
      throw new IllegalArgumentException("Duplicate catalog dataset IDs");
    }
    if (defaultDatasetId != null
        && datasets.stream().noneMatch(dataset -> defaultDatasetId.equals(dataset.id()))) {
      throw new IllegalArgumentException("Unknown default catalog dataset: " + defaultDatasetId);
    }
  }

  public static DriverCatalogData empty() {
    return new DriverCatalogData(VerificationStatus.UNKNOWN, List.of(), List.of(),
        List.of(), null, null, List.of(), List.of(), null, Map.of());
  }

  public enum VerificationStatus {
    UNKNOWN, UNREVIEWED, VERIFIED, UNVERIFIED, CONFLICT
  }

  public record ProductCode(String type, String value, String url, String retrieved,
                            Map<String, Object> attributes) {
    public ProductCode {
      Objects.requireNonNull(type);
      Objects.requireNonNull(value);
      attributes = immutableObject(attributes);
    }
  }

  /** Value as stated by a source, without conversion or inference. */
  public record SourceQuantity(String value, String unit, Map<String, Object> attributes) {
    public SourceQuantity {
      Objects.requireNonNull(value);
      attributes = immutableObject(attributes);
    }

    public SourceQuantity(String value, String unit) {
      this(value, unit, Map.of());
    }
  }

  public record VoiceCoils(int count, String wiring, Map<String, Object> attributes) {
    public VoiceCoils {
      attributes = immutableObject(attributes);
      if (count < 1) {
        throw new IllegalArgumentException("Voice coil count must be positive");
      }
    }

    public VoiceCoils(int count, String wiring) {
      this(count, wiring, Map.of());
    }
  }

  public record Dataset(
      String id,
      String kind,
      Map<String, Object> origin,
      Map<String, SourceQuantity> parameters,
      VoiceCoils voiceCoils,
      List<String> calculatedInSource,
      Map<String, Object> extra,
      String note,
      Map<String, Object> attributes
  ) {
    public Dataset {
      Objects.requireNonNull(id);
      Objects.requireNonNull(kind);
      origin = immutableObject(origin);
      parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
      calculatedInSource = List.copyOf(calculatedInSource);
      extra = immutableObject(extra);
      attributes = immutableObject(attributes);
    }
  }

  /**
   * Source-specific supplemental fields can contain nested JSON values.
   * Keep their structure without depending on a JSON library in the domain.
   */
  private static Map<String, Object> immutableObject(Map<String, Object> values) {
    var copy = new LinkedHashMap<String, Object>();
    values.forEach((key, value) -> copy.put(Objects.requireNonNull(key), immutableValue(value)));
    return Collections.unmodifiableMap(copy);
  }

  private static Object immutableValue(Object value) {
    if (value == null || value instanceof String || value instanceof Number
        || value instanceof Boolean) {
      return value;
    }
    if (value instanceof Map<?, ?> map) {
      var copy = new LinkedHashMap<String, Object>();
      map.forEach((key, item) -> {
        if (!(key instanceof String name)) {
          throw new IllegalArgumentException("Catalog object key must be text");
        }
        copy.put(name, immutableValue(item));
      });
      return Collections.unmodifiableMap(copy);
    }
    if (value instanceof List<?> list) {
      var copy = new ArrayList<Object>(list.size());
      list.forEach(item -> copy.add(immutableValue(item)));
      return Collections.unmodifiableList(copy);
    }
    throw new IllegalArgumentException("Unsupported catalog value: " + value.getClass());
  }
}
