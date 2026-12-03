package org.enclosurefx.physics.formulas;

import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;
import static org.enclosurefx.test.math.TestMath.evaluate;

import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;
import org.junit.jupiter.api.Test;

class ThieleSmallFormulasTest {

  @Test
  void calculatesQts() {
    var qts = ThieleSmallFormulas.qts(
        QFactor.of("0.29"),
        QFactor.of("8.0")
    );

    assertBigDecimalCloseTo(
        "0.27985524728588661037",
        evaluate(qts.value()),
        "0.00000000000000000001"
    );
  }

  @Test
  void calculatesQes() {
    var qes = ThieleSmallFormulas.qes(
        QFactor.of("0.28"),
        QFactor.of("8.0")
    );

    assertBigDecimalCloseTo(
        "0.29015544041450777202",
        evaluate(qes.value()),
        "0.00000000000000000001"
    );
  }

  @Test
  void calculatesQms() {
    var qms = ThieleSmallFormulas.qms(
        QFactor.of("0.28"),
        QFactor.of("0.29")
    );

    assertBigDecimalCloseTo(
        "8.12",
        evaluate(qms.value()),
        "0.00000000000000000001"
    );
  }

  @Test
  void calculatesCms() {
    var cms = ThieleSmallFormulas.cms(
        Frequency.hertz("51"),
        Mass.grams("34")
    );

    assertBigDecimalCloseTo(
        "0.00028643164292675264",
        evaluate(cms.metresPerNewton()),
        "0.00000000000000000001"
    );
  }

  @Test
  void calculatesMms() {
    var mms = ThieleSmallFormulas.mms(
        Frequency.hertz("51"),
        Compliance.metresPerNewton(
            "0.00028643164292675264"
        )
    );

    assertBigDecimalCloseTo(
        "0.034",
        evaluate(mms.kilograms()),
        "0.000000000000000001"
    );
  }

  @Test
  void calculatesRms() {
    var rms = ThieleSmallFormulas.rms(
        Frequency.hertz("51"),
        Mass.grams("34"),
        QFactor.of("8.0")
    );

    assertBigDecimalCloseTo(
        "1.3618804153311753689",
        evaluate(rms.newtonSecondsPerMetre()),
        "0.0000000000000000001"
    );
  }

  @Test
  void calculatesBl() {
    var bl = ThieleSmallFormulas.bl(
        Frequency.hertz("51"),
        Mass.grams("34"),
        Resistance.ohms("5.0"),
        QFactor.of("0.29")
    );

    assertBigDecimalCloseTo(
        "13.705676726394723407",
        evaluate(bl.teslaMetres()),
        "0.000000000000000001"
    );
  }
}
