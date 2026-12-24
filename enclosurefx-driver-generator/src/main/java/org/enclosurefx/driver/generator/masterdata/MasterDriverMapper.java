package org.enclosurefx.driver.generator.masterdata;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import org.enclosurefx.driver.catalog.domain.DriverCatalogData.SourceQuantity;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.*;

/** Projects only the selected source dataset onto the physical driver model. */
public final class MasterDriverMapper {
  private static final Set<String> ZERO_MEANS_MISSING = Set.of("re", "le", "sd", "mms", "cms", "bl", "rms");

  public DriverCatalogEntry toEntry(MasterCatalogReader.MasterDriver master) {
    var data = master.catalogData();
    var dataset = data.datasets().stream()
        .filter(candidate -> candidate.id().equals(data.defaultDatasetId()))
        .findFirst().orElseThrow(() -> new IllegalArgumentException(
            "Missing selected dataset for " + master.relativePath()));
    var parameters = dataset.parameters();
    try {
      var driver = new LoudspeakerDriver(master.manufacturer(), master.model(), true,
          missing(), parameter("nominalImpedance", data.nominalImpedance(), NominalImpedance::ohms),
          new ThieleSmallParameters(
              parameter(parameters, "fs", Frequency::hertz),
              parameter(parameters, "qes", QFactor::of),
              parameter(parameters, "qms", QFactor::of),
              parameter(parameters, "qts", QFactor::of),
              parameter(parameters, "vas", Volume::cubicMetres),
              parameter(parameters, "re", Resistance::ohms),
              parameter(parameters, "le", Inductance::henries),
              parameter(parameters, "sd", Area::squareMetres),
              parameter(parameters, "mms", Mass::kilograms),
              parameter(parameters, "cms", Compliance::metresPerNewton),
              parameter(parameters, "bl", ForceFactor::teslaMetres),
              parameter(parameters, "rms", MechanicalResistance::newtonSecondsPerMetre)),
          // Pe follows the existing import mapping. Its source value remains in catalogData.
          new DriverLimits(parameter(parameters, "xmax", Length::metres),
              parameter(parameters, "pe", Power::watts), missing()),
          new DriverCharacteristics(missing(), missing(), missing()));
      // Stable within an offline candidate, not an assignment of existing DB IDs.
      var key = "master-driver:v1:" + master.relativePath().toString().replace('\\', '/');
      var id = new DriverId(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)));
      return new DriverCatalogEntry(id, DriverSource.SYSTEM, driver, data);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Cannot map " + master.relativePath() + " dataset "
          + dataset.id() + ": " + e.getMessage(), e);
    }
  }

  private static <T> ParameterValue<T> parameter(Map<String, SourceQuantity> parameters,
                                                  String name, Function<String, T> factory) {
    return parameter(name, parameters.get(name), factory);
  }

  private static <T> ParameterValue<T> parameter(String name, SourceQuantity quantity,
                                                  Function<String, T> factory) {
    if (quantity == null) {
      return missing();
    }
    var value = new BigDecimal(quantity.value()).multiply(factor(name, quantity.unit()));
    if (value.signum() == 0 && ZERO_MEANS_MISSING.contains(name)) {
      return missing();
    }
    return supplied(factory.apply(value.toPlainString()));
  }

  /** Exact scale factors; an unknown unit is an error, never a guess. */
  private static BigDecimal factor(String field, String unit) {
    var units = switch (field) {
      case "fs" -> Map.of("Hz", "1", "kHz", "1000");
      case "qes", "qms", "qts" -> Map.of("", "1", "1", "1");
      case "re", "nominalImpedance" -> Map.of("ohm", "1", "Ω", "1");
      case "le" -> Map.of("H", "1", "mH", "0.001", "uH", "0.000001", "µH", "0.000001", "μH", "0.000001");
      case "vas" -> Map.of("m3", "1", "m³", "1", "l", "0.001", "L", "0.001", "cm3", "0.000001", "cm³", "0.000001");
      case "sd" -> Map.of("m2", "1", "m²", "1", "cm2", "0.0001", "cm²", "0.0001", "mm2", "0.000001", "mm²", "0.000001");
      case "mms" -> Map.of("kg", "1", "g", "0.001");
      case "cms" -> Map.of("m/N", "1", "mm/N", "0.001", "um/N", "0.000001", "µm/N", "0.000001", "μm/N", "0.000001");
      case "bl" -> Map.of("Tm", "1", "T·m", "1", "N/A", "1");
      case "rms" -> Map.of("kg/s", "1", "N*s/m", "1", "N·s/m", "1", "Ns/m", "1");
      case "xmax" -> Map.of("m", "1", "mm", "0.001", "cm", "0.01", "in", "0.0254");
      case "pe" -> Map.of("W", "1", "kW", "1000");
      default -> throw new IllegalArgumentException("Unsupported physical parameter: " + field);
    };
    String factor = units.get(unit == null ? "" : unit);
    if (factor == null) {
      throw new IllegalArgumentException("Unsupported source unit for " + field + ": " + unit);
    }
    return new BigDecimal(factor);
  }
}
