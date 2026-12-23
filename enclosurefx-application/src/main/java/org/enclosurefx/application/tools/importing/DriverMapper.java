package org.enclosurefx.application.tools.importing;

import org.enclosurefx.persistence.identity.ManufacturerNormalizer;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import java.util.Objects;
import java.util.function.Function;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.driver.DriverCharacteristics;
import org.enclosurefx.domain.driver.LoudspeakerDriver;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;

public final class DriverMapper {

  private final ManufacturerNormalizer manufacturerNormalizer;

  private final NominalDiameterResolver lengthResolver;

  private final NominalImpedanceResolver nominalImpedanceResolver;

  private final DriverLimitsResolver limitsResolver;

  public DriverMapper(
      ManufacturerNormalizer manufacturerNormalizer,
      NominalDiameterResolver lengthResolver,
      NominalImpedanceResolver nominalImpedanceResolver,
      DriverLimitsResolver limitsResolver) {
    this.manufacturerNormalizer = Objects.requireNonNull(manufacturerNormalizer);
    this.lengthResolver = Objects.requireNonNull(lengthResolver);
    this.nominalImpedanceResolver = Objects.requireNonNull(nominalImpedanceResolver);
    this.limitsResolver = Objects.requireNonNull(limitsResolver);
  }

  public Driver toDomain(DriverRow row) {
    return new LoudspeakerDriver(manufacturerNormalizer.normalize(row.manufacturer()),
        row.model(),
        active(row),
        lengthResolver.resolve(row),
        nominalImpedanceResolver.resolve(row),
        parameters(row),
        limitsResolver.resolve(row),
        characteristics()
    );
  }

  private boolean active(DriverRow row) {
    if (row.status() == null || row.status().isBlank()) {
      return true;
    }

    return "active".equalsIgnoreCase(row.status());
  }

  private ThieleSmallParameters parameters(DriverRow row) {
    return new ThieleSmallParameters(parameter(row.fsHz(), Frequency::hertz),
        parameter(row.qes(), QFactor::of),
        parameter(row.qms(), QFactor::of),
        parameter(row.qts(), QFactor::of),
        parameter(row.vasCubicMetres(), Volume::cubicMetres),
        parameter(row.reOhms(), Resistance::ohms),
        parameter(row.leHenries(), Inductance::henries),
        parameter(row.sdSquareMetres(), Area::squareMetres),
        parameter(row.mmsKilograms(), Mass::kilograms),
        parameter(row.cmsMetresPerNewton(), Compliance::metresPerNewton),
        parameter(row.blTeslaMetres(), ForceFactor::teslaMetres),
        parameter(row.rmsNewtonSecondsPerMetre(), MechanicalResistance::newtonSecondsPerMetre)
    );
  }

  private <T> ParameterValue<T> parameter(String value, Function<String, T> factory) {
    if (value == null) {
      return missing();
    }

    return supplied(factory.apply(value));
  }

  private DriverCharacteristics characteristics() {
    return new DriverCharacteristics(
        missing(),
        missing(),
        missing()
    );
  }
}
