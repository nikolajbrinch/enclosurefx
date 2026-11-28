package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.math.ComplexMath;
import org.enclosurefx.physics.vented.VentedEnclosureNetworkState;

public final class VentedEnclosureNetworkCalculator<T> {

  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public VentedEnclosureNetworkCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public VentedEnclosureNetworkState<T> calculate(T omega, T boxCompliance, T ventMass, T absorptionResistance, T leakageConductance,
      T ventResistance) {

    /*
     * Port:
     *
     * Zv = Rap + j*w*Mv
     */
    var ventImpedance = complex(ventResistance, evaluator.multiply(omega, ventMass));

    /*
     * Compliance + absorption:
     *
     * Zc = Rab - j/(w*Cb)
     */
    var complianceImpedance = complex(absorptionResistance,
        evaluator.negate(evaluator.divide(evaluator.one(), evaluator.multiply(omega, boxCompliance))));

    /*
     * Parallel enclosure network:
     *
     * Ybox = Gl + 1/Zc + 1/Zv
     */
    var boxAdmittance = complexMath.add(complexMath.fromReal(leakageConductance),
        complexMath.add(complexMath.reciprocal(complianceImpedance), complexMath.reciprocal(ventImpedance)));

    /*
     * Zbox = 1/Ybox
     */
    var boxImpedance = complexMath.reciprocal(boxAdmittance);

    return new VentedEnclosureNetworkState<>(ventImpedance, boxImpedance);
  }
}
