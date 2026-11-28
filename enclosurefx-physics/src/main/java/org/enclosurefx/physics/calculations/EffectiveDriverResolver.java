package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.driver.DriverLimits;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.ParallelDrivers;
import org.enclosurefx.domain.loudspeaker.SeriesDrivers;
import org.enclosurefx.domain.loudspeaker.SingleDriver;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Values;
import org.enclosurefx.physics.EffectiveDriver;

public final class EffectiveDriverResolver {

  private final DriverCharacteristicsResolver characteristicsResolver;

  public EffectiveDriverResolver(DriverCharacteristicsResolver characteristicsResolver) {
    this.characteristicsResolver = characteristicsResolver;
  }

  public EffectiveDriver resolve(DriverSelection selection, DriverConfiguration configuration) {
    var effective = resolve(from(selection), configuration);

    return new EffectiveDriver(effective.parameters(), effective.limits(), characteristicsResolver.resolve(effective.parameters()));
  }

  private EffectiveDriver from(DriverSelection selection) {
    var driver = selection.driver();

    return new EffectiveDriver(driver.parameters(), driver.limits(), driver.characteristics());
  }

  private EffectiveDriver resolve(EffectiveDriver driver, DriverConfiguration configuration) {
    return switch (configuration) {
      case SingleDriver ignored -> driver;

      case SeriesDrivers series -> series(resolve(driver, series.configuration()), series.count());

      case ParallelDrivers parallel -> parallel(resolve(driver, parallel.configuration()), parallel.count());
    };
  }

  private EffectiveDriver series(EffectiveDriver driver, int count) {
    var p = driver.parameters();
    var c = Values.of(count);

    var parameters = new ThieleSmallParameters(p.fs(), p.qes(), p.qms(), p.qts(), p.vas().map(v -> new Volume(c.multiply(v.cubicMetres()))),
        p.re().map(v -> new Resistance(c.multiply(v.ohms()))), p.le().map(v -> new Inductance(c.multiply(v.henries()))),
        p.sd().map(v -> new Area(c.multiply(v.squareMetres()))), p.mms().map(v -> new Mass(c.multiply(v.kilograms()))),
        p.cms().map(v -> new Compliance(v.metresPerNewton().divide(c))), p.bl().map(v -> new ForceFactor(c.multiply(v.teslaMetres()))),
        p.rms().map(v -> new MechanicalResistance(c.multiply(v.newtonSecondsPerMetre()))));

    return new EffectiveDriver(parameters, scaleLimits(driver.limits(), count), driver.characteristics());
  }

  private EffectiveDriver parallel(EffectiveDriver driver, int count) {
    var p = driver.parameters();
    var c = Values.of(count);

    var parameters = new ThieleSmallParameters(p.fs(), p.qes(), p.qms(), p.qts(), p.vas().map(v -> new Volume(c.multiply(v.cubicMetres()))),
        p.re().map(v -> new Resistance(v.ohms().divide(c))), p.le().map(v -> new Inductance(v.henries().divide(c))),
        p.sd().map(v -> new Area(c.multiply(v.squareMetres()))), p.mms().map(v -> new Mass(c.multiply(v.kilograms()))),
        p.cms().map(v -> new Compliance(v.metresPerNewton().divide(c))), p.bl(),
        p.rms().map(v -> new MechanicalResistance(c.multiply(v.newtonSecondsPerMetre()))));

    return new EffectiveDriver(parameters, scaleLimits(driver.limits(), count), driver.characteristics());
  }

  private DriverLimits scaleLimits(DriverLimits limits, int count) {
    var c = Values.of(count);

    return new DriverLimits(limits.xmax(), limits.aesPower().map(v -> new Power(c.multiply(v.watts()))),
        limits.programPower().map(v -> new Power(c.multiply(v.watts()))));
  }
}
