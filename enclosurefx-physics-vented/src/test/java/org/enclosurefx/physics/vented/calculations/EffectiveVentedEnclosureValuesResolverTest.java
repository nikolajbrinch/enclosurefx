package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.test.math.TestMath.EVALUATOR;
import static org.enclosurefx.test.math.TestMath.assertBigDecimalCloseTo;

import java.math.BigDecimal;

import org.enclosurefx.domain.parameter.MissingValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.quantity.Area;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.function.ValueEvaluator;
import org.enclosurefx.physics.EffectiveDriver;
import org.enclosurefx.physics.calculations.ThieleSmallResolver;
import org.enclosurefx.physics.vented.EffectiveVentedEnclosureValues;
import org.enclosurefx.test.domain.TestDrivers;
import org.junit.jupiter.api.Test;

class EffectiveVentedEnclosureValuesResolverTest {

  private static final String TOLERANCE = "1E-15";

  private final ValueEvaluator<BigDecimal> evaluator =
      EVALUATOR;

  private final EffectiveVentedEnclosureValuesResolver<BigDecimal> resolver =
      new EffectiveVentedEnclosureValuesResolver<>(
          new ThieleSmallResolver(),
          EVALUATOR);

  @Test
  void combinedQbUsesSmallsEquivalentLeakageNetwork() {
    var detailed = new org.enclosurefx.domain.enclosure.EnclosureLosses(
        suppliedQ("80"), suppliedQ("10"));
    var qb = suppliedQ("7");
    var combined = detailed.withQb(qb)
        .withMode(org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED);
    var portQ = suppliedQ("50");

    var combinedVented = new org.enclosurefx.domain.enclosure.VentedEnclosure(
        org.enclosurefx.domain.parameter.Parameters.missing(), combined,
        org.enclosurefx.domain.parameter.Parameters.missing(),
        org.enclosurefx.domain.port.Port.emptyCircular(), portQ);

    var actual = resolve(combinedVented.losses().effectiveQa(),
        combinedVented.losses().effectiveQl(), combinedVented.effectiveQp());
    var expected = resolve(new MissingValue<>(), suppliedQ("7"), new MissingValue<>());

    assertBigDecimalCloseTo(BigDecimal.ZERO, actual.boxAbsorptionResistance(), TOLERANCE);
    assertBigDecimalCloseTo(BigDecimal.ZERO, actual.ventResistance(), TOLERANCE);
    assertBigDecimalCloseTo(expected.boxLeakageConductance(), actual.boxLeakageConductance(), TOLERANCE);
    assertBigDecimalCloseTo(expected.a0(), actual.a0(), TOLERANCE);
    assertBigDecimalCloseTo(expected.a1(), actual.a1(), TOLERANCE);
    assertBigDecimalCloseTo(expected.a2(), actual.a2(), TOLERANCE);
    assertBigDecimalCloseTo(expected.a3(), actual.a3(), TOLERANCE);
    assertBigDecimalCloseTo(expected.a4(), actual.a4(), TOLERANCE);
    assertBigDecimalCloseTo(expected.b3(), actual.b3(), TOLERANCE);
  }

  @Test
  void resolvesPhysicalVentedModel() {
    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * The resolver should produce all physical parameters required
     * by the small-signal model.
     */

    assertPositive(values.boxCompliance());
    assertPositive(values.ventMass());
    assertPositive(values.boxAbsorptionResistance());
    assertPositive(values.boxLeakageConductance());
    assertPositive(values.ventResistance());
  }

  @Test
  void ventMassTunesBoxComplianceToRequestedFrequency() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * Helmholtz relation:
     *
     *   wb^2 = 1 / (Mv * Cb)
     *
     * therefore:
     *
     *   fb = sqrt(1 / (Mv * Cb)) / (2*pi)
     *
     * Rather than recomputing the square root, verify the
     * equivalent squared relation:
     *
     *   wb^2 * Mv * Cb = 1
     */

    var omegaB =
        evaluator.multiply(
            evaluator.apply(
                org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI),
            values.tuning());

    var omegaSquared =
        evaluator.multiply(
            omegaB,
            omegaB);

    var result =
        evaluator.multiply(
            evaluator.multiply(
                omegaSquared,
                values.ventMass()),
            values.boxCompliance());

    assertBigDecimalCloseTo(
        BigDecimal.ONE,
        result,
        TOLERANCE);
  }

  @Test
  void qaProducesSeriesAbsorptionResistance() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * Qa = 1 / (wb * Cb * Rab)
     *
     * therefore:
     *
     * wb * Cb * Rab * Qa = 1
     */

    var omegaB =
        evaluator.multiply(
            evaluator.apply(
                org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI),
            values.tuning());

    var result =
        evaluator.multiply(
            evaluator.multiply(
                evaluator.multiply(
                    omegaB,
                    values.boxCompliance()),
                values.boxAbsorptionResistance()),
            evaluator.apply(QFactor.of("70").value()));

    assertBigDecimalCloseTo(
        BigDecimal.ONE,
        result,
        TOLERANCE);
  }

  @Test
  void qlProducesParallelLeakageConductance() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * Gl = wb * Cb / Ql
     *
     * therefore:
     *
     * Gl * Ql / (wb * Cb) = 1
     */

    var omegaB =
        evaluator.multiply(
            evaluator.apply(
                org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI),
            values.tuning());

    var numerator =
        evaluator.multiply(
            values.boxLeakageConductance(),
            evaluator.apply(QFactor.of("7").value()));

    var denominator =
        evaluator.multiply(
            omegaB,
            values.boxCompliance());

    var result =
        evaluator.divide(
            numerator,
            denominator);

    assertBigDecimalCloseTo(
        BigDecimal.ONE,
        result,
        TOLERANCE);
  }

  @Test
  void qpProducesSeriesVentResistance() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * Rap = wb * Mv / Qp
     *
     * therefore:
     *
     * Rap * Qp / (wb * Mv) = 1
     */

    var omegaB =
        evaluator.multiply(
            evaluator.apply(
                org.enclosurefx.physics.formulas.FormulaConstants.TWO_PI),
            values.tuning());

    var numerator =
        evaluator.multiply(
            values.ventResistance(),
            evaluator.apply(QFactor.of("60").value()));

    var denominator =
        evaluator.multiply(
            omegaB,
            values.ventMass());

    var result =
        evaluator.divide(
            numerator,
            denominator);

    assertBigDecimalCloseTo(
        BigDecimal.ONE,
        result,
        TOLERANCE);
  }

  @Test
  void missingQaMeansNoAbsorptionResistance() {

    var values = resolve(
        new MissingValue<>(),
        suppliedQ("7"),
        suppliedQ("60"));

    assertBigDecimalCloseTo(
        BigDecimal.ZERO,
        values.boxAbsorptionResistance(),
        TOLERANCE);
  }

  @Test
  void missingQlMeansNoLeakageConductance() {

    var values = resolve(
        suppliedQ("70"),
        new MissingValue<>(),
        suppliedQ("60"));

    assertBigDecimalCloseTo(
        BigDecimal.ZERO,
        values.boxLeakageConductance(),
        TOLERANCE);
  }

  @Test
  void missingQpMeansNoVentResistance() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        new MissingValue<>());

    assertBigDecimalCloseTo(
        BigDecimal.ZERO,
        values.ventResistance(),
        TOLERANCE);
  }

  @Test
  void resolvedValuesUseSiUnits() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    /*
     * 30 litres = 0.030 m^3
     * 114 cm^2 = 0.0114 m^2
     * tuning remains 60 Hz.
     */

    assertBigDecimalCloseTo(
        new BigDecimal("0.030"),
        values.enclosureVolume(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("0.0114"),
        values.portArea(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("60"),
        values.tuning(),
        TOLERANCE);
  }

  @Test
  void resolvedDriverUsesSiUnits() {

    var values = resolve(
        suppliedQ("70"),
        suppliedQ("7"),
        suppliedQ("60"));

    var parameters =
        values.driver().parameters();

    /*
     * TestDrivers.eighteenSound10NW650Supplied():
     *
     * Fs  = 51 Hz
     * Vas = 48 litres     = 0.048 m^3
     * Re  = 5 ohm
     * Le  = 0.7 mH        = 0.0007 H
     * Sd  = 346 cm^2      = 0.0346 m^2
     * Mms = 34 g          = 0.034 kg
     * Bl  = 14 Tm
     */

    assertBigDecimalCloseTo(
        new BigDecimal("51"),
        parameters.fs(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("0.048"),
        parameters.vas(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("5.0"),
        parameters.re(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("0.0007"),
        parameters.le(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("0.0346"),
        parameters.sd(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("0.034"),
        parameters.mms(),
        TOLERANCE);

    assertBigDecimalCloseTo(
        new BigDecimal("14.0"),
        parameters.bl(),
        TOLERANCE);

    /*
     * Cms and Rms are missing in TestDrivers and must have
     * been calculated by ThieleSmallResolver.
     */

    assertPositive(parameters.cms());
    assertPositive(parameters.rms());
  }

  private EffectiveVentedEnclosureValues<BigDecimal> resolve(
      org.enclosurefx.domain.parameter.ParameterValue<QFactor> qa,
      org.enclosurefx.domain.parameter.ParameterValue<QFactor> ql,
      org.enclosurefx.domain.parameter.ParameterValue<QFactor> qp) {

    var source =
        TestDrivers.eighteenSound10NW650Supplied();

    var effectiveDriver =
        new EffectiveDriver(
            source.parameters(),
            source.limits(),
            source.characteristics());

    return resolver.resolve(
            effectiveDriver,
            Volume.litres("30"),
            Frequency.hertz("60"),
            Area.squareCentimetres("114"),
            qa,
            ql,
            qp)
        .orElseThrow();
  }

  private SuppliedValue<QFactor> suppliedQ(String value) {
    return new SuppliedValue<>(
        QFactor.of(value));
  }

  private void assertPositive(BigDecimal value) {
    org.junit.jupiter.api.Assertions.assertTrue(
        value.signum() > 0,
        () -> "Expected positive value, but was " + value);
  }
}
