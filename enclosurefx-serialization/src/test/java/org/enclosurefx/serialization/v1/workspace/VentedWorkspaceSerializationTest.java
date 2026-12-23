package org.enclosurefx.serialization.v1.workspace;

import static org.enclosurefx.domain.parameter.Parameters.calculated;
import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.port.CircularPortGeometry;
import org.enclosurefx.domain.port.EndCorrectionCoefficient;
import org.enclosurefx.domain.port.FlaredTermination;
import org.enclosurefx.domain.port.FlushTermination;
import org.enclosurefx.domain.port.FreeTermination;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.domain.port.PortInletTermination;
import org.enclosurefx.domain.port.PortOutletTermination;
import org.enclosurefx.domain.port.RectangularPortGeometry;
import org.enclosurefx.domain.port.UserDefinedTermination;
import org.enclosurefx.domain.port.WallAdjacentTermination;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Voltage;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.serialization.v1.serialization.WorkspaceSerializerFactory;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Saves vented designs to a real workspace file and reads them back. */
class VentedWorkspaceSerializationTest {

  @TempDir Path temp;

  @Test
  void completeDesignIsRestoredUnchanged() {
    var losses = new EnclosureLosses(supplied(QFactor.of("100")), supplied(QFactor.of("7")),
        supplied(QFactor.of("12")), EnclosureLossMode.DETAILED);
    // The calculated length must not come back as a value entered by the user.
    var port = new Port(
        new CircularPortGeometry(supplied(Length.millimetres("93.73"))),
        calculated(Length.millimetres("148")),
        new FreeTermination(), new FlushTermination());
    var enclosure = new VentedEnclosure(supplied(Volume.litres("60")), losses,
        supplied(Frequency.hertz("38.5")), port, supplied(QFactor.of("50")));
    var design = new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("10NW64", enclosure, null,
            DriverConfigurations.series(2, DriverConfigurations.parallel(3))),
        supplied(new Signal(supplied(Voltage.volts("2.83")))), List.of());

    assertEquals(design, saveAndLoad(design));
  }

  @Test
  void incompleteDesignKeepsEveryParameterMissing() {
    var enclosure = new VentedEnclosure(missing(), new EnclosureLosses(missing(), missing()),
        missing(), Port.emptyRectangular(), missing());

    assertEquals(enclosure, saveAndLoad(enclosure));
  }

  @Test
  void rectangularPortKeepsWidthAndHeightApart() {
    var port = Port.emptyRectangular().withGeometry(new RectangularPortGeometry(
        supplied(Length.millimetres("300")), supplied(Length.millimetres("40"))));

    assertEquals(port, saveAndLoad(port));
  }

  @Test
  void userDefinedTerminationsKeepSeparateInletAndOutletCoefficients() {
    var port = port(
        new UserDefinedTermination(EndCorrectionCoefficient.of("0.31")),
        new UserDefinedTermination(EndCorrectionCoefficient.of("0.43")));

    assertEquals(port, saveAndLoad(port));
  }

  @Test
  void flaredTerminationsKeepRadiusAndCoefficient() {
    var port = port(
        new FlaredTermination(supplied(Length.millimetres("12")), EndCorrectionCoefficient.of("0.35")),
        new FlaredTermination(missing(), EndCorrectionCoefficient.of("0.45")));

    assertEquals(port, saveAndLoad(port));
  }

  @Test
  void wallAdjacentInletKeepsWallCountAndCoefficient() {
    var port = port(
        new WallAdjacentTermination(3, EndCorrectionCoefficient.of("0.82")),
        new FreeTermination());

    assertEquals(port, saveAndLoad(port));
  }

  private static Port port(PortInletTermination inlet, PortOutletTermination outlet) {
    return new Port(new CircularPortGeometry(supplied(Length.millimetres("100"))),
        supplied(Length.millimetres("150")), inlet, outlet);
  }

  private Port saveAndLoad(Port port) {
    var enclosure = new VentedEnclosure(supplied(Volume.litres("60")),
        new EnclosureLosses(missing(), missing()), supplied(Frequency.hertz("40")), port, missing());
    return saveAndLoad(enclosure).port();
  }

  private VentedEnclosure saveAndLoad(VentedEnclosure enclosure) {
    var design = new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("Vented fixture", enclosure, null, DriverConfigurations.single()),
        missing(), List.of());
    return (VentedEnclosure) saveAndLoad(design).loudspeaker().enclosure();
  }

  private LoudspeakerDesign saveAndLoad(LoudspeakerDesign design) {
    var workspace = Workspace.create("Vented fixture");
    workspace.addDesign(design);
    var serializer = WorkspaceSerializerFactory.create();
    var file = temp.resolve("vented.efx");
    serializer.write(file, workspace);
    return serializer.read(file).designs().getFirst();
  }
}
