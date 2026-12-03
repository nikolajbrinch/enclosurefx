package org.enclosurefx.physics.sealed.formulas;

import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;
import static org.enclosurefx.test.math.TestMath.evaluate;
import static org.enclosurefx.domain.parameter.Parameters.supplied;

import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.junit.jupiter.api.Test;

class SealedEnclosureFormulasTest {

  @Test
  void calculatesAlpha() {
    var alpha = SealedEnclosureFormulas.alpha(
        Volume.litres("48"),
        Volume.litres("30")
    );

    assertBigDecimalCloseTo(
        "1.6",
        evaluate(alpha.value()),
        "0.000000000000000001"
    );
  }

  @Test
  void calculatesQtc() {
    var qtc = SealedEnclosureFormulas.qtc(
        QFactor.of("0.28"),
        Volume.litres("48"),
        Volume.litres("30")
    );

    assertBigDecimalCloseTo(
        "0.4514864339047187",
        evaluate(qtc.value()),
        "0.000000000000001"
    );
  }

  @Test
  void calculatesFc() {
    var fc = SealedEnclosureFormulas.fc(
        Frequency.hertz("51"),
        Volume.litres("48"),
        Volume.litres("30")
    );

    assertBigDecimalCloseTo(
        "82.235029032645206",
        evaluate(fc.hertz()),
        "0.000000000000001"
    );
  }

  @Test
  void calculatesClosedBoxReferenceDesign() {
    var fs = Frequency.hertz("51");
    var qts = QFactor.of("0.28");
    var vas = Volume.litres("48");
    var enclosureVolume = Volume.litres("30");

    var alpha = SealedEnclosureFormulas.alpha(
        vas,
        enclosureVolume
    );

    var qtc = SealedEnclosureFormulas.qtc(
        qts,
        vas,
        enclosureVolume
    );

    var fc = SealedEnclosureFormulas.fc(
        fs,
        vas,
        enclosureVolume
    );

    assertBigDecimalCloseTo(
        "1.6",
        evaluate(alpha.value()),
        "0.000000000000000001"
    );

    assertBigDecimalCloseTo(
        "0.451486434",
        evaluate(qtc.value()),
        "0.000000001"
    );

    assertBigDecimalCloseTo(
        "82.235029032645206",
        evaluate(fc.hertz()),
        "0.000000000000001"
    );
  }
  @Test
  void sealedEffectiveQtcWeightsLossesByBoxStiffnessFraction() {
    // alpha=2, nominal Qtc=0.25*sqrt(3), Qa=5, Ql=10.
    // 1/Qeff = 1/Qtc + (alpha/(alpha+1))*(1/Qa+1/Ql).
    var qa = supplied(QFactor.of("5"));
    var ql = supplied(QFactor.of("10"));
    var actual = SealedEnclosureFormulas.effectiveQtc(
        QFactor.of("0.25"), Volume.litres("48"), Volume.litres("24"), qa, ql);
    double nominal = 0.25 * Math.sqrt(3.0);
    double expected = 1.0 / (1.0 / nominal + (2.0 / 3.0) * (1.0 / 5.0 + 1.0 / 10.0));
    org.junit.jupiter.api.Assertions.assertEquals(expected,
        evaluate(actual.value()).doubleValue(), 1.0e-12);
  }

}
