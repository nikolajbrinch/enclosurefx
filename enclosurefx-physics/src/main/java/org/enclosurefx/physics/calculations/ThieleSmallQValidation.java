package org.enclosurefx.physics.calculations;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.function.BigDecimalEvaluator;

/** Domain consistency checks shared by resolution, simulation and diagnostics. */
public final class ThieleSmallQValidation {

  private static final BigDecimalEvaluator EVALUATOR = new BigDecimalEvaluator(DecimalMath.MC);

  private ThieleSmallQValidation() {
  }

  /**
   * With Qes missing, a finite positive Qes can only be derived when Qts is strictly less than Qms.
   */
  public static boolean cannotDeriveQes(ThieleSmallParameters parameters) {
    if (parameters.qes().optional().isPresent()) {
      return false;
    }
    var qts = parameters.qts().optional();
    var qms = parameters.qms().optional();
    return qts.isPresent() && qms.isPresent()
        && EVALUATOR.apply(qts.orElseThrow().value())
            .compareTo(EVALUATOR.apply(qms.orElseThrow().value())) >= 0;
  }
}
