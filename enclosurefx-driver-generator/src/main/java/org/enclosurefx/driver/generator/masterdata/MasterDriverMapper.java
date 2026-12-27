package org.enclosurefx.driver.generator.masterdata;

import static org.enclosurefx.driver.catalog.domain.CatalogParameter.*;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import org.enclosurefx.driver.catalog.domain.CatalogDriverType;
import org.enclosurefx.driver.catalog.domain.CatalogParameter;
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
  public DriverCatalogEntry toEntry(MasterCatalogReader.MasterDriver master) {
    var data = master.catalogData();
    if (data.type() != CatalogDriverType.DRIVER) {
      throw new IllegalArgumentException("Cannot yet map " + master.relativePath()
          + ": passive radiators need a separate catalog representation");
    }
    var dataset = data.datasets().stream()
        .filter(candidate -> candidate.id().equals(data.defaultDatasetId()))
        .findFirst().orElseThrow(() -> new IllegalArgumentException(
            "Missing selected dataset for " + master.relativePath()));
    var parameters = dataset.parameters();
    try {
      var driver = new LoudspeakerDriver(master.manufacturer(), master.model(), true,
          missing(), nominalImpedance(data.nominalImpedance()),
          new ThieleSmallParameters(
              parameter(parameters, FS, Frequency::hertz),
              parameter(parameters, QES, QFactor::of),
              parameter(parameters, QMS, QFactor::of),
              parameter(parameters, QTS, QFactor::of),
              parameter(parameters, VAS, Volume::cubicMetres),
              parameter(parameters, RE, Resistance::ohms),
              parameter(parameters, LE, Inductance::henries),
              parameter(parameters, SD, Area::squareMetres),
              parameter(parameters, MMS, Mass::kilograms),
              parameter(parameters, CMS, Compliance::metresPerNewton),
              parameter(parameters, BL, ForceFactor::teslaMetres),
              parameter(parameters, RMS, MechanicalResistance::newtonSecondsPerMetre)),
          // Pe follows the existing import mapping. Its source value remains in catalogData.
          new DriverLimits(parameter(parameters, XMAX, Length::metres),
              parameter(parameters, PE, Power::watts), missing()),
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

  private static <T> ParameterValue<T> parameter(Map<CatalogParameter, SourceQuantity> parameters,
                                                  CatalogParameter parameter, Function<String, T> factory) {
    var quantity = parameters.get(parameter);
    return quantity == null ? missing() : supplied(factory.apply(parameter.toSi(quantity).toPlainString()));
  }

  private static ParameterValue<NominalImpedance> nominalImpedance(SourceQuantity quantity) {
    return quantity == null ? missing()
        : supplied(NominalImpedance.ohms(quantity.siValue().toPlainString()));
  }
}
