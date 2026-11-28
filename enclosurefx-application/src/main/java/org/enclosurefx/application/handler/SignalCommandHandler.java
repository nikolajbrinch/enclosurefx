package org.enclosurefx.application.handler;

import java.util.Objects;
import org.enclosurefx.application.command.UpdateSignalCommand;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.signal.Signal;
import org.enclosurefx.workspace.Workspace;

public final class SignalCommandHandler {
 private SignalCommandHandler() {}
  public static Workspace handle(UpdateSignalCommand command, Workspace workspace) {
    var designId = command.designId();
    var signal = command.signal();

    return workspace.updateDesign(designId, design -> design.withSignal(signal));
  
  }
}
