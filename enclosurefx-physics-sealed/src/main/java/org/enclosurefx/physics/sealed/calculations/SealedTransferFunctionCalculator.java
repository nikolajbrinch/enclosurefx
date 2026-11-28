package org.enclosurefx.physics.sealed.calculations;

import java.util.ArrayList;
import java.util.List;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.physics.calculations.FilterChainTransferFunctionCalculator;
import org.enclosurefx.physics.math.ComplexMath;

import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.FrequencySweep;
import org.enclosurefx.physics.calculations.FrequencySweepCalculator;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.SealedTransferFunctionPoint;
import org.enclosurefx.physics.sealed.SealedTransferFunctionResponse;

public final class SealedTransferFunctionCalculator<T> {

  private final FrequencySweepCalculator<T> sweepCalculator;
  private final ValueEvaluator<T> evaluator;
  private final FilterChainTransferFunctionCalculator<T> filterCalculator;
  private final ComplexMath<T> complexMath;

  public SealedTransferFunctionCalculator(
      FrequencySweepCalculator<T> sweepCalculator,
      ValueEvaluator<T> evaluator) {

    this.sweepCalculator = sweepCalculator;
    this.evaluator = evaluator;
    this.filterCalculator = new FilterChainTransferFunctionCalculator<>(evaluator);
    this.complexMath = new ComplexMath<>(evaluator);
  }

  public SealedTransferFunctionResponse calculate(
      EffectiveSealedEnclosureValues<T> values,
      FrequencySweep sweep) {

    return calculate(values, List.of(), sweep);
  }

  public SealedTransferFunctionResponse calculate(
      EffectiveSealedEnclosureValues<T> values, List<Filter> filters, FrequencySweep sweep) {

    var driver = values.driver();

    var twoPi =
        evaluator.apply(FormulaConstants.TWO_PI);

    var fs = driver.fs();
    var qts = driver.qts();
    var mass = driver.mms();
    var driverCompliance = driver.cms();

    var boxCompliance = values.boxCompliance();
    var absorptionResistance = values.boxAbsorptionResistance();
    var leakageConductance = values.boxLeakageConductance();

    var driverResistance =
        evaluator.divide(
            evaluator.multiply(
                evaluator.multiply(
                    twoPi,
                    fs
                ),
                mass
            ),
            qts
        );

    var frequencies = sweepCalculator.calculate(sweep);

    var points =
        new ArrayList<SealedTransferFunctionPoint>(
            frequencies.size()
        );

    for (var frequency : frequencies) {
      var frequencyHz =
          evaluator.apply(
              frequency.hertz()
          );

      var omega =
          evaluator.multiply(
              twoPi,
              frequencyHz
          );

      // Cb and Rab in series, with independent leakage Gl in parallel.
      // Zc = Rab - j/(omega*Cb), Yb = Gl + 1/Zc, Zb = 1/Yb.
      var boxComplianceReactance = evaluator.divide(evaluator.one(), evaluator.multiply(omega, boxCompliance));
      var complianceImpedanceMagnitudeSquared = evaluator.add(
          evaluator.square(absorptionResistance), evaluator.square(boxComplianceReactance));
      var boxAdmittanceReal = evaluator.add(leakageConductance,
          evaluator.divide(absorptionResistance, complianceImpedanceMagnitudeSquared));
      var boxAdmittanceImaginary = evaluator.divide(boxComplianceReactance, complianceImpedanceMagnitudeSquared);
      var boxAdmittanceMagnitudeSquared = evaluator.add(
          evaluator.square(boxAdmittanceReal), evaluator.square(boxAdmittanceImaginary));
      var boxImpedanceReal = evaluator.divide(boxAdmittanceReal, boxAdmittanceMagnitudeSquared);
      var boxImpedanceImaginary = evaluator.negate(
          evaluator.divide(boxAdmittanceImaginary, boxAdmittanceMagnitudeSquared));

      /*
       * Mechanical impedance:
       *
       * Zm =
       *   Rdriver
       *   + Zbox
       *   + j(w*Mms - 1/(w*Cms))
       */
      var mechanicalReal =
          evaluator.add(
              driverResistance,
              boxImpedanceReal
          );

      var complianceReactance =
          evaluator.divide(
              evaluator.one(),
              evaluator.multiply(
                  omega,
                  driverCompliance
              )
          );

      var mechanicalImaginary =
          evaluator.add(
              evaluator.subtract(
                  evaluator.multiply(
                      omega,
                      mass
                  ),
                  complianceReactance
              ),
              boxImpedanceImaginary
          );

      var mechanicalMagnitudeSquared =
          evaluator.add(
              evaluator.square(mechanicalReal),
              evaluator.square(mechanicalImaginary)
          );

      /*
       * Numerator = j*w*Mms
       */
      var numeratorImaginary =
          evaluator.multiply(
              omega,
              mass
          );

      /*
       * (j*N) / (R + jX)
       *
       * = (N*X + j*N*R) / (R² + X²)
       */
      var responseReal =
          evaluator.divide(
              evaluator.multiply(
                  numeratorImaginary,
                  mechanicalImaginary
              ),
              mechanicalMagnitudeSquared
          );

      var responseImaginary =
          evaluator.divide(
              evaluator.multiply(
                  numeratorImaginary,
                  mechanicalReal
              ),
              mechanicalMagnitudeSquared
          );

      var enclosureTransfer = new ComplexValue(evaluator.toValue(responseReal), evaluator.toValue(responseImaginary));
      var filterTransfer = filterCalculator.calculate(filters, frequency);
      var systemTransfer = complexMath.multiply(
          complexMath.fromValue(enclosureTransfer), complexMath.fromValue(filterTransfer));
      points.add(new SealedTransferFunctionPoint(frequency, complexMath.toValue(systemTransfer)));
    }

    return new SealedTransferFunctionResponse(points);
  }
}
