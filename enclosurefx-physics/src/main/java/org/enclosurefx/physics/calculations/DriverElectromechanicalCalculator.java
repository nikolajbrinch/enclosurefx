package org.enclosurefx.physics.calculations;

import static org.enclosurefx.physics.math.Complex.complex;

import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.DriverElectromechanicalState;
import org.enclosurefx.physics.math.Complex;
import org.enclosurefx.physics.math.ComplexMath;

public final class DriverElectromechanicalCalculator<T> {

  private final ValueEvaluator<T> evaluator;
  private final ComplexMath<T> complexMath;

  public DriverElectromechanicalCalculator(ValueEvaluator<T> evaluator) {
    this.evaluator = evaluator;
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public DriverElectromechanicalState<T> calculate(T omega, T re, T le, T mms, T cms, T rms, T bl, Complex<T> boxImpedance,
      Complex<T> voltage) {

    /*
     * Mechanical impedance:
     *
     * Zm =
     *   Rms
     *   + Zbox
     *   + j(w*Mms - 1/(w*Cms))
     */
    var suspensionReactance = evaluator.divide(evaluator.one(), evaluator.multiply(omega, cms));

    var mechanicalImpedance = complexMath.add(complex(rms, evaluator.subtract(evaluator.multiply(omega, mms), suspensionReactance)),
        boxImpedance);

    /*
     * Motional impedance:
     *
     * Zmot = Bl^2 / Zm
     */
    var motionalImpedance = complexMath.scale(complexMath.reciprocal(mechanicalImpedance), evaluator.square(bl));

    /*
     * Electrical impedance:
     *
     * Ze =
     *   Re
     *   + j*w*Le
     *   + Zmot
     */
    var electricalImpedance = complexMath.add(complex(re, evaluator.multiply(omega, le)), motionalImpedance);

    /*
     * Current:
     *
     * I = V / Ze
     */
    var current = complexMath.divide(voltage, electricalImpedance);

    /*
     * Motor force:
     *
     * F = Bl * I
     */
    var force = complexMath.scale(current, bl);

    /*
     * Driver velocity:
     *
     * vd = F / Zm
     */
    var driverVelocity = complexMath.divide(force, mechanicalImpedance);

    return new DriverElectromechanicalState<>(mechanicalImpedance, electricalImpedance, current, driverVelocity);
  }
}
