package org.enclosurefx.physics.calculations;

import java.util.Objects;
import java.util.function.Function;

import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.ForceFactor;
import org.enclosurefx.domain.quantity.Mass;
import org.enclosurefx.domain.quantity.MechanicalResistance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.physics.MissingOnlyResolutionPolicy;
import org.enclosurefx.physics.formulas.EnclosureFormulas;
import org.enclosurefx.physics.ResolutionPolicy;
import org.enclosurefx.physics.formulas.ThieleSmallFormulas;

public final class ThieleSmallResolver implements Function<ThieleSmallParameters, ThieleSmallParameters> {

  private final ResolutionPolicy policy;

  public ThieleSmallResolver() {
    this(new MissingOnlyResolutionPolicy());
  }

  public ThieleSmallResolver(ResolutionPolicy policy) {
    this.policy = Objects.requireNonNull(policy);
  }

  @Override
  public ThieleSmallParameters apply(ThieleSmallParameters source) {
    Objects.requireNonNull(source);

    /*
     * Q values form a dependency group:
     *
     * qes + qms -> qts
     * qts + qms -> qes
     * qts + qes -> qms
     */
    var qts = resolveQts(source.qts(), source.qes(), source.qms());
    // Do not create an undefined or nonphysical electrical Q from inconsistent data.
    var qes = ThieleSmallQValidation.cannotDeriveQes(source)
        ? source.qes()
        : resolveQes(source.qes(), qts, source.qms());
    var qms = ThieleSmallQValidation.cannotDeriveQms(source)
        ? source.qms()
        : resolveQms(source.qms(), qts, qes);

    /*
     * Cms and Mms can resolve each other
     * provided one of them is already known.
     */
    var cms = resolveCms(source.cms(), source.fs(), source.mms(), source.vas(), source.sd());
    var mms = resolveMms(source.mms(), source.fs(), cms);
    var rms = resolveRms(source.rms(), source.fs(), mms, qms);
    var bl = resolveBl(source.bl(), source.fs(), mms, source.re(), qes);

    return new ThieleSmallParameters(source.fs(), qes, qms, qts, source.vas(), source.re(), source.le(), source.sd(), mms, cms, bl, rms);
  }

  private ParameterValue<QFactor> resolveQts(ParameterValue<QFactor> current, ParameterValue<QFactor> qes, ParameterValue<QFactor> qms) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var electrical = qes.optional();
    var mechanical = qms.optional();

    if (electrical.isEmpty() || mechanical.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(ThieleSmallFormulas.qts(electrical.orElseThrow(), mechanical.orElseThrow()));
  }

  private ParameterValue<QFactor> resolveQes(ParameterValue<QFactor> current, ParameterValue<QFactor> qts, ParameterValue<QFactor> qms) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var total = qts.optional();
    var mechanical = qms.optional();

    if (total.isEmpty() || mechanical.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(ThieleSmallFormulas.qes(total.orElseThrow(), mechanical.orElseThrow()));
  }

  private ParameterValue<QFactor> resolveQms(ParameterValue<QFactor> current, ParameterValue<QFactor> qts, ParameterValue<QFactor> qes) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var total = qts.optional();
    var electrical = qes.optional();

    if (total.isEmpty() || electrical.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(ThieleSmallFormulas.qms(total.orElseThrow(), electrical.orElseThrow()));
  }

  private ParameterValue<Compliance> resolveCms(ParameterValue<Compliance> current,
      ParameterValue<org.enclosurefx.domain.quantity.Frequency> fs, ParameterValue<Mass> mms,
      ParameterValue<org.enclosurefx.domain.quantity.Volume> vas,
      ParameterValue<org.enclosurefx.domain.quantity.Area> sd) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var frequency = fs.optional();
    var mass = mms.optional();

    if (frequency.isPresent() && mass.isPresent()) {
      return new CalculatedValue<>(ThieleSmallFormulas.cms(frequency.orElseThrow(), mass.orElseThrow()));
    }

    // Vas is the suspension's equivalent air compliance volume.
    // If both Mms and Cms are missing, Vas and Sd can recover Cms.
    if (vas.optional().isPresent() && sd.optional().isPresent()) {
      return new CalculatedValue<>(EnclosureFormulas.boxCompliance(
          vas.optional().orElseThrow(), sd.optional().orElseThrow()));
    }
    return current;
  }

  private ParameterValue<Mass> resolveMms(ParameterValue<Mass> current, ParameterValue<org.enclosurefx.domain.quantity.Frequency> fs,
      ParameterValue<Compliance> cms) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var frequency = fs.optional();
    var compliance = cms.optional();

    if (frequency.isEmpty() || compliance.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(ThieleSmallFormulas.mms(frequency.orElseThrow(), compliance.orElseThrow()));
  }

  private ParameterValue<MechanicalResistance> resolveRms(ParameterValue<MechanicalResistance> current,
      ParameterValue<org.enclosurefx.domain.quantity.Frequency> fs, ParameterValue<Mass> mms, ParameterValue<QFactor> qms) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var frequency = fs.optional();
    var mass = mms.optional();
    var mechanicalQ = qms.optional();

    if (frequency.isEmpty() || mass.isEmpty() || mechanicalQ.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(ThieleSmallFormulas.rms(frequency.orElseThrow(), mass.orElseThrow(), mechanicalQ.orElseThrow()));
  }

  private ParameterValue<ForceFactor> resolveBl(ParameterValue<ForceFactor> current,
      ParameterValue<org.enclosurefx.domain.quantity.Frequency> fs, ParameterValue<Mass> mms,
      ParameterValue<org.enclosurefx.domain.quantity.Resistance> re, ParameterValue<QFactor> qes) {
    if (!policy.mayResolve(current)) {
      return current;
    }

    var frequency = fs.optional();
    var mass = mms.optional();
    var resistance = re.optional();
    var electricalQ = qes.optional();

    if (frequency.isEmpty() || mass.isEmpty() || resistance.isEmpty() || electricalQ.isEmpty()) {
      return current;
    }

    return new CalculatedValue<>(
        ThieleSmallFormulas.bl(frequency.orElseThrow(), mass.orElseThrow(), resistance.orElseThrow(), electricalQ.orElseThrow()));
  }
}
