package org.enclosurefx.physics.vented.formulas;

import org.enclosurefx.math.Value;

public final class VentedLossFormulas {

  private VentedLossFormulas() {
  }

  public static Value absorptionResistance(Value omegaB, Value boxCompliance, Value qa) {
    return omegaB.multiply(boxCompliance).multiply(qa).reciprocal();
  }

  public static Value leakageConductance(Value omegaB, Value boxCompliance, Value ql) {
    return omegaB.multiply(boxCompliance).divide(ql);
  }

  public static Value portResistance(Value omegaB, Value ventMass, Value qp) {
    return omegaB.multiply(ventMass).divide(qp);
  }

}
