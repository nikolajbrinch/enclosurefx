package org.enclosurefx.application.tools.importing;

import java.math.BigDecimal;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;

public final class DriverQualityScorer {

  private static final BigDecimal QTS_ONE_PERCENT = new BigDecimal("0.01");

  private static final BigDecimal QTS_THREE_PERCENT = new BigDecimal("0.03");

  private final BigDecimalEvaluator evaluator;

  public DriverQualityScorer(BigDecimalEvaluator evaluator) {
    this.evaluator = evaluator;
  }

  public int score(Driver driver) {
    var score = qtsScore(driver);
    var parameters = driver.parameters();

    if (driver.nominalDiameter().hasValue()) {
      score++;
    }

    if (driver.nominalImpedance().hasValue()) {
      score++;
    }

    if (driver.limits().xmax().hasValue()) {
      score++;
    }

    if (driver.limits().aesPower().hasValue()) {
      score++;
    }

    if (parameters.fs().hasValue()) {
      score++;
    }

    if (parameters.qes().hasValue()) {
      score++;
    }

    if (parameters.qms().hasValue()) {
      score++;
    }

    if (parameters.qts().hasValue()) {
      score++;
    }

    if (parameters.vas().hasValue()) {
      score++;
    }

    if (parameters.re().hasValue()) {
      score++;
    }

    if (parameters.sd().hasValue()) {
      score++;
    }

    if (parameters.mms().hasValue()) {
      score++;
    }

    if (parameters.cms().hasValue()) {
      score++;
    }

    if (parameters.bl().hasValue()) {
      score++;
    }

    if (parameters.rms().hasValue()) {
      score++;
    }

    if (parameters.le().hasValue()) {
      score++;
    }

    return score;
  }

  private int qtsScore(Driver driver) {
    var parameters = driver.parameters();

    if (!parameters.qes().hasValue()
        || !parameters.qms().hasValue()
        || !parameters.qts().hasValue()) {
      return 0;
    }

    var qes = evaluator.apply(parameters.qes().optional().orElseThrow().value());
    var qms = evaluator.apply(parameters.qms().optional().orElseThrow().value());
    var qts = evaluator.apply(parameters.qts().optional().orElseThrow().value());

    var denominator = qes.add(qms);

    if (denominator.signum() == 0) {
      return -5;
    }

    var calculated = qes.multiply(qms).divide(denominator, DecimalMath.MC);

    if (calculated.signum() == 0) {
      return -5;
    }

    var error = qts.subtract(calculated).abs().divide(calculated, DecimalMath.MC);

    if (error.compareTo(QTS_ONE_PERCENT) <= 0) {
      return 5;
    }

    if (error.compareTo(QTS_THREE_PERCENT) <= 0) {
      return 2;
    }

    return -5;
  }
}
