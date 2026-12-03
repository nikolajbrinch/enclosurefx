package org.enclosurefx.physics.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.junit.jupiter.api.Test;

class DriverCharacteristicsResolverTest {

  private final DriverCharacteristicsResolver resolver = new DriverCharacteristicsResolver();

  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(DecimalMath.MC);

  @Test
  void resolvesCharacteristicsFor10NW650() {
    var parameters = new ThieleSmallParameters(
        supplied(Frequency.hertz("51")),
        supplied(QFactor.of("0.29")),
        supplied(QFactor.of("8.0")),
        supplied(QFactor.of("0.28")),
        supplied(Volume.litres("48")),
        supplied(Resistance.ohms("5.0")),
        supplied(Inductance.millihenries("0.7")),
        supplied(Area.squareCentimetres("346")),
        supplied(Mass.grams("34")),
        missing(),
        supplied(ForceFactor.teslaMetres("14")),
        missing()
    );

    var characteristics = resolver.resolve(parameters);

    assertBigDecimalCloseTo(
        "0.0213",
        evaluator.apply(
            characteristics.referenceEfficiency()
                .optional()
                .orElseThrow()
                .ratio()
        ),
        "0.0002"
    );

    assertBigDecimalCloseTo(
        "95.4",
        evaluator.apply(
            characteristics.sensitivity()
                .optional()
                .orElseThrow()
                .decibels()
        ),
        "0.2"
    );

    assertBigDecimalCloseTo(
        "97.5",
        evaluator.apply(
            characteristics.voltageSensitivity()
                .optional()
                .orElseThrow()
                .decibels()
        ),
        "0.2"
    );
  }

}
