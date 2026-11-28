package org.enclosurefx.physics.sealed.calculations;

import java.util.Optional;
import org.enclosurefx.domain.driver.ThieleSmallParameters;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Compliance;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveThieleSmallValues;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.EnclosureFormulas;
import org.enclosurefx.physics.sealed.EffectiveSealedEnclosureValues;
import org.enclosurefx.physics.sealed.formulas.SealedEnclosureFormulas;

public final class EffectiveSealedEnclosureValuesResolver<T> {

  private final ThieleSmallResolver driverResolver;
  private final ValueEvaluator<T> evaluator;

  public EffectiveSealedEnclosureValuesResolver(
      ThieleSmallResolver driverResolver, ValueEvaluator<T> evaluator) {
    this.driverResolver = driverResolver;
    this.evaluator = evaluator;
  }

  public Optional<EffectiveSealedEnclosureValues<T>> resolve(ThieleSmallParameters parameters, Volume enclosureVolume,
      ParameterValue<QFactor> qa, ParameterValue<QFactor> ql) {
    var effective = driverResolver.apply(parameters);

    var fs = effective.fs().optional();
    var qes = effective.qes().optional();
    var qms = effective.qms().optional();
    var qts = effective.qts().optional();
    var vas = effective.vas().optional();
    var re = effective.re().optional();
    var le = effective.le().optional();
    var sd = effective.sd().optional();
    var mms = effective.mms().optional();
    var cms = effective.cms().optional();
    var bl = effective.bl().optional();
    var rms = effective.rms().optional();

    if (fs.isEmpty() || qes.isEmpty() || qms.isEmpty() || qts.isEmpty() || vas.isEmpty() || re.isEmpty() || sd.isEmpty()
        || mms.isEmpty() || cms.isEmpty() || bl.isEmpty() || rms.isEmpty()) {
      return Optional.empty();
    }

    var fsValue = fs.orElseThrow();
    var qesValue = qes.orElseThrow();
    var qmsValue = qms.orElseThrow();
    var qtsValue = qts.orElseThrow();
    var vasValue = vas.orElseThrow();
    var reValue = re.orElseThrow();
    // Unspecified inductance means an ideal voice coil (Le=0) for small-signal modelling.
    var leValue = le.orElse(Inductance.henries("0"));
    var sdValue = sd.orElseThrow();
    var mmsValue = mms.orElseThrow();
    var cmsValue = cms.orElseThrow();
    var blValue = bl.orElseThrow();
    var rmsValue = rms.orElseThrow();

    var boxCompliance = EnclosureFormulas.boxCompliance(enclosureVolume, sdValue);
    var combinedCompliance = EnclosureFormulas.combinedCompliance(cmsValue, boxCompliance);
    var systemResonance = SealedEnclosureFormulas.resonanceFrequency(mmsValue, combinedCompliance);
    // In the physical network Qa dissipates in series with Cb; Ql leaks in parallel.
    var boxAbsorptionResistance = absorptionResistance(qa, systemResonance, boxCompliance);
    var boxLeakageConductance = lossConductance(ql, systemResonance, boxCompliance);
    var qtc = SealedEnclosureFormulas.effectiveQtc(qtsValue, vasValue, enclosureVolume, qa, ql);
    var driver = new EffectiveThieleSmallValues<>(evaluator.apply(fsValue.hertz()), evaluator.apply(qesValue.value()),
        evaluator.apply(qmsValue.value()), evaluator.apply(qtsValue.value()),
        evaluator.apply(vasValue.cubicMetres()), evaluator.apply(reValue.ohms()),
        evaluator.apply(leValue.henries()), evaluator.apply(sdValue.squareMetres()),
        evaluator.apply(mmsValue.kilograms()), evaluator.apply(cmsValue.metresPerNewton()),
        evaluator.apply(blValue.teslaMetres()), evaluator.apply(rmsValue.newtonSecondsPerMetre()));

    return Optional.of(
        new EffectiveSealedEnclosureValues<>(
            driver,
            evaluator.apply(enclosureVolume.cubicMetres()),
            evaluator.apply(boxCompliance.metresPerNewton()),
            evaluator.apply(combinedCompliance.metresPerNewton()),
            evaluator.apply(systemResonance.hertz()),
            evaluator.apply(qtc.value()),
            evaluator.apply(boxAbsorptionResistance),
            evaluator.apply(boxLeakageConductance)
        )
    );
  }

  private Value absorptionResistance(ParameterValue<QFactor> qa, Frequency referenceFrequency, Compliance boxCompliance) {
    return qa.optional()
        .map(q -> Values.decimal("1").divide(
            org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI
                .multiply(referenceFrequency.hertz())
                .multiply(boxCompliance.metresPerNewton())
                .multiply(q.value())))
        .orElse(Values.decimal("0"));
  }

  private Value lossConductance(ParameterValue<QFactor> lossQ, Frequency referenceFrequency, Compliance boxCompliance) {
    return lossQ.optional()
        .map(q -> SealedEnclosureFormulas.lossResistance(q, referenceFrequency, boxCompliance))
        .map(resistance -> Values.decimal("1").divide(resistance.newtonSecondsPerMetre()))
        .orElse(Values.decimal("0"));
  }
}
