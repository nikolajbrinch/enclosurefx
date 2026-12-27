package org.enclosurefx.driver.catalog.domain;

import java.math.BigDecimal;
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
    CatalogDriverType type,
    VerificationStatus verificationStatus,
    List<String> aliases,
    List<VerificationSource> verifiedBy,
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
    if (attributes.containsKey("type")) {
      throw new IllegalArgumentException("Catalog type must not also be stored as a supplemental attribute");
    }
    if (nominalImpedance != null && nominalImpedance.unit() != CatalogUnit.OHM) {
      throw new IllegalArgumentException("Invalid nominalImpedance unit: "
          + CatalogToken.text(nominalImpedance.unit()));
    }
    if (datasets.stream().map(Dataset::id).distinct().count() != datasets.size()) {
      throw new IllegalArgumentException("Duplicate catalog dataset IDs");
    }
    if (defaultDatasetId != null
        && datasets.stream().noneMatch(dataset -> defaultDatasetId.equals(dataset.id()))) {
      throw new IllegalArgumentException("Unknown default catalog dataset: " + defaultDatasetId);
    }
  }

  public static DriverCatalogData empty() {
    return new DriverCatalogData(null, VerificationStatus.UNKNOWN, List.of(), List.of(),
        List.of(), null, null, List.of(), List.of(), null, Map.of());
  }

  /**
   * Type has its own domain field. Keep its explicit token in the existing
   * supplemental-field envelope on disk, so the bundle and DB layouts remain
   * unchanged. A missing type is reserved for legacy metadata.
   */
  public Map<String, Object> storedAttributes() {
    var result = new LinkedHashMap<>(attributes);
    if (type != null) {
      result.put("type", type.token());
    }
    return immutableObject(result);
  }

  public static CatalogDriverType storedType(Map<String, Object> fields) {
    return CatalogToken.optional(CatalogDriverType.class, fields.get("type"), "type");
  }

  public static Map<String, Object> supplementalAttributes(Map<String, Object> fields) {
    var result = new LinkedHashMap<>(fields);
    result.remove("type");
    return immutableObject(result);
  }

  public enum VerificationStatus implements CatalogToken {
    // Legacy/user entries with no verification metadata; never accepted in master data.
    UNKNOWN("unknown"),
    UNREVIEWED("unreviewed"),
    VERIFIED("verified"),
    UNVERIFIED("unverified"),
    CONFLICT("conflict");

    private final String token;

    public static VerificationStatus fromStoredToken(String value) {
      // The unreleased v2 format previously wrote Java enum names.
      return switch (value) {
        case "UNKNOWN" -> UNKNOWN;
        case "UNREVIEWED" -> UNREVIEWED;
        case "VERIFIED" -> VERIFIED;
        case "UNVERIFIED" -> UNVERIFIED;
        case "CONFLICT" -> CONFLICT;
        default -> CatalogToken.read(VerificationStatus.class, value, "verificationStatus");
      };
    }

    VerificationStatus(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum VerificationSource implements CatalogToken {
    MANUFACTURER("manufacturer"),
    DEALER_DATASHEET("dealer-datasheet"),
    ARCHIVED_DATASHEET("archived-datasheet"),
    DATABASE("database"),
    DEALER("dealer"),
    TRANSCRIPTION("transcription");

    private final String token;

    VerificationSource(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum ProductCodeType implements CatalogToken {
    EAN("ean"),
    MPN("mpn");

    private final String token;

    ProductCodeType(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum DatasetKind implements CatalogToken {
    DATASHEET("datasheet"),
    DATASHEET_COPY("datasheet-copy"),
    DEALER("dealer"),
    TRANSCRIPTION("transcription"),
    DATABASE("database"),
    MEASUREMENT("measurement");

    private final String token;

    DatasetKind(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum OriginFormat implements CatalogToken {
    WDR("wdr"),
    VITUIXCAD_DRIVERS("vituixcad-drivers"),
    DATASHEET_PDF("datasheet-pdf"),
    WEB_PAGE("web-page"),
    DATASHEET_DATABASE("datasheet-database"),
    COMPARISON_TABLE("comparison-table");

    private final String token;

    OriginFormat(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum OriginVariant implements CatalogToken {
    PLAIN("plain"),
    PARSTATE("parstate"),
    LEGACY_MAIN("legacy-main"),
    COLUMNS_29("columns-29"),
    LOW_FREQUENCY("low-frequency"),
    COAXIAL("coaxial");

    private final String token;

    OriginVariant(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum SourceEncoding implements CatalogToken {
    ASCII("ascii"),
    UTF_8("utf-8"),
    CP1252("cp1252");

    private final String token;

    SourceEncoding(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public enum CoilWiring implements CatalogToken {
    SERIES("series"),
    PARALLEL("parallel");

    private final String token;

    CoilWiring(String token) {
      this.token = token;
    }

    @Override
    public String token() {
      return token;
    }
  }

  public record ProductCode(ProductCodeType type, String value, String url, String retrieved,
                            Map<String, Object> attributes) {
    public ProductCode {
      Objects.requireNonNull(type);
      Objects.requireNonNull(value);
      if (value.isBlank()) {
        throw new IllegalArgumentException("Product code cannot be blank");
      }
      if (type == ProductCodeType.EAN && !validEan(value)) {
        throw new IllegalArgumentException("Invalid EAN: " + value);
      }
      attributes = immutableObject(attributes);
    }

    private static boolean validEan(String value) {
      if (!value.matches("[0-9]{13}")) {
        return false;
      }
      int sum = 0;
      for (int i = 0; i < 13; i++) {
        sum += (value.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
      }
      return sum % 10 == 0;
    }
  }

  /** Value as stated by a source, without conversion or inference. */
  public record SourceQuantity(String value, CatalogUnit unit, Map<String, Object> attributes) {
    public SourceQuantity {
      Objects.requireNonNull(value);
      try {
        if (new BigDecimal(value).signum() <= 0) {
          throw new IllegalArgumentException("Source quantity must be positive: " + value);
        }
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Invalid numeric source quantity: " + value, e);
      }
      attributes = immutableObject(attributes);
    }

    public BigDecimal siValue() {
      var number = new BigDecimal(value);
      return unit == null ? number : unit.toSi(number);
    }

    public SourceQuantity(String value, CatalogUnit unit) {
      this(value, unit, Map.of());
    }
  }

  public record VoiceCoils(int count, CoilWiring wiring, Map<String, Object> attributes) {
    public VoiceCoils {
      attributes = immutableObject(attributes);
      if (count < 1) {
        throw new IllegalArgumentException("Voice coil count must be positive");
      }
    }

    public VoiceCoils(int count, CoilWiring wiring) {
      this(count, wiring, Map.of());
    }
  }

  /** Fixed origin vocabulary, plus source-specific structured provenance. */
  public record Origin(OriginFormat format, OriginVariant variant, SourceEncoding encoding,
                       Map<String, Object> attributes) {
    public Origin {
      Objects.requireNonNull(format);
      attributes = immutableObject(attributes);
      if (attributes.containsKey("format") || attributes.containsKey("variant")
          || attributes.containsKey("encoding")) {
        throw new IllegalArgumentException("Fixed origin fields must not also be supplemental attributes");
      }
      boolean allowed = switch (format) {
        case WDR -> variant == OriginVariant.PLAIN || variant == OriginVariant.PARSTATE
            || variant == OriginVariant.LEGACY_MAIN;
        case VITUIXCAD_DRIVERS -> variant == OriginVariant.COLUMNS_29;
        case COMPARISON_TABLE -> variant == OriginVariant.LOW_FREQUENCY || variant == OriginVariant.COAXIAL;
        default -> variant == null;
      };
      if (!allowed) {
        throw new IllegalArgumentException("Invalid origin.variant " + CatalogToken.text(variant)
            + " for origin.format " + format.token());
      }
      if ((format == OriginFormat.WDR || format == OriginFormat.VITUIXCAD_DRIVERS) && encoding == null) {
        throw new IllegalArgumentException("Missing origin.encoding for " + format.token());
      }
    }

    public static Origin fromFields(Map<String, Object> fields) {
      var extra = new LinkedHashMap<>(fields);
      extra.remove("format");
      extra.remove("variant");
      extra.remove("encoding");
      return new Origin(CatalogToken.read(OriginFormat.class, fields.get("format"), "origin.format"),
          CatalogToken.optional(OriginVariant.class, fields.get("variant"), "origin.variant"),
          CatalogToken.optional(SourceEncoding.class, fields.get("encoding"), "origin.encoding"), extra);
    }

    public Map<String, Object> fields() {
      var fields = new LinkedHashMap<String, Object>();
      fields.put("format", format.token());
      fields.put("variant", CatalogToken.text(variant));
      if (encoding != null) {
        fields.put("encoding", encoding.token());
      }
      fields.putAll(attributes);
      return immutableObject(fields);
    }
  }

  public record Dataset(
      String id,
      DatasetKind kind,
      Origin origin,
      Map<CatalogParameter, SourceQuantity> parameters,
      VoiceCoils voiceCoils,
      List<CatalogParameter> calculatedInSource,
      Map<String, Object> extra,
      String note,
      Map<String, Object> attributes
  ) {
    public Dataset {
      Objects.requireNonNull(id);
      Objects.requireNonNull(kind);
      Objects.requireNonNull(origin);
      var copy = new LinkedHashMap<>(parameters);
      copy.forEach((parameter, quantity) -> parameter.validateUnit(quantity.unit()));
      parameters = Collections.unmodifiableMap(copy);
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
