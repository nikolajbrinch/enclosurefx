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

  /**
   * Small-loss approximation for the equivalent closed-box Q near resonance.
   *
   * The normalized damping contribution of either enclosure loss is reduced
   * by the box stiffness fraction alpha/(1+alpha). The full network must be
   * used for response and phase: a lossy box is not exactly second-order.
   */
  public static QFactor effectiveQtc(QFactor qts, Volume vas, Volume enclosureVolume,
      ParameterValue<QFactor> qa, ParameterValue<QFactor> ql) {
    var alpha = vas.cubicMetres().divide(enclosureVolume.cubicMetres());
    var nominalQtc = qtc(qts, vas, enclosureVolume).value();
    var boxStiffnessFraction = alpha.divide(alpha.add(1));

    Value inverseQ = nominalQtc.reciprocal();
    if (qa.optional().isPresent()) {
      inverseQ = inverseQ.add(boxStiffnessFraction.divide(qa.optional().orElseThrow().value()));
    }
    if (ql.optional().isPresent()) {
      inverseQ = inverseQ.add(boxStiffnessFraction.divide(ql.optional().orElseThrow().value()));
    }
    return new QFactor(inverseQ.reciprocal());
  }
}
