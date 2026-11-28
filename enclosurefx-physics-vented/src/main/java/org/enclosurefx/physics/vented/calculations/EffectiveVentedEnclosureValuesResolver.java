package org.enclosurefx.physics.vented.calculations;

import java.util.Optional;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Inductance;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Rational;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.EffectiveDriverCharacteristicsValues;
import org.enclosurefx.physics.EffectiveDriverValues;
import org.enclosurefx.physics.EffectiveThieleSmallValues;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.formulas.EnclosureFormulas;
import org.enclosurefx.physics.formulas.FormulaConstants;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.physics.vented.formulas.VentedEnclosureFormulas;
import org.enclosurefx.physics.vented.formulas.VentedLossFormulas;

public final class EffectiveVentedEnclosureValuesResolver<T> {

  private final ThieleSmallResolver driverResolver;
  private final ValueEvaluator<T> evaluator;

  public EffectiveVentedEnclosureValuesResolver(ThieleSmallResolver driverResolver, ValueEvaluator<T> evaluator) {
    this.driverResolver = driverResolver;
    this.evaluator = evaluator;
  }

  public Optional<EffectiveVentedEnclosureValues<T>> resolve(EffectiveDriver effectiveDriver, Volume enclosureVolume, Frequency tuning,
      Area portArea, ParameterValue<QFactor> qa, ParameterValue<QFactor> ql, ParameterValue<QFactor> qp) {

    var effective = driverResolver.apply(effectiveDriver.parameters());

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

    var characteristics = effectiveDriver.characteristics();

    var referenceEfficiency = characteristics.referenceEfficiency().optional();

    var sensitivity = characteristics.sensitivity().optional();

    var voltageSensitivity = characteristics.voltageSensitivity().optional();

    if (fs.isEmpty() || qes.isEmpty() || qms.isEmpty() || qts.isEmpty() || vas.isEmpty() || re.isEmpty() || sd.isEmpty()
        || mms.isEmpty() || cms.isEmpty() || bl.isEmpty() || rms.isEmpty() || referenceEfficiency.isEmpty() || sensitivity.isEmpty()
        || voltageSensitivity.isEmpty()) {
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

    /*
     * Classical normalized enclosure parameters.
     *
     * These are retained while the existing Bullock/Benson
     * acoustic response is still present.
     */
    var alpha = VentedEnclosureFormulas.alpha(vasValue, enclosureVolume);
    var h = VentedEnclosureFormulas.h(tuning, fsValue);
    var b3 = VentedEnclosureFormulas.b3(h, qp);
    var b4 = VentedEnclosureFormulas.b4();
    var a0 = VentedEnclosureFormulas.a0(h, ql, qp);
    var a1 = VentedEnclosureFormulas.a1(h, alpha, qtsValue, qa, ql, qp);
    var a2 = VentedEnclosureFormulas.a2(h, alpha, qtsValue, qa, ql, qp);
    var a3 = VentedEnclosureFormulas.a3(h, alpha, qtsValue, qa, ql, qp);
    var a4 = VentedEnclosureFormulas.a4(qa, ql);

    /*
     * Driver-referred enclosure compliance.
     *
     * Acoustic:
     *
     *   Cab = Vb / (rho * c^2)
     *
     * Driver-referred mechanical:
     *
     *   Cb = Cab / Sd^2
     */
    var boxCompliance = EnclosureFormulas.boxCompliance(enclosureVolume, sdValue);

    /*
     * Helmholtz tuning:
     *
     *   wb = 2*pi*Fb
     *
     *   wb^2 = 1 / (Mv * Cb)
     *
     * therefore:
     *
     *   Mv = 1 / (wb^2 * Cb)
     */
    var omegaB = FormulaConstants.TWO_PI.multiply(tuning.hertz());
    var ventMass = VentedEnclosureFormulas.ventMass(omegaB, boxCompliance.metresPerNewton());

    /*
     * Absorption loss Qa.
     *
     * Rab is in SERIES with the enclosure compliance:
     *
     *   Qa = 1 / (wb * Cb * Rab)
     *
     * therefore:
     *
     *   Rab = 1 / (wb * Cb * Qa)
     *
     * Qa = infinity -> Rab = 0.
     */
    var boxAbsorptionResistance = absorptionResistance(qa, omegaB, boxCompliance.metresPerNewton());

    /*
     * Leakage loss Ql.
     *
     * Ral is a PARALLEL leakage resistance:
     *
     *   Ql = wb * Cb * Ral
     *
     * therefore:
     *
     *   1 / Ral = wb * Cb / Ql
     *
     * We store the conductance directly so that
     *
     *   Ql = infinity -> Gl = 0.
     */
    var boxLeakageConductance = leakageConductance(ql, omegaB, boxCompliance.metresPerNewton());

    /*
     * Port loss Qp.
     *
     * Rap is in SERIES with the vent mass:
     *
     *   Qp = wb * Mv / Rap
     *
     * therefore:
     *
     *   Rap = wb * Mv / Qp
     *
     * Qp = infinity -> Rap = 0.
     */
    var ventResistance = portResistance(qp, omegaB, ventMass);

    var parameters = new EffectiveThieleSmallValues<T>(evaluator.apply(fsValue.hertz()), evaluator.apply(qesValue.value()),
        evaluator.apply(qmsValue.value()), evaluator.apply(qtsValue.value()), evaluator.apply(vasValue.cubicMetres()),
        evaluator.apply(reValue.ohms()), evaluator.apply(leValue.henries()), evaluator.apply(sdValue.squareMetres()),
        evaluator.apply(mmsValue.kilograms()), evaluator.apply(cmsValue.metresPerNewton()), evaluator.apply(blValue.teslaMetres()),
        evaluator.apply(rmsValue.newtonSecondsPerMetre()));

    var driverCharacteristics = new EffectiveDriverCharacteristicsValues<T>(evaluator.apply(referenceEfficiency.orElseThrow().ratio()),
        evaluator.apply(sensitivity.orElseThrow().decibels()), evaluator.apply(voltageSensitivity.orElseThrow().decibels()));

    var driver = new EffectiveDriverValues<T>(parameters, driverCharacteristics);

    return Optional.of(new EffectiveVentedEnclosureValues<>(driver,
        evaluator.apply(enclosureVolume.cubicMetres()),
        evaluator.apply(tuning.hertz()),
        evaluator.apply(portArea.squareMetres()),
        evaluator.apply(boxCompliance.metresPerNewton()),
        evaluator.apply(ventMass),
        evaluator.apply(boxAbsorptionResistance),
        evaluator.apply(boxLeakageConductance),
        evaluator.apply(ventResistance),
        evaluator.apply(b3), evaluator.apply(b4),
        evaluator.apply(a4), evaluator.apply(a3), evaluator.apply(a2), evaluator.apply(a1), evaluator.apply(a0)));
  }

  private Value absorptionResistance(ParameterValue<QFactor> qa, Value omegaB, Value boxCompliance) {
    return qa.optional().map(q -> VentedLossFormulas.absorptionResistance(omegaB, boxCompliance, q.value())).orElse(Rational.ZERO);
  }

  private Value leakageConductance(ParameterValue<QFactor> ql, Value omegaB, Value boxCompliance) {
    return ql.optional().map(q -> VentedLossFormulas.leakageConductance(omegaB, boxCompliance, q.value())).orElse(Rational.ZERO);
  }

  private Value portResistance(ParameterValue<QFactor> qp, Value omegaB, Value ventMass) {
    return qp.optional().map(q -> VentedLossFormulas.portResistance(omegaB, ventMass, q.value())).orElse(Rational.ZERO);
  }
}
