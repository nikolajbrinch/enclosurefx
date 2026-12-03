package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;

import java.math.BigDecimal;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class SealedCombinedQbTest {
  private static final String TOLERANCE = "1E-15";

  @Test
  void combinedQbUsesEquivalentSealedConductanceAndSystemQ() {
    var source = TestDrivers.eighteenSound10NW650Supplied();
    var loss = new EnclosureLosses(supplied(QFactor.of("80")), supplied(QFactor.of("10")))
        .withQb(supplied(QFactor.of("7")))
        .withMode(EnclosureLossMode.COMBINED);
    var resolver = new EffectiveSealedEnclosureValuesResolver<BigDecimal>(
        new ThieleSmallResolver(), EVALUATOR);

    var actual = resolver.resolve(source.parameters(), Volume.litres("30"),
        loss.effectiveQa(), loss.effectiveQl()).orElseThrow();
    var reference = resolver.resolve(source.parameters(), Volume.litres("30"),
        missing(), supplied(QFactor.of("7"))).orElseThrow();

    assertBigDecimalCloseTo(reference.boxLeakageConductance(), actual.boxLeakageConductance(), TOLERANCE);
    assertBigDecimalCloseTo(reference.boxAbsorptionResistance(), actual.boxAbsorptionResistance(), TOLERANCE);
    assertBigDecimalCloseTo(reference.qtc(), actual.qtc(), TOLERANCE);
    assertBigDecimalCloseTo(reference.systemResonance(), actual.systemResonance(), TOLERANCE);
  }
}
