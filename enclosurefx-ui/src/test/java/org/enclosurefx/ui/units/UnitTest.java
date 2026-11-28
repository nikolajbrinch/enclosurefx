package org.enclosurefx.ui.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.enclosurefx.math.DecimalMath;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.BigDecimalEvaluator;
import org.junit.jupiter.api.Test;

final class UnitTest {

  private final BigDecimalEvaluator evaluator = new BigDecimalEvaluator(DecimalMath.MC);

  @Test
  void convertsLengthsThroughSi() {
    assertValue("25.4", LengthUnit.MILLIMETRE.toDisplay(
        LengthUnit.INCH.fromDisplay(Values.decimal("1"))));
    assertValue("2.54", LengthUnit.CENTIMETRE.toDisplay(
        LengthUnit.INCH.fromDisplay(Values.decimal("1"))));
  }

  @Test
  void convertsAreasThroughSi() {
    assertValue("6.4516", AreaUnit.SQUARE_CENTIMETRE.toDisplay(
        AreaUnit.SQUARE_INCH.fromDisplay(Values.decimal("1"))));
  }

  @Test
  void convertsVolumesThroughSi() {
    assertValue("16.387064", VolumeUnit.CUBIC_CENTIMETRE.toDisplay(
        VolumeUnit.CUBIC_INCH.fromDisplay(Values.decimal("1"))));
    assertValue("28.316846592", VolumeUnit.LITRE.toDisplay(
        VolumeUnit.CUBIC_FOOT.fromDisplay(Values.decimal("1"))));
  }

  @Test
  void profilesKeepSmallAndEnclosureVolumeSeparate() {
    assertSame(VolumeUnit.CUBIC_CENTIMETRE, UnitProfile.METRIC_MM.smallVolumeUnit());
    assertSame(VolumeUnit.LITRE, UnitProfile.METRIC_MM.enclosureVolumeUnit());
    assertSame(LengthUnit.CENTIMETRE, UnitProfile.METRIC_CM.lengthUnit());
    assertSame(VolumeUnit.CUBIC_INCH, UnitProfile.IMPERIAL.smallVolumeUnit());
    assertSame(VolumeUnit.CUBIC_FOOT, UnitProfile.IMPERIAL.enclosureVolumeUnit());
  }

  private void assertValue(String expected, org.enclosurefx.math.Value value) {
    assertEquals(0, Values.decimal(expected).value().compareTo(evaluator.apply(value)));
  }
}
