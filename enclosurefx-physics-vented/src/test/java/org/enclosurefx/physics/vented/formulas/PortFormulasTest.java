package org.enclosurefx.physics.vented.formulas;

import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;
import static org.enclosurefx.test.math.TestMath.evaluate;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Velocity;
import org.enclosurefx.domain.quantity.Volume;
import org.junit.jupiter.api.Test;

class PortFormulasTest {

  @Test
  void bAndC10NW64FlangedPortMatchesPublishedPhysicalLength() {
    // B&C 10NW64: 26 L, 59 Hz, 69 cm2 port, 14.8 cm published.
    // Two flush ends contribute 0.42441 * D each.
    var length = PortFormulas.requiredPhysicalLength(
        Volume.litres("26"),
        Area.squareCentimetres("69"),
        org.enclosurefx.domain.quantity.Frequency.hertz("59"),
        Velocity.metresPerSecond("343"),
        EndCorrectionCoefficient.of("0.84882"));
    assertBigDecimalCloseTo("0.148", evaluate(length.metres()), "0.0005");
  }

  @Test
  void endCorrectionUsesEquivalentDiameterRatherThanSquareRootOfArea() {
    var area = Area.squareCentimetres("69");
    var correction = PortFormulas.effectiveLength(
        Length.millimetres("0"), area, EndCorrectionCoefficient.of("1"));
    // Diameter of an equal-area circle: 2 * sqrt(0.0069 / pi).
    var expected = new java.math.BigDecimal("0.09373021315815206");
    assertBigDecimalCloseTo(expected, evaluate(correction.metres()), "0.000000000000001");
  }

  @Test
  void calculatesEffectiveLength() {
    var area = Area.rectangle(
        Length.millimetres("286"),
        Length.millimetres("40")
    );

    var result = PortFormulas.effectiveLength(
        Length.millimetres("200"),
        area,
        EndCorrectionCoefficient.of("0.732")
    );

    assertTrue(
        evaluate(result.metres()).signum() > 0
    );
  }

  @Test
  void physicalAndEffectiveLengthRoundTrip() {
    var area = Area.rectangle(
        Length.millimetres("286"),
        Length.millimetres("40")
    );

    var physical = Length.millimetres("200");
    var correction = EndCorrectionCoefficient.of("0.732");

    var effective = PortFormulas.effectiveLength(
        physical,
        area,
        correction
    );

    var recovered = PortFormulas.physicalLength(
        effective,
        area,
        correction
    );

    assertBigDecimalCloseTo(
        evaluate(physical.metres()),
        evaluate(recovered.metres()),
        "0.000000000000000001"
    );
  }

  @Test
  void tuningAndRequiredEffectiveLengthRoundTrip() {
    var volume = Volume.litres("30");

    var area = Area.rectangle(
        Length.millimetres("286"),
        Length.millimetres("40")
    );

    var effectiveLength =
        Length.millimetres("250");

    var speedOfSound =
        Velocity.metresPerSecond("343");

    var tuning = PortFormulas.tuningFrequency(
        volume,
        area,
        effectiveLength,
        speedOfSound
    );

    var recoveredLength =
        PortFormulas.requiredEffectiveLength(
            volume,
            area,
            tuning,
            speedOfSound
        );

    assertBigDecimalCloseTo(
        evaluate(effectiveLength.metres()),
        evaluate(recoveredLength.metres()),
        "0.000000000000000001"
    );
  }
}
