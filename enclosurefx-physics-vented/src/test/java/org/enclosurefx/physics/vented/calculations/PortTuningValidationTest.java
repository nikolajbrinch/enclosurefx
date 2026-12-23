package org.enclosurefx.physics.vented.calculations;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.Volume;
import org.junit.jupiter.api.Test;

/** Model-level regression test: no JavaFX toolkit required. */
class PortTuningValidationTest {
  private static VentedEnclosure enclosure(Port port) {
    return new VentedEnclosure(supplied(Volume.litres("60")),
        new EnclosureLosses(missing(), missing()),
        supplied(Frequency.hertz("38")), port, missing());
  }

  @Test
  void incompleteGeometryIsNotReportedAsAnImpossiblePort() {
    assertEquals(PortTuningValidation.Status.INCOMPLETE,
        PortTuningValidation.assess(enclosure(Port.emptyCircular())));
    assertEquals(PortTuningValidation.Status.INCOMPLETE,
        PortTuningValidation.assess(enclosure(Port.emptyRectangular())));
    var widthOnly = Port.emptyRectangular().withGeometry(
        new RectangularPortGeometry(supplied(Length.millimetres("200")), missing()));
    assertEquals(PortTuningValidation.Status.INCOMPLETE,
        PortTuningValidation.assess(enclosure(widthOnly)));
    var withoutTuning = enclosure(Port.emptyCircular()).withTuning(missing());
    assertEquals(PortTuningValidation.Status.INCOMPLETE,
        PortTuningValidation.assess(withoutTuning));
  }

  @Test
  void nonPositivePortDimensionsAreInvalidNotIncomplete() {
    for (var dimension : new String[] {"0", "-1"}) {
      var port = Port.emptyCircular().withGeometry(
          new CircularPortGeometry(supplied(Length.millimetres(dimension))));
      assertEquals(PortTuningValidation.Status.INVALID_DIMENSIONS,
          PortTuningValidation.assess(enclosure(port)));
    }
  }

  @Test
  void positiveTargetMayRequireImpossibleLengthThenBecomeValid() {
    var port = Port.emptyCircular().withGeometry(
        new CircularPortGeometry(supplied(Length.millimetres("100"))));
    var design = enclosure(port);
    assertEquals(PortTuningValidation.Status.UNREALIZABLE,
        PortTuningValidation.assess(design.withTuning(supplied(Frequency.hertz("180")))));
    assertEquals(PortTuningValidation.Status.VALID,
        PortTuningValidation.assess(design.withTuning(supplied(Frequency.hertz("35")))));
  }

  @Test
  void nonPositiveEnclosureInputsAreInvalid() {
    var port = Port.emptyCircular().withGeometry(
        new CircularPortGeometry(supplied(Length.millimetres("100"))));
    assertEquals(PortTuningValidation.Status.INVALID_DIMENSIONS,
        PortTuningValidation.assess(enclosure(port).withNetVolume(supplied(Volume.litres("0")))));
    assertEquals(PortTuningValidation.Status.INVALID_DIMENSIONS,
        PortTuningValidation.assess(enclosure(port).withTuning(supplied(Frequency.hertz("-1")))));
  }
}
