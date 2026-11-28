package org.enclosurefx.physics.vented.formulas;

import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.Value;

public final class VentedEnclosureFormulas {

  private VentedEnclosureFormulas() {
  }

  public static QFactor alpha(Volume vas, Volume enclosureVolume) {
    return new QFactor(vas.cubicMetres().divide(enclosureVolume.cubicMetres()));
  }

  public static QFactor h(Frequency tuning, Frequency fs) {
    return new QFactor(tuning.hertz().divide(fs.hertz()));
  }

  public static Value b3(QFactor h, ParameterValue<QFactor> qp) {
    return h.value().multiply(inverse(qp));
  }

  public static Value b4() {
    return Rational.ONE;
  }

  public static Value a0(QFactor h, ParameterValue<QFactor> ql, ParameterValue<QFactor> qp) {
    var il = inverse(ql);
    var ip = inverse(qp);

    return h.value().pow(2).multiply(Rational.ONE.add(il.multiply(ip)));
  }

  public static Value a1(QFactor h, QFactor alpha, QFactor qts, ParameterValue<QFactor> qa, ParameterValue<QFactor> ql,
      ParameterValue<QFactor> qp) {
    var ia = inverse(qa);
    var il = inverse(ql);
    var ip = inverse(qp);

    var hValue = h.value();
    var alphaValue = alpha.value();
    var inverseQts = qts.value().reciprocal();

    return hValue.multiply(alphaValue).multiply(ip)

        .add(hValue.pow(2).multiply(inverseQts).multiply(Rational.ONE.add(il.multiply(ip))))

        .add(hValue.multiply(ia.add(il).add(ip).add(ia.multiply(il).multiply(ip))));
  }

  public static Value a2(QFactor h, QFactor alpha, QFactor qts, ParameterValue<QFactor> qa, ParameterValue<QFactor> ql,
      ParameterValue<QFactor> qp) {
    var ia = inverse(qa);
    var il = inverse(ql);
    var ip = inverse(qp);

    var hValue = h.value();
    var alphaValue = alpha.value();
    var inverseQts = qts.value().reciprocal();

    return alphaValue

        .add(Rational.ONE.add(ia.multiply(il)))

        .add(hValue.multiply(il).multiply(inverseQts))

        .add(hValue.pow(2).multiply(Rational.ONE.add(il.multiply(ip))))

        .add(alphaValue.multiply(ia).multiply(ip))

        .add(hValue.multiply(inverseQts).multiply(ia.add(ip).add(ia.multiply(il).multiply(ip))));
  }

  public static Value a3(QFactor h, QFactor alpha, QFactor qts, ParameterValue<QFactor> qa, ParameterValue<QFactor> ql,
      ParameterValue<QFactor> qp) {
    var ia = inverse(qa);
    var il = inverse(ql);
    var ip = inverse(qp);

    var hValue = h.value();
    var alphaValue = alpha.value();
    var inverseQts = qts.value().reciprocal();

    return alphaValue.multiply(ia).divide(hValue)

        .add(Rational.ONE.add(ia.multiply(il)).multiply(inverseQts))

        .add(hValue.multiply(ia.add(il).add(ip).add(ia.multiply(il).multiply(ip))));
  }

  public static Value a4(ParameterValue<QFactor> qa, ParameterValue<QFactor> ql) {
    var ia = inverse(qa);
    var il = inverse(ql);

    return Rational.ONE.add(ia.multiply(il));
  }

  private static Value inverse(ParameterValue<QFactor> q) {
    return q.optional().map(value -> value.value().reciprocal()).orElse(Rational.ZERO);
  }

  public static Value ventMass(Value omegaB, Value boxCompliance) {
    return omegaB.pow(2).multiply(boxCompliance).reciprocal();
  }
}
