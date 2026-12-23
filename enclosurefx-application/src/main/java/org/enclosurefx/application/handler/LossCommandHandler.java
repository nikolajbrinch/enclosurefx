package org.enclosurefx.application.handler;

import java.util.Objects;
import org.enclosurefx.application.command.UpdateQaCommand;
import org.enclosurefx.application.command.UpdateQlCommand;
import org.enclosurefx.application.command.UpdateQpCommand;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.parameter.SuppliedValue;
import org.enclosurefx.domain.parameter.Parameters;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.workspace.Workspace;

public final class LossCommandHandler {
 private LossCommandHandler() {}
  public static Workspace handle(UpdateQaCommand command, Workspace workspace) {
    var designId = command.designId();
    var qa = command.qa();

    return workspace.updateDesign(designId, design -> {
          var speaker = design.loudspeaker();
          var enclosure = speaker.enclosure();
          return design.withLoudspeaker(speaker.withEnclosure(
              enclosure.withLosses(enclosure.losses().withQa(qa))));
        });
  
  }

  public static Workspace handle(UpdateQlCommand command, Workspace workspace) {
    var designId = command.designId();
    var ql = command.ql();

    return workspace.updateDesign(designId, design -> {
      var enclosure = design.loudspeaker().enclosure();
      return design.withLoudspeaker(design.loudspeaker().withEnclosure(enclosure.withLosses(enclosure.losses().withQl(ql))));
    });
  
  }

  public static Workspace handle(org.enclosurefx.application.command.UpdateQbCommand command, Workspace workspace) {
    return workspace.updateDesign(command.designId(), design -> {
      var speaker = design.loudspeaker();
      var enclosure = speaker.enclosure();
      return design.withLoudspeaker(speaker.withEnclosure(
          enclosure.withLosses(enclosure.losses().withQb(command.qb()))));
    });
  }

  public static Workspace handle(org.enclosurefx.application.command.UpdateEnclosureLossModeCommand command,
      Workspace workspace) {
    return workspace.updateDesign(command.designId(), design -> {
      var speaker = design.loudspeaker();
      var enclosure = speaker.enclosure();
      var losses = enclosure.losses();
      // A single undoable mode change can seed Qb from the current
      // detailed model. Never overwrite an explicitly supplied Qb.
      if (command.mode() == org.enclosurefx.domain.enclosure.EnclosureLossMode.COMBINED
          && !(losses.qb() instanceof SuppliedValue<?>)) {
        var qp = enclosure instanceof VentedEnclosure vented
            ? vented.qp()
            : org.enclosurefx.domain.parameter.Parameters.<QFactor>missing();
        // Legacy detailed projects may contain invalid or zero Q values.
        // In that case leave Qb empty so the inspector requests a valid
        // combined value, rather than failing an otherwise reversible switch.
        try {
          var equivalent = losses.detailedEquivalentQb(qp);
          losses = losses.withQb(equivalent
              .<ParameterValue<QFactor>>map(Parameters::calculated)
              .orElseGet(Parameters::missing));
        } catch (ArithmeticException | IllegalArgumentException invalidDetailedLoss) {
          // Never reuse a stale calculated Qb when the detailed inputs are invalid.
          losses = losses.withQb(Parameters.missing());
        }
      }
      return design.withLoudspeaker(speaker.withEnclosure(
          enclosure.withLosses(losses.withMode(command.mode()))));
    });
  }

  public static Workspace handle(UpdateQpCommand command, Workspace workspace) {
    var designId = command.designId();
    var qp = command.qp();

    return workspace.updateDesign(designId, design -> {
      var speaker = design.loudspeaker();
      if (!(speaker.enclosure() instanceof VentedEnclosure vented)) return design;
      return design.withLoudspeaker(speaker.withEnclosure(vented.withQp(qp)));
    });
  
  }
}
