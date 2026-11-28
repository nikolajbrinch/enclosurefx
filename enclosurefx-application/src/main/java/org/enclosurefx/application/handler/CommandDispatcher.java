package org.enclosurefx.application.handler;

import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.enclosurefx.application.transition.ModelTransformer;
import org.enclosurefx.application.command.WorkspaceCommand;
import org.enclosurefx.application.command.SetDesignColourCommand;
import org.enclosurefx.application.command.SetDesignLineStyleCommand;
import org.enclosurefx.application.command.SetGraphTypeCommand;
import org.enclosurefx.application.command.SetGraphMatrixCommand;
import org.enclosurefx.application.command.SetDesignSelectionCommand;
import org.enclosurefx.application.command.SetWorkspacePreferencesCommand;
import org.enclosurefx.application.command.SetWindowBoundsCommand;
import org.enclosurefx.workspace.Workspace;
import org.enclosurefx.application.command.AddDesignCommand;
import org.enclosurefx.application.command.RemoveDesignCommand;
import org.enclosurefx.application.command.UpdateDesignNameCommand;
import org.enclosurefx.application.command.AddFilterCommand;
import org.enclosurefx.application.command.RemoveFilterCommand;
import org.enclosurefx.application.command.SetFilterEnabledCommand;
import org.enclosurefx.application.command.UpdateFilterCommand;
import org.enclosurefx.application.command.ChangeEnclosureTypeCommand;
import org.enclosurefx.application.command.UpdateEnclosureVolumeCommand;
import org.enclosurefx.application.command.UpdateTuningCommand;
import org.enclosurefx.application.command.UpdateQaCommand;
import org.enclosurefx.application.command.UpdateQlCommand;
import org.enclosurefx.application.command.UpdateQpCommand;
import org.enclosurefx.application.command.ConfigureDriverCommand;
import org.enclosurefx.application.command.SelectDriverCommand;
import org.enclosurefx.application.command.UpdateSignalCommand;
import org.enclosurefx.application.command.UpdatePortDiameterCommand;
import org.enclosurefx.application.command.UpdatePortGeometryCommand;
import org.enclosurefx.application.command.UpdatePortHeightCommand;
import org.enclosurefx.application.command.UpdatePortInletEndCorrectionCommand;
import org.enclosurefx.application.command.UpdatePortInletFlareRadiusCommand;
import org.enclosurefx.application.command.UpdatePortInletTerminationCommand;
import org.enclosurefx.application.command.UpdatePortInletWallCountCommand;
import org.enclosurefx.application.command.UpdatePortLengthCommand;
import org.enclosurefx.application.command.UpdatePortOutletEndCorrectionCommand;
import org.enclosurefx.application.command.UpdatePortOutletFlareRadiusCommand;
import org.enclosurefx.application.command.UpdatePortOutletTerminationCommand;
import org.enclosurefx.application.command.UpdatePortWidthCommand;

/** Resolves user intentions to application-owned model operations. */
public final class CommandDispatcher {
  private static final Logger LOG = LogManager.getLogger(CommandDispatcher.class);
  private static final ModelTransformer TRANSFORMER = ModelTransformer.standard();
  private CommandDispatcher() {}

  public static Workspace execute(WorkspaceCommand command, Workspace workspace) {
    Objects.requireNonNull(command);
    Objects.requireNonNull(workspace);
    LOG.debug("Command dispatched: {}", command.getClass().getSimpleName());
    return switch (command) {
      case SetDesignSelectionCommand c -> workspace.withState(
          workspace.state().withDesignSelection(c.activeDesignId(), c.checkedDesignIds()));
      case SetWorkspacePreferencesCommand c -> workspace.withPreferences(c.preferences());
      case SetWindowBoundsCommand c -> workspace.withState(
          workspace.state().withWindowBounds(c.bounds()));
      case SetDesignColourCommand c -> workspace.withState(
          workspace.state().withDesignColour(c.designId(), c.colourSlot()));
      case SetDesignLineStyleCommand c -> workspace.withState(
          workspace.state().withDesignLineStyle(c.designId(), c.lineStyle()));
      case SetGraphMatrixCommand c -> workspace.withState(workspace.state().withGraphMatrix(c.matrix()));
      case SetGraphTypeCommand c -> workspace.withState(
          workspace.state().withGraphType(c.slotIndex(), c.graphType()));
      case AddDesignCommand c -> DesignCommandHandler.handle(c, workspace);
      case RemoveDesignCommand c -> DesignCommandHandler.handle(c, workspace);
      case UpdateDesignNameCommand c -> DesignCommandHandler.handle(c, workspace);
      case AddFilterCommand c -> FilterCommandHandler.handle(c, workspace);
      case RemoveFilterCommand c -> FilterCommandHandler.handle(c, workspace);
      case SetFilterEnabledCommand c -> FilterCommandHandler.handle(c, workspace);
      case UpdateFilterCommand c -> FilterCommandHandler.handle(c, workspace);
      case ChangeEnclosureTypeCommand c -> EnclosureCommandHandler.handle(c, workspace);
      case UpdateQaCommand c -> LossCommandHandler.handle(c, workspace);
      case UpdateQlCommand c -> LossCommandHandler.handle(c, workspace);
      case UpdateQpCommand c -> LossCommandHandler.handle(c, workspace);
      case org.enclosurefx.application.command.UpdateQbCommand c -> LossCommandHandler.handle(c, workspace);
      case org.enclosurefx.application.command.UpdateEnclosureLossModeCommand c -> LossCommandHandler.handle(c, workspace);
      case ConfigureDriverCommand c -> DriverCommandHandler.handle(c, workspace);
      case SelectDriverCommand c -> DriverCommandHandler.handle(c, workspace);
      case UpdateSignalCommand c -> SignalCommandHandler.handle(c, workspace);
      case UpdateEnclosureVolumeCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdateTuningCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortDiameterCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortGeometryCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortHeightCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortInletEndCorrectionCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortInletFlareRadiusCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortInletTerminationCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortInletWallCountCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortLengthCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortOutletEndCorrectionCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortOutletFlareRadiusCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortOutletTerminationCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      case UpdatePortWidthCommand c -> workspace.updateDesign(c.designId(), d -> TRANSFORMER.transform(c, d));
      default -> throw new IllegalArgumentException("Unsupported workspace command: " + command.getClass().getName());
    };
  }
}
