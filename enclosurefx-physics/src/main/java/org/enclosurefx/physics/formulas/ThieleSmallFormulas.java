package org.enclosurefx.physics.formulas;

import static org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI;

import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Resistance;

public final class ThieleSmallFormulas {

  private ThieleSmallFormulas() {
  }

  public static QFactor qts(
      QFactor qes,
      QFactor qms
  ) {
    return new QFactor(
        qes.value()
            .multiply(qms.value())
            .divide(
                qes.value()
                    .add(qms.value())
            )
    );
  }

  public static Compliance cms(
      Frequency fs,
      Mass mms
  ) {
    return new Compliance(
        TWO_PI
            .multiply(fs.hertz())
            .pow(2)
            .multiply(mms.kilograms())
            .reciprocal()
    );
  }

  public static Mass mms(
      Frequency fs,
      Compliance cms
  ) {
    return new Mass(
        TWO_PI
            .multiply(fs.hertz())
            .pow(2)
            .multiply(cms.metresPerNewton())
            .reciprocal()
    );
  }

  public static MechanicalResistance rms(
      Frequency fs,
      Mass mms,
      QFactor qms
  ) {
    return new MechanicalResistance(
        TWO_PI
            .multiply(fs.hertz())
            .multiply(mms.kilograms())
            .divide(qms.value())
    );
  }

  public static ForceFactor bl(
      Frequency fs,
      Mass mms,
      Resistance re,
      QFactor qes
  ) {
    return new ForceFactor(
        TWO_PI
            .multiply(fs.hertz())
            .multiply(mms.kilograms())
            .multiply(re.ohms())
            .divide(qes.value())
            .sqrt()
    );
  }

  public static QFactor qes(
      QFactor qts,
      QFactor qms
  ) {
    return electricalOrMechanicalQ(qts, qms);
  }

  public static QFactor qms(
      QFactor qts,
      QFactor qes
  ) {
    return electricalOrMechanicalQ(qts, qes);
  }

  private static QFactor electricalOrMechanicalQ(
      QFactor qts,
      QFactor other
  ) {
    return new QFactor(
        qts.value()
            .multiply(other.value())
            .divide(
                other.value()
                    .subtract(qts.value())
            )
    );
  }
}
