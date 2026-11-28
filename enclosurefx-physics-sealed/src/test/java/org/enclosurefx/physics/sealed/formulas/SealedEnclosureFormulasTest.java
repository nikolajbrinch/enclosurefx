package org.enclosurefx.physics.sealed.formulas;

import static org.enclosurefx.test.TestMath.assertBigDecimalCloseTo;
import static org.enclosurefx.test.TestMath.evaluate;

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
}
