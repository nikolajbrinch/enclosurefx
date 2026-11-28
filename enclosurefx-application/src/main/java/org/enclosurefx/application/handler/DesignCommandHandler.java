package org.enclosurefx.application.handler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.command.RemoveDesignCommand;
import org.enclosurefx.application.command.UpdateDesignNameCommand;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public final class DesignCommandHandler {
  private DesignCommandHandler() {}

  public static Workspace handle(AddDesignCommand command, Workspace workspace) {
    var design = command.design();

    if (workspace.designs().stream().anyMatch(existing -> existing.id().equals(design.id()))) {
      throw new IllegalArgumentException("Design already exists: " + design.id());
    }
    var designs = new ArrayList<>(workspace.designs());
    designs.add(design);
    return workspace.withDesigns(designs);
  
  }

  public static Workspace handle(UpdateDesignNameCommand command, Workspace workspace) {
    var designId = command.designId();
    var name = command.name();

    return workspace.updateDesign(designId,
        design -> design.withLoudspeaker(design.loudspeaker().withName(name)));
  
  }
  public static Workspace handle(RemoveDesignCommand command, Workspace workspace) {
    var designs = workspace.designs();
    var index = -1;
    for (int i = 0; i < designs.size(); i++) {
      if (designs.get(i).id().equals(command.designId())) {
        index = i;
        break;
      }
    }
    if (index < 0) {
      return workspace;
    }

    var remaining = new ArrayList<>(designs);
    remaining.remove(index);

    var state = workspace.state();
    var checked = new HashSet<>(state.checkedDesignIds());
    checked.remove(command.designId());

    var active = state.activeDesignId();
    if (command.designId().equals(active)) {
      active = remaining.isEmpty() ? null
          : remaining.get(Math.min(index, remaining.size() - 1)).id();
    }

    return workspace.withDesigns(remaining)
        .withState(state.withDesignSelection(active, checked));
  }

}
