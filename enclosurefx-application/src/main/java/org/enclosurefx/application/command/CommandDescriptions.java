package org.enclosurefx.application.command;

import java.util.Objects;

/** Stable, untranslated description keys for committed user intentions. */
public final class CommandDescriptions {
  private CommandDescriptions() {}

  public static String key(WorkspaceCommand command) {
    Objects.requireNonNull(command);
    return switch (command) {
      case SetWorkspacePreferencesCommand ignored -> "change_workspace_preferences";
      case SetDesignColourCommand ignored -> "change_design_colour";
      case SetDesignLineStyleCommand ignored -> "change_design_line_style";
      case SetGraphTypeCommand ignored -> "change_graph_type";
      case AddDesignCommand ignored -> "add_design";
      case RemoveDesignCommand ignored -> "remove_design";
      case UpdateDesignNameCommand ignored -> "rename_design";
      case ChangeEnclosureTypeCommand ignored -> "change_enclosure_type";
      case UpdateEnclosureVolumeCommand ignored -> "change_enclosure_volume";
      case UpdateTuningCommand ignored -> "change_tuning_frequency";
      case UpdateQaCommand ignored -> "change_qa";
      case UpdateQlCommand ignored -> "change_ql";
      case UpdateQpCommand ignored -> "change_qp";
      case UpdateQbCommand ignored -> "change_qb";
      case UpdateEnclosureLossModeCommand ignored -> "change_loss_mode";
      case UpdatePortGeometryCommand ignored -> "change_port_geometry";
      case UpdatePortWidthCommand ignored -> "change_port_width";
      case UpdatePortHeightCommand ignored -> "change_port_height";
      case UpdatePortDiameterCommand ignored -> "change_port_diameter";
      case UpdatePortLengthCommand ignored -> "change_port_length";
      case UpdatePortInletTerminationCommand ignored -> "change_port_inlet_termination";
      case UpdatePortOutletTerminationCommand ignored -> "change_port_outlet_termination";
      case UpdatePortInletEndCorrectionCommand ignored -> "change_port_inlet_end_correction";
      case UpdatePortOutletEndCorrectionCommand ignored -> "change_port_outlet_end_correction";
      case UpdatePortInletFlareRadiusCommand ignored -> "change_port_inlet_flare_radius";
      case UpdatePortOutletFlareRadiusCommand ignored -> "change_port_outlet_flare_radius";
      case UpdatePortInletWallCountCommand ignored -> "change_port_inlet_wall_count";
      case AddFilterCommand ignored -> "add_filter";
      case RemoveFilterCommand ignored -> "remove_filter";
      case UpdateFilterCommand ignored -> "change_filter";
      case SetFilterEnabledCommand ignored -> "toggle_filter";
      case SelectDriverCommand ignored -> "select_driver";
      case ConfigureDriverCommand ignored -> "configure_driver";
      case UpdateSignalCommand ignored -> "change_signal";
      default -> throw new IllegalArgumentException(
          "Missing history description for " + command.getClass().getName());
    };
  }
}
