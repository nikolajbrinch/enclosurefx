package org.enclosurefx.application.handler;

import java.util.Objects;
import org.enclosurefx.application.command.ConfigureDriverCommand;
import org.enclosurefx.application.command.SelectDriverCommand;
import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.domain.loudspeaker.DriverSelection;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public final class DriverCommandHandler {
 private DriverCommandHandler() {}
  public static Workspace handle(ConfigureDriverCommand command, Workspace workspace) {
    var designId = command.designId();
    var configuration = command.configuration();

    return workspace.updateDesign(designId, design -> {
      return design.withLoudspeaker(design.loudspeaker().withDriverConfiguration(configuration));
    });
  
  }

  public static Workspace handle(SelectDriverCommand command, Workspace workspace) {
    var designId = command.designId();
    var driver = command.driver();

    return workspace.updateDesign(designId, design -> {
      return design.withLoudspeaker(design.loudspeaker().withDriver(driver));
    });
  
  }
}
