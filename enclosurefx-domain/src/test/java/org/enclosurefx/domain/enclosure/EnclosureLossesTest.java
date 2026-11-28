package org.enclosurefx.domain.enclosure;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.domain.quantity.QFactor;
import org.junit.jupiter.api.Test;

class EnclosureLossesTest {

  @Test
  void legacyLossesRemainDetailedAndCombinedModeRetainsInputs() {
    var qa = supplied(QFactor.of("80"));
    var ql = supplied(QFactor.of("10"));
    var qb = supplied(QFactor.of("7"));
    var detailed = new EnclosureLosses(qa, ql);

    assertEquals(EnclosureLossMode.DETAILED, detailed.mode());
    assertTrue(detailed.qb().optional().isEmpty());
    assertEquals(qa, detailed.effectiveQa());
    assertEquals(ql, detailed.effectiveQl());

    var combined = detailed.withQb(qb).withMode(EnclosureLossMode.COMBINED);
    assertEquals(qb, combined.effectiveQl());
    assertTrue(combined.effectiveQa().optional().isEmpty());
    assertEquals(qa, combined.qa());
    assertEquals(ql, combined.ql());

    var restored = combined.withMode(EnclosureLossMode.DETAILED);
    assertEquals(qa, restored.effectiveQa());
    assertEquals(ql, restored.effectiveQl());
    assertEquals(qb, restored.qb());
  }

  @Test
  void rejectsInvalidCombinedQualityFactorsEvenOutsideTheUi() {
    var detailed = new EnclosureLosses(missing(), missing());
    assertThrows(IllegalArgumentException.class,
        () -> detailed.withQb(supplied(QFactor.of("0"))));
    assertThrows(IllegalArgumentException.class,
        () -> detailed.withQb(supplied(QFactor.of("-7"))));
    assertEquals(QFactor.of("7"), detailed.withQb(supplied(QFactor.of("7"))).qb().value());
    assertThrows(IllegalStateException.class,
        () -> detailed.withMode(EnclosureLossMode.COMBINED).effectiveQl());
  }

  @Test
  void detailedEquivalentQbUsesReciprocalAdditionAndIdealLimits() {
    var losses = new EnclosureLosses(supplied(QFactor.of("70")), supplied(QFactor.of("7")));
    var equivalent = losses.detailedEquivalentQb(missing()).orElseThrow();
    var evaluator = new org.enclosurefx.math.function.DoubleEvaluator();
    assertEquals(70.0 / 11.0, evaluator.applyAsDouble(equivalent.value()), 1E-12);

    var noLoss = new EnclosureLosses(missing(), missing());
    assertTrue(noLoss.detailedEquivalentQb(missing()).isEmpty());
    assertEquals(7.0, evaluator.applyAsDouble(
        new EnclosureLosses(missing(), supplied(QFactor.of("7")))
            .detailedEquivalentQb(missing()).orElseThrow().value()), 1E-12);
  }

  @Test
  void qBModeDoesNotErasePortQpInVentedEnclosure() {
    var detail = new EnclosureLosses(missing(), missing());
    var tuning = org.enclosurefx.domain.parameter.Parameters.<org.enclosurefx.domain.quantity.Frequency>missing();
    var netVolume = org.enclosurefx.domain.parameter.Parameters.<org.enclosurefx.domain.quantity.Volume>missing();
    var qp = supplied(QFactor.of("30"));
    var vented = new VentedEnclosure(netVolume, detail.withQb(supplied(QFactor.of("7")))
        .withMode(EnclosureLossMode.COMBINED),
        tuning, org.enclosurefx.domain.port.Port.emptyCircular(), qp);

    assertEquals(qp, vented.qp());
    assertTrue(vented.effectiveQp().optional().isEmpty());
    assertEquals(qp, vented.withLosses(vented.losses().withMode(EnclosureLossMode.DETAILED))
        .effectiveQp());
  }
}
