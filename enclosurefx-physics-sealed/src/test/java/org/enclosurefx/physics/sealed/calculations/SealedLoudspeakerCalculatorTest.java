package org.enclosurefx.physics.sealed.calculations;

import static org.enclosurefx.domain.loudspeaker.DriverConfigurations.parallel;
import static org.enclosurefx.domain.loudspeaker.DriverConfigurations.series;
import static org.enclosurefx.domain.loudspeaker.DriverConfigurations.single;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;
import static org.enclosurefx.test.math.TestMath.evaluate;

import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverId;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.physics.calculations.DriverCharacteristicsResolver;
import org.enclosurefx.physics.calculations.EffectiveDriverResolver;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class SealedLoudspeakerCalculatorTest {

  private final SealedLoudspeakerCalculator calculator =
      new SealedLoudspeakerCalculator(
          new EffectiveDriverResolver(new DriverCharacteristicsResolver())
      );

  @Test
  void calculatesSingleDriverSealedLoudspeaker() {
    var loudspeaker = new Loudspeaker(
        "10NW650 sealed test",
        new SealedEnclosure(
            supplied(Volume.litres("30")),
            new EnclosureLosses(
                supplied(QFactor.of("70")),
                supplied(QFactor.of("20"))
            )
        ),
        new DriverSelection(
            DriverId.create(),
            TestDrivers.eighteenSound10NW650Supplied()),
        single()

    );

    var result = calculator.calculate(loudspeaker);

    assertBigDecimalCloseTo(
        "82.235029032645206",
        evaluate(result.fc().hertz()),
        "0.000000000000001"
    );

    assertBigDecimalCloseTo(
        "0.4514864339047187",
        evaluate(result.qtc().value()),
        "0.000000000000001"
    );
  }

  @Test
  void calculatesTwoParallelDriversInSealedLoudspeaker() {
    var driver =
        TestDrivers.eighteenSound10NW650Supplied();

    var loudspeaker = new Loudspeaker(
        "Dual 10NW650 parallel",
        new SealedEnclosure(
            supplied(Volume.litres("30")),
            new EnclosureLosses(
                supplied(QFactor.of("70")),
                supplied(QFactor.of("20"))
            )

        ),
        new DriverSelection(DriverId.create(), driver),
        parallel(2)
    );

    var result = calculator.calculate(loudspeaker);

    /*
     * Two identical drivers:
     *
     * Vas = 2 × 48 L = 96 L
     *
     * alpha = 96 / 30 = 3.2
     *
     * Fc  = 51 × sqrt(1 + 3.2)
     * Qtc = 0.28 × sqrt(1 + 3.2)
     */

    assertBigDecimalCloseTo(
        "104.518897812787904",
        evaluate(result.fc().hertz()),
        "0.000000000000001"
    );

    assertBigDecimalCloseTo(
        "0.573829242893737509",
        evaluate(result.qtc().value()),
        "0.000000000000000001"
    );
  }

  @Test
  void calculatesFourDriversAsTwoParallelPairsInSeries() {
    var driver =
        TestDrivers.eighteenSound10NW650Supplied();

    var loudspeaker = new Loudspeaker(
        "Four 10NW650 2P2S",
        new SealedEnclosure(
            supplied(Volume.litres("30")),
            new EnclosureLosses(
                supplied(QFactor.of("70")),
                supplied(QFactor.of("20"))
            )),
        new DriverSelection(DriverId.create(), driver),
        series(2, parallel(2))
    );

    var result = calculator.calculate(loudspeaker);

    /*
     * Four identical drivers:
     *
     * Vas = 4 × 48 L = 192 L
     *
     * alpha = 192 / 30 = 6.4
     *
     * sqrt(1 + alpha) = sqrt(7.4)
     *
     * Fc  = 51 × sqrt(7.4)
     *     = 138.734999189...
     *
     * Qtc = 0.28 × sqrt(7.4)
     *     = 0.761682348...
     */

    assertBigDecimalCloseTo(
        "138.734999189101522",
        evaluate(result.fc().hertz()),
        "0.000000000001"
    );

    assertBigDecimalCloseTo(
        "0.761682348489184827",
        evaluate(result.qtc().value()),
        "0.000000000000001"
    );
  }
}
