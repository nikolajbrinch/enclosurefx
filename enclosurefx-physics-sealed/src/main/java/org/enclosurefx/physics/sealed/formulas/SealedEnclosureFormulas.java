package org.enclosurefx.physics.sealed.formulas;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.physics.formulas.FormulaConstants;

public final class SealedEnclosureFormulas {

  private SealedEnclosureFormulas() {
  }

  public static QFactor alpha(Volume vas, Volume enclosureVolume) {
    return new QFactor(vas.cubicMetres().divide(enclosureVolume.cubicMetres()));
  }

  public static QFactor qtc(QFactor qts, Volume vas, Volume enclosureVolume) {
    var alpha = vas.cubicMetres().divide(enclosureVolume.cubicMetres());

    return new QFactor(qts.value().multiply(alpha.add(1).sqrt()));
  }

  public static Frequency fc(Frequency fs, Volume vas, Volume enclosureVolume) {
    var alpha = vas.cubicMetres().divide(enclosureVolume.cubicMetres());

    return new Frequency(fs.hertz().multiply(alpha.add(1).sqrt()));
  }

  /**
   * Resonance of a mass/compliance system.
   * <p>
   * f0 = 1 / (2*pi*sqrt(M*C))
   */
  public static Frequency resonanceFrequency(Mass mass, Compliance compliance) {
    return new Frequency(FormulaConstants.TWO_PI.multiply(mass.kilograms().multiply(compliance.metresPerNewton()).sqrt()).reciprocal());
  }

  /**
   * Equivalent mechanical resistance for a parallel compliance loss represented by Q.
   * <p>
   * Q = omega0 * C * R
   * <p>
   * R = Q / (omega0 * C)
   */
  public static MechanicalResistance lossResistance(QFactor q, Frequency referenceFrequency, Compliance compliance) {
    return new MechanicalResistance(
        q.value().divide(FormulaConstants.TWO_PI.multiply(referenceFrequency.hertz()).multiply(compliance.metresPerNewton())));
  }

  /*
   * Simple analytical approximation.
   *
   * Useful as a convenience formula, but it should not
   * drive the high-fidelity small-signal model.
   */
  public static QFactor effectiveQtc(QFactor qts, Volume vas, Volume enclosureVolume, ParameterValue<QFactor> qa,
      ParameterValue<QFactor> ql) {
    var qtc = qtc(qts, vas, enclosureVolume);

    return effectiveQtc(qtc, qa, ql);
  }

  public static QFactor effectiveQtc(QFactor qtc, ParameterValue<QFactor> qa, ParameterValue<QFactor> ql) {
    Value inverseQ = qtc.value().reciprocal();

    if (qa.optional().isPresent()) {
      inverseQ = inverseQ.add(qa.optional().orElseThrow().value().reciprocal());
    }

    if (ql.optional().isPresent()) {
      inverseQ = inverseQ.add(ql.optional().orElseThrow().value().reciprocal());
    }

    return new QFactor(inverseQ.reciprocal());
  }
}
