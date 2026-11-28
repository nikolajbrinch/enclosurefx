package org.enclosurefx.application.command;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.enclosurefx.application.design.DesignDefaults;
import org.enclosurefx.application.design.LoudspeakerDesignFactory;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.domain.port.CircularPortGeometry;
import java.util.Optional;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;

class PortCommandsTest {
  @Test
  void widthChangeWithMissingGeometryValuesDoesNotInventTuningAndNoOpStaysClean() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var enclosure = new VentedEnclosure(missing(), DesignDefaults.enclosureLosses(),
        missing(), Port.emptyRectangular(), DesignDefaults.qp());
    design = design.withLoudspeaker(design.loudspeaker().withEnclosure(enclosure));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);
    var width = supplied(Length.millimetres("33"));
    var id = design.id();

    assertTrue(session.execute(new UpdatePortWidthCommand(id, width)));
    var result = (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertEquals(width, ((RectangularPortGeometry) result.port().geometry()).width());
    assertEquals(missing(), result.tuning());

    session.markSaved(java.nio.file.Path.of("test.efx"));
    assertFalse(session.execute(new UpdatePortWidthCommand(id, width)));
    assertFalse(session.dirty());
  }

  @Test
  void incompatiblePortGeometryIsNoOp() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var enclosure = new VentedEnclosure(missing(), DesignDefaults.enclosureLosses(),
        missing(), Port.emptyCircular(), DesignDefaults.qp());
    design = design.withLoudspeaker(design.loudspeaker().withEnclosure(enclosure));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertFalse(session.execute(new UpdatePortWidthCommand(design.id(),
        supplied(Length.millimetres("33")))));
    assertFalse(session.dirty());
  }

  @Test
  void geometryChangeIsHandledAndRepeatedSelectionIsNoOp() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var enclosure = new VentedEnclosure(missing(), DesignDefaults.enclosureLosses(),
        missing(), Port.emptyRectangular(), DesignDefaults.qp());
    design = design.withLoudspeaker(design.loudspeaker().withEnclosure(enclosure));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.CIRCULAR)));
    var circular = (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertTrue(circular.port().geometry() instanceof CircularPortGeometry);
    assertFalse(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.CIRCULAR)));

    assertTrue(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.RECTANGULAR)));
    var rectangular = (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertTrue(rectangular.port().geometry() instanceof RectangularPortGeometry);
  }
  @Test
  void restoresPreviousGeometryWhenProvidedByEditor() {
    var workspace = Workspace.create("Test");
    var design = LoudspeakerDesignFactory.create("Speaker");
    var rectangular = new RectangularPortGeometry(
        supplied(Length.millimetres("33")), supplied(Length.millimetres("200")));
    var enclosure = new VentedEnclosure(missing(), DesignDefaults.enclosureLosses(),
        missing(), Port.emptyRectangular().withGeometry(rectangular), DesignDefaults.qp());
    design = design.withLoudspeaker(design.loudspeaker().withEnclosure(enclosure));
    workspace.addDesign(design);
    var session = WorkspaceSession.create(workspace);

    assertTrue(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.CIRCULAR)));
    var circular = new CircularPortGeometry(supplied(Length.millimetres("90")));
    assertTrue(session.execute(new UpdatePortDiameterCommand(design.id(), circular.diameter())));
    assertTrue(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.RECTANGULAR, Optional.of(rectangular))));
    var restored = (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertEquals(rectangular, restored.port().geometry());
    assertTrue(session.execute(new UpdatePortGeometryCommand(
        design.id(), UpdatePortGeometryCommand.Type.CIRCULAR, Optional.of(circular))));
    restored = (VentedEnclosure) session.workspace().designs().getFirst().loudspeaker().enclosure();
    assertEquals(circular, restored.port().geometry());
  }

}
