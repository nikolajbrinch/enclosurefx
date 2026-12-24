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
import org.enclosurefx.driver.catalog.domain.DriverCatalogData;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.VerificationStatus;
import tools.jackson.databind.ObjectMapper;

/** Reads the offline masterdata format; no application or workspace I/O. */
public final class MasterCatalogReader {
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
    Path directory = root.resolve("drivers");
    try (var paths = Files.walk(directory)) {
      for (Path file : paths.filter(Files::isRegularFile)
          .filter(path -> path.getFileName().toString().endsWith(".json")).sorted().toList()) {
        MasterDriver driver = readDriver(file, directory.relativize(file));
        var metadata = driver.catalogData();
        total.merge(metadata.verificationStatus(), 1, Integer::sum);
        if (statuses.contains(metadata.verificationStatus()) && metadata.defaultDatasetId() != null) {
          selected.add(driver);
          included.merge(metadata.verificationStatus(), 1, Integer::sum);
        }
      }
    }
    return new Selection(selected, total, included);
  }

  public MasterDriver readDriver(Path file, Path relativePath) throws IOException {
    try {
      var root = readObject(file);
      envelope(root, "enclosurefx-driver");
      var manufacturer = requiredText(root.get("manufacturer"), "manufacturer");
      var model = requiredText(root.get("model"), "model");
      var datasets = objects(root.get("datasets"), "datasets").stream().map(this::dataset).toList();
      var productCodes = objects(root.get("productCodes"), "productCodes").stream()
          .map(this::productCode).toList();
      var data = new DriverCatalogData(
          status(requiredText(root.get("status"), "status")),
          strings(root.get("aliases"), "aliases"), strings(root.get("verifiedBy"), "verifiedBy"),
          productCodes, quantityOrNull(root.get("nominalImpedance"), "nominalImpedance"),
          optionalText(root.get("default"), "default"), datasets,
          objects(root.get("rejected"), "rejected"), optionalText(root.get("note"), "note"),
          remainder(root, "format", "version", "manufacturer", "model", "status", "aliases",
              "verifiedBy", "productCodes", "nominalImpedance", "default", "datasets", "rejected", "note"));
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

  private DriverCatalogData.Dataset dataset(Map<String, Object> input) {
    var parameters = new LinkedHashMap<String, DriverCatalogData.SourceQuantity>();
    object(input.get("parameters"), "parameters").forEach((key, value) ->
        parameters.put(key, quantityOrNull(value, key)));
    if (parameters.containsValue(null)) {
      throw new IllegalArgumentException("Dataset parameter cannot be null; omit it instead");
    }
    DriverCatalogData.VoiceCoils coils = null;
    if (input.get("voiceCoils") != null) {
      var coilData = object(input.get("voiceCoils"), "voiceCoils");
      if (!(coilData.get("count") instanceof Integer count)) {
        throw new IllegalArgumentException("voiceCoils.count must be an integer");
      }
      coils = new DriverCatalogData.VoiceCoils(count, optionalText(coilData.get("wiring"), "wiring"),
          remainder(coilData, "count", "wiring"));
    }
    return new DriverCatalogData.Dataset(
        requiredText(input.get("id"), "dataset.id"), requiredText(input.get("kind"), "dataset.kind"),
        object(input.get("origin"), "origin"), parameters, coils,
        strings(input.get("calculatedInSource"), "calculatedInSource"),
        optionalObject(input.get("extra"), "extra"), optionalText(input.get("note"), "note"),
        remainder(input, "id", "kind", "origin", "parameters", "voiceCoils",
            "calculatedInSource", "extra", "note"));
  }

  private DriverCatalogData.ProductCode productCode(Map<String, Object> input) {
    return new DriverCatalogData.ProductCode(
        requiredText(input.get("type"), "productCode.type"),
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
    return new DriverCatalogData.SourceQuantity(requiredText(input.get("value"), field + ".value"),
        optionalText(input.get("unit"), field + ".unit"), remainder(input, "value", "unit"));
  }

  private static void envelope(Map<String, Object> document, String format) {
    if (!format.equals(document.get("format")) || !Integer.valueOf(1).equals(document.get("version"))) {
      throw new IllegalArgumentException("Unsupported " + format + " envelope: "
          + document.get("format") + " version " + document.get("version"));
    }
  }

  private static VerificationStatus status(String value) {
    return switch (value) {
      case "unreviewed" -> VerificationStatus.UNREVIEWED;
      case "verified" -> VerificationStatus.VERIFIED;
      case "unverified" -> VerificationStatus.UNVERIFIED;
      case "conflict" -> VerificationStatus.CONFLICT;
      default -> throw new IllegalArgumentException("Unsupported verification status: " + value);
    };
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
