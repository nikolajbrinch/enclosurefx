package org.enclosurefx.driver.generator.masterdata;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.enclosurefx.driver.catalog.domain.CatalogDriverType;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
import org.enclosurefx.driver.catalog.domain.CatalogToken;
import org.enclosurefx.driver.catalog.domain.CatalogUnit;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.CoilWiring;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.DatasetKind;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.Origin;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.ProductCodeType;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationSource;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationStatus;
import tools.jackson.databind.ObjectMapper;

/** Reads the offline masterdata format; no application or workspace I/O. */
public final class MasterCatalogReader {
  private static final Set<CatalogParameter> RADIATOR_PARAMETERS = Set.of(
      CatalogParameter.FS, CatalogParameter.QMS, CatalogParameter.VAS, CatalogParameter.SD,
      CatalogParameter.XMAX, CatalogParameter.MMS, CatalogParameter.CMS, CatalogParameter.RMS);
  private final ObjectMapper json = new ObjectMapper();

  public record MasterDriver(Path relativePath, String manufacturer, String model,
                             DriverCatalogData catalogData) {}

  public record Selection(List<MasterDriver> drivers,
                          Map<VerificationStatus, Integer> total,
                          Map<VerificationStatus, Integer> included) {
    public Selection {
      drivers = List.copyOf(drivers);
      total = Map.copyOf(total);
      included = Map.copyOf(included);
    }
  }

  public Selection read(Path root) throws IOException {
    var rulesFile = root.resolve("catalog-rules.json");
    Set<VerificationStatus> statuses;
    try {
      var rules = readObject(rulesFile);
      envelope(rules, "enclosurefx-catalog-rules");
      statuses = new LinkedHashSet<>();
      Object included = object(rules.get("include"), "include").get("status");
      if (!(included instanceof List<?>)) {
        throw new IllegalArgumentException("include.status must be an array");
      }
      for (String value : strings(included, "status")) {
        statuses.add(status(value));
      }
    } catch (RuntimeException e) {
      throw invalid(rulesFile, e);
    }
    var total = new EnumMap<VerificationStatus, Integer>(VerificationStatus.class);
    var included = new EnumMap<VerificationStatus, Integer>(VerificationStatus.class);
    var selected = new ArrayList<MasterDriver>();
    var manufacturerByFolder = new LinkedHashMap<Path, String>();
    var folderByManufacturer = new LinkedHashMap<String, Path>();
    var failures = new ArrayList<IOException>();
    Path directory = root.resolve("drivers");
    try (var paths = Files.walk(directory)) {
      for (Path file : paths.filter(Files::isRegularFile)
          .filter(path -> path.getFileName().toString().endsWith(".json")).sorted().toList()) {
        try {
          MasterDriver driver = readDriver(file, directory.relativize(file));
          checkManufacturerFolder(driver, manufacturerByFolder, folderByManufacturer);
          var metadata = driver.catalogData();
          total.merge(metadata.verificationStatus(), 1, Integer::sum);
          if (statuses.contains(metadata.verificationStatus()) && metadata.defaultDatasetId() != null) {
            selected.add(driver);
            included.merge(metadata.verificationStatus(), 1, Integer::sum);
          }
        } catch (IOException e) {
          failures.add(e);
        } catch (IllegalArgumentException e) {
          failures.add(invalid(file, e));
        }
      }
    }
    if (!failures.isEmpty()) {
      var failure = new IOException("Master catalog validation failed (" + failures.size() + " files):"
          + System.lineSeparator() + String.join(System.lineSeparator(),
              failures.stream().map(Throwable::getMessage).toList()));
      failures.forEach(failure::addSuppressed);
      throw failure;
    }
    return new Selection(selected, total, included);
  }

  private static void checkManufacturerFolder(MasterDriver driver, Map<Path, String> byFolder,
                                              Map<String, Path> byManufacturer) {
    var folder = driver.relativePath().getParent();
    if (folder == null) {
      throw new IllegalArgumentException("Driver must be in a manufacturer folder");
    }
    var knownName = byFolder.putIfAbsent(folder, driver.manufacturer());
    if (knownName != null && !knownName.equals(driver.manufacturer())) {
      throw new IllegalArgumentException("Manufacturer " + driver.manufacturer()
          + " conflicts with " + knownName + " in " + folder);
    }
    var knownFolder = byManufacturer.putIfAbsent(driver.manufacturer(), folder);
    if (knownFolder != null && !knownFolder.equals(folder)) {
      throw new IllegalArgumentException("Manufacturer " + driver.manufacturer()
          + " already has a folder " + knownFolder + ", not " + folder);
    }
  }

  public MasterDriver readDriver(Path file, Path relativePath) throws IOException {
    try {
      var root = readObject(file);
      envelope(root, "enclosurefx-driver");
      var manufacturer = requiredText(root.get("manufacturer"), "manufacturer");
      var model = requiredText(root.get("model"), "model");
      if (!(root.get("verifiedBy") instanceof List<?>)) {
        throw new IllegalArgumentException("verifiedBy must be an array");
      }
      if (!(root.get("datasets") instanceof List<?>)) {
        throw new IllegalArgumentException("datasets must be an array");
      }
      var datasets = objects(root.get("datasets"), "datasets").stream().map(this::dataset).toList();
      var productCodes = objects(root.get("productCodes"), "productCodes").stream()
          .map(this::productCode).toList();
      var data = new DriverCatalogData(
          CatalogToken.read(CatalogDriverType.class, root.get("type"), "type"),
          status(requiredText(root.get("status"), "status")),
          strings(root.get("aliases"), "aliases"),
          tokens(VerificationSource.class, root.get("verifiedBy"), "verifiedBy"),
          productCodes, quantityOrNull(root.get("nominalImpedance"), "nominalImpedance"),
          optionalText(root.get("default"), "default"), datasets,
          objects(root.get("rejected"), "rejected"), optionalText(root.get("note"), "note"),
          remainder(root, "format", "version", "type", "manufacturer", "model", "status", "aliases",
              "verifiedBy", "productCodes", "nominalImpedance", "default", "datasets", "rejected", "note"));
      validateFile(data);
      return new MasterDriver(relativePath, manufacturer, model, data);
    } catch (RuntimeException e) {
      throw invalid(file, e);
    }
  }

  private Map<String, Object> readObject(Path file) throws IOException {
    try (var input = Files.newInputStream(file)) {
      return object(json.readValue(input, Map.class), "document");
    } catch (RuntimeException e) {
      throw invalid(file, e);
    }
  }

  // These rules apply to one source file, before any future same-driver merge.
  private static void validateFile(DriverCatalogData data) {
    boolean verified = data.verificationStatus() == VerificationStatus.VERIFIED;
    if (verified == data.verifiedBy().isEmpty()) {
      throw new IllegalArgumentException("verifiedBy must be nonempty only for verified files");
    }
    if (verified && data.verifiedBy().stream().allMatch(source -> source == VerificationSource.DATABASE)) {
      throw new IllegalArgumentException("verifiedBy database alone cannot verify a file");
    }
    if ((data.verificationStatus() == VerificationStatus.CONFLICT) != (data.defaultDatasetId() == null)) {
      throw new IllegalArgumentException("default must be null only for conflict files");
    }
    if (data.type() == CatalogDriverType.PASSIVE_RADIATOR && data.nominalImpedance() != null) {
      throw new IllegalArgumentException("Passive radiator cannot have nominalImpedance");
    }
    for (var dataset : data.datasets()) {
      if (verified && dataset.kind() == DatasetKind.DATABASE) {
        throw new IllegalArgumentException("Dataset " + dataset.id() + ": verified file cannot have kind database");
      }
      if (data.type() == CatalogDriverType.PASSIVE_RADIATOR) {
        if (dataset.voiceCoils() != null) {
          throw new IllegalArgumentException("Dataset " + dataset.id() + ": passive radiator cannot have voiceCoils");
        }
        var names = new LinkedHashSet<>(dataset.parameters().keySet());
        names.addAll(dataset.calculatedInSource());
        for (var name : names) {
          if (!RADIATOR_PARAMETERS.contains(name)) {
            throw new IllegalArgumentException("Dataset " + dataset.id()
                + ": passive radiator cannot have parameter " + name.token());
          }
        }
      }
    }
  }

  private DriverCatalogData.Dataset dataset(Map<String, Object> input) {
    var id = requiredText(input.get("id"), "dataset.id");
    try {
      var parameters = new LinkedHashMap<CatalogParameter, DriverCatalogData.SourceQuantity>();
      object(input.get("parameters"), "parameters").forEach((key, value) -> {
        var parameter = CatalogToken.read(CatalogParameter.class, key, "parameter name");
        var quantity = quantityOrNull(value, key);
        if (quantity == null) {
          throw new IllegalArgumentException("Parameter " + key + " cannot be null; omit it instead");
        }
        parameter.validateUnit(quantity.unit());
        parameters.put(parameter, quantity);
      });
      DriverCatalogData.VoiceCoils coils = null;
      if (input.get("voiceCoils") != null) {
        var coilData = object(input.get("voiceCoils"), "voiceCoils");
        if (!(coilData.get("count") instanceof Integer count)) {
          throw new IllegalArgumentException("voiceCoils.count must be an integer");
        }
        coils = new DriverCatalogData.VoiceCoils(count,
            CatalogToken.optional(CoilWiring.class, coilData.get("wiring"), "voiceCoils.wiring"),
            remainder(coilData, "count", "wiring"));
      }
      return new DriverCatalogData.Dataset(id,
          CatalogToken.read(DatasetKind.class, input.get("kind"), "dataset.kind"),
          Origin.fromFields(object(input.get("origin"), "origin")), parameters, coils,
          tokens(CatalogParameter.class, input.get("calculatedInSource"), "calculatedInSource"),
          optionalObject(input.get("extra"), "extra"), optionalText(input.get("note"), "note"),
          remainder(input, "id", "kind", "origin", "parameters", "voiceCoils",
              "calculatedInSource", "extra", "note"));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Dataset " + id + ": " + e.getMessage(), e);
    }
  }

  private DriverCatalogData.ProductCode productCode(Map<String, Object> input) {
    return new DriverCatalogData.ProductCode(
        CatalogToken.read(ProductCodeType.class, input.get("type"), "productCodes.type"),
        requiredText(input.get("value"), "productCode.value"),
        optionalText(input.get("url"), "productCode.url"),
        optionalText(input.get("retrieved"), "productCode.retrieved"),
        remainder(input, "type", "value", "url", "retrieved"));
  }

  private DriverCatalogData.SourceQuantity quantityOrNull(Object value, String field) {
    if (value == null) {
      return null;
    }
    var input = object(value, field);
    try {
      return new DriverCatalogData.SourceQuantity(requiredText(input.get("value"), field + ".value"),
          CatalogToken.optional(CatalogUnit.class, input.get("unit"), field + ".unit"),
          remainder(input, "value", "unit"));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(field + ": " + e.getMessage(), e);
    }
  }

  private static void envelope(Map<String, Object> document, String format) {
    if (!format.equals(document.get("format")) || !Integer.valueOf(1).equals(document.get("version"))) {
      throw new IllegalArgumentException("Unsupported " + format + " envelope: "
          + document.get("format") + " version " + document.get("version"));
    }
  }

  private static VerificationStatus status(String value) {
    var status = CatalogToken.read(VerificationStatus.class, value, "status");
    if (status == VerificationStatus.UNKNOWN) {
      throw new IllegalArgumentException("Invalid master data status: " + value);
    }
    return status;
  }

  private static <E extends Enum<E> & CatalogToken> List<E> tokens(
      Class<E> type, Object value, String field) {
    return list(value, field).stream().map(item -> CatalogToken.read(type, item, field)).toList();
  }

  private static Map<String, Object> object(Object value, String name) {
    if (!(value instanceof Map<?, ?> map)) {
      throw new IllegalArgumentException(name + " must be an object");
    }
    var result = new LinkedHashMap<String, Object>();
    map.forEach((key, item) -> {
      if (!(key instanceof String string)) {
        throw new IllegalArgumentException(name + " has a non-string key");
      }
      result.put(string, item);
    });
    return result;
  }

  private static Map<String, Object> optionalObject(Object value, String name) {
    return value == null ? Map.of() : object(value, name);
  }

  private static List<?> list(Object value, String name) {
    if (value == null) {
      return List.of();
    }
    if (!(value instanceof List<?> list)) {
      throw new IllegalArgumentException(name + " must be an array");
    }
    return list;
  }

  private static List<Map<String, Object>> objects(Object value, String name) {
    return list(value, name).stream().map(item -> object(item, name)).toList();
  }

  private static List<String> strings(Object value, String name) {
    return list(value, name).stream().map(item -> requiredText(item, name)).toList();
  }

  private static String optionalText(Object value, String name) {
    return value == null ? null : requiredText(value, name);
  }

  private static String requiredText(Object value, String name) {
    if (!(value instanceof String text) || text.isBlank()) {
      throw new IllegalArgumentException(name + " must be non-blank text");
    }
    return text;
  }

  private static Map<String, Object> remainder(Map<String, Object> value, String... known) {
    var result = new LinkedHashMap<>(value);
    for (String key : known) {
      result.remove(key);
    }
    return result;
  }

  private static IOException invalid(Path file, RuntimeException cause) {
    return new IOException("Invalid master driver data in " + file + ": " + cause.getMessage(), cause);
  }
}
