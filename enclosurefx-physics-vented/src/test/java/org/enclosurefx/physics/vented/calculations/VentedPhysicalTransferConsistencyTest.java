package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

/** Regression: inductance attenuation must affect the physical vented response. */
class VentedPhysicalTransferConsistencyTest {

  @Test
  void nonzeroLeAttenuatesUpperMidrangeRelativeToIdealInductorFreeDriver() {
    var source = TestDrivers.eighteenSound10NW650Supplied();
    var withLe = new EffectiveDriver(source.parameters(), source.limits(), source.characteristics());
    var withoutLe = new EffectiveDriver(source.parameters().withLe(missing()),
        source.limits(), source.characteristics());
    var resolver = new EffectiveVentedEnclosureValuesResolver<>(
        new ThieleSmallResolver(), EVALUATOR);
    var actual = resolver.resolve(withLe, Volume.litres("30"), Frequency.hertz("60"),
        Area.squareCentimetres("114"), supplied(QFactor.of("70")),
        supplied(QFactor.of("7")), supplied(QFactor.of("60"))).orElseThrow();
    var ideal = resolver.resolve(withoutLe, Volume.litres("30"), Frequency.hertz("60"),
        Area.squareCentimetres("114"), supplied(QFactor.of("70")),
        supplied(QFactor.of("7")), supplied(QFactor.of("60"))).orElseThrow();

    var calculator = new VentedPhysicalTransferFunctionCalculator<>(
        new VentedDriverSmallSignalCalculator<>(EVALUATOR),
        new FrequencySweepCalculator<>(EVALUATOR), EVALUATOR);
    var frequency = Frequency.hertz("2000");
    var sweep = new FrequencySweep(frequency, frequency, 1);
    var actualTransfer = calculator.calculate(actual, sweep).points().getFirst().value();
    var idealTransfer = calculator.calculate(ideal, sweep).points().getFirst().value();

    var withInductance = Math.hypot(
        EVALUATOR.toDouble(actualTransfer.real()), EVALUATOR.toDouble(actualTransfer.imaginary()));
    var withoutInductance = Math.hypot(
        EVALUATOR.toDouble(idealTransfer.real()), EVALUATOR.toDouble(idealTransfer.imaginary()));
    assertTrue(withInductance < withoutInductance,
        "Le must reduce the high-frequency response when other parameters are identical");
  }
}
