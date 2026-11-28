package org.enclosurefx.application.handler;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import org.enclosurefx.application.command.ChangeEnclosureTypeCommand;
import org.enclosurefx.application.design.DesignDefaults;
import org.enclosurefx.domain.enclosure.SealedEnclosure;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.port.Port;
import org.enclosurefx.workspace.Workspace;

/** Enclosure type switching; parameter edits are handled by ModelTransformer. */
public final class EnclosureCommandHandler {
  private EnclosureCommandHandler() {}

  public static Workspace handle(ChangeEnclosureTypeCommand command, Workspace workspace) {
    return workspace.updateDesign(command.designId(), design -> {
      var speaker = design.loudspeaker();
      var current = speaker.enclosure();
      var next = switch (command.type()) {
        case SEALED -> current instanceof SealedEnclosure
            ? current : new SealedEnclosure(current.netVolume(), current.losses());
        case VENTED -> current instanceof VentedEnclosure
            ? current : new VentedEnclosure(current.netVolume(), current.losses(),
                missing(), Port.emptyCircular(), DesignDefaults.qp());
      };
      var restored = command.restore().filter(saved -> switch (command.type()) {
        case SEALED -> saved instanceof SealedEnclosure;
        case VENTED -> saved instanceof VentedEnclosure;
      });
      return design.withLoudspeaker(speaker.withEnclosure(restored.orElse(next)));
    });
  }
}
