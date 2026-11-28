package org.enclosurefx.serialization.v1.workspace;

import static org.enclosurefx.domain.parameter.Parameters.missing;
import static org.enclosurefx.domain.parameter.Parameters.supplied;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.enclosurefx.domain.enclosure.EnclosureLossMode;
import org.enclosurefx.domain.enclosure.EnclosureLosses;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.Loudspeaker;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.serialization.v1.serialization.WorkspaceSerializerFactory;
import org.enclosurefx.workspace.Workspace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QbWorkspaceSerializationTest {

  @TempDir Path temp;

  @Test
  void saveAndLoadKeepsActiveQbAndInactiveQaQl() {
    var losses = new EnclosureLosses(supplied(QFactor.of("80")), supplied(QFactor.of("10")))
        .withQb(supplied(QFactor.of("7")))
        .withMode(EnclosureLossMode.COMBINED);
    var enclosure = new SealedEnclosure(supplied(Volume.litres("26")), losses);
    var design = new LoudspeakerDesign(LoudspeakerDesignId.create(),
        new Loudspeaker("10NW64", enclosure, null, DriverConfigurations.single()),
        missing(), List.of());
    var workspace = Workspace.create("Qb fixture");
    workspace.addDesign(design);

    var serializer = WorkspaceSerializerFactory.create();
    var file = temp.resolve("combined-qb.efx");
    serializer.write(file, workspace);
    var restored = serializer.read(file);
    var restoredLosses = restored.designs().getFirst().loudspeaker().enclosure().losses();

    assertEquals(losses, restoredLosses);
    assertEquals(EnclosureLossMode.COMBINED, restoredLosses.mode());
    assertEquals(QFactor.of("7"), restoredLosses.effectiveQl().value());
    assertTrue(restoredLosses.effectiveQa().optional().isEmpty());
  }
}
