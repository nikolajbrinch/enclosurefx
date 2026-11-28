package org.enclosurefx.ui.units;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Pure commit-gate regression tests; no JavaFX toolkit required. */
class EditBaselineTest {
  private static boolean sameNumber(BigDecimal a, BigDecimal b) {
    return a == null || b == null ? a == b : a.compareTo(b) == 0;
  }

  @Test
  void focusAndUnchangedEnterAreNoOps() {
    var baseline = new EditBaseline<>(new BigDecimal("30"), EditBaselineTest::sameNumber);
    assertFalse(baseline.changed(new BigDecimal("30.0")));
    assertFalse(baseline.changed(new BigDecimal("30.00")));
  }

  @Test
  void revertedUncommittedEditIsNoOp() {
    var baseline = new EditBaseline<>(new BigDecimal("30"), EditBaselineTest::sameNumber);
    assertTrue(baseline.changed(new BigDecimal("40")));
    assertFalse(baseline.changed(new BigDecimal("30")));
  }

  @Test
  void acceptedEditBecomesNewBaselineForEnterThenBlur() {
    var baseline = new EditBaseline<>(new BigDecimal("30"), EditBaselineTest::sameNumber);
    var changed = new BigDecimal("40");
    assertTrue(baseline.changed(changed));
    baseline.accept(changed);
    assertFalse(baseline.changed(new BigDecimal("40")));
    assertTrue(baseline.changed(new BigDecimal("30")));
  }

  @Test
  void programmaticModelRefreshResetsBaselineWithoutCommit() {
    var baseline = new EditBaseline<>(new BigDecimal("30"), EditBaselineTest::sameNumber);
    baseline.reset(new BigDecimal("35"));
    assertFalse(baseline.changed(new BigDecimal("35.0")));
  }

  @Test
  void blankValuesAreHandledWithoutImplicitSupply() {
    var baseline = new EditBaseline<BigDecimal>(null, EditBaselineTest::sameNumber);
    assertFalse(baseline.changed(null));
    assertTrue(baseline.changed(new BigDecimal("30")));
  }
}
