package org.enclosurefx.application.transition;

import static org.enclosurefx.domain.parameter.Parameters.missing;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import org.enclosurefx.application.command.*;
import org.enclosurefx.domain.enclosure.VentedEnclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.port.*;

/** Dispatches command-specific atomic model transformations. */
public final class ModelTransformer {
  private static final ModelTransformer STANDARD = standardTransformer();
  private final Map<Class<? extends WorkspaceCommand>, ModelTransformationStrategy<?>> strategies;
  private final VentedDependencies dependencies = new VentedDependencies();

  public ModelTransformer(Iterable<? extends ModelTransformationStrategy<?>> strategies) {
    var registry = new HashMap<Class<? extends WorkspaceCommand>, ModelTransformationStrategy<?>>();
    for (var strategy : strategies) {
      if (registry.putIfAbsent(strategy.commandType(), strategy) != null)
        throw new IllegalArgumentException("Duplicate transformation strategy: " + strategy.commandType());
    }
    this.strategies = Map.copyOf(registry);
  }

  public static ModelTransformer standard() { return STANDARD; }

  public LoudspeakerDesign transform(WorkspaceCommand command, LoudspeakerDesign design) {
    Objects.requireNonNull(command);
    Objects.requireNonNull(design);
    var strategy = strategies.get(command.getClass());
    if (strategy == null)
      throw new IllegalArgumentException("No model transformation for " + command.getClass());
    return apply(strategy, command, design);
  }

  @SuppressWarnings("unchecked")
  private static <C extends WorkspaceCommand> LoudspeakerDesign apply(
      ModelTransformationStrategy<?> strategy, WorkspaceCommand command, LoudspeakerDesign design) {
    return ((ModelTransformationStrategy<C>) strategy).transform((C) command, design);
  }

  private static <C extends WorkspaceCommand> ModelTransformationStrategy<C> strategy(
      Class<C> type, BiFunction<C, LoudspeakerDesign, LoudspeakerDesign> operation) {
    return new ModelTransformationStrategy<>() {
      public Class<C> commandType() { return type; }
      public LoudspeakerDesign transform(C command, LoudspeakerDesign design) {
        return operation.apply(command, design);
      }
    };
  }

  private <C extends WorkspaceCommand> LoudspeakerDesign editPort(
      C command, LoudspeakerDesign design, BiFunction<C, Port, Port> change,
      boolean explicitLength, boolean terminationEdit) {
    var speaker = design.loudspeaker();
    if (!(speaker.enclosure() instanceof VentedEnclosure vented)) return design;
    var port = Objects.requireNonNull(change.apply(command, vented.port()));
    if (port.equals(vented.port())) return design;
    var updated = vented.withPort(port);
    updated = explicitLength
        ? dependencies.afterPortLengthEdit(updated)
        : terminationEdit ? dependencies.afterTerminationEdit(updated)
            : dependencies.afterIndirectEdit(updated);
    return design.withLoudspeaker(speaker.withEnclosure(updated));
  }

  private <C extends WorkspaceCommand> ModelTransformationStrategy<C> portStrategy(
      Class<C> type, BiFunction<C, Port, Port> operation) {
    return strategy(type, (command, design) -> editPort(command, design, operation, false, false));
  }

  private <C extends WorkspaceCommand> ModelTransformationStrategy<C> terminationStrategy(
      Class<C> type, BiFunction<C, Port, Port> operation) {
    return strategy(type, (command, design) -> editPort(command, design, operation, false, true));
  }

  private static ModelTransformer standardTransformer() {
    // Build once; registry selection can later be configured without changing the commands.
    var builder = new java.util.ArrayList<ModelTransformationStrategy<?>>();
    var t = new ModelTransformer(java.util.List.of());
    builder.add(strategy(UpdateEnclosureVolumeCommand.class, (c, d) -> {
      var speaker = d.loudspeaker();
      var enclosure = speaker.enclosure();
      if (enclosure.netVolume().equals(c.volume())) return d;
      var updated = enclosure.withNetVolume(c.volume());
      if (updated instanceof VentedEnclosure vented)
        updated = t.dependencies.afterIndirectEdit(vented);
      return d.withLoudspeaker(speaker.withEnclosure(updated));
    }));
    builder.add(strategy(UpdateTuningCommand.class, (c, d) -> {
      var speaker = d.loudspeaker();
      if (!(speaker.enclosure() instanceof VentedEnclosure vented)) return d;
      if (vented.tuning().equals(c.tuning())) return d;
      var updated = t.dependencies.afterTuningEdit(vented.withTuning(c.tuning()));
      return d.withLoudspeaker(speaker.withEnclosure(updated));
    }));
    builder.add(strategy(UpdatePortLengthCommand.class,
        (c, d) -> t.editPort(c, d, (cmd, port) -> port.withLength(cmd.length()), true, false)));
    builder.add(t.portStrategy(UpdatePortDiameterCommand.class, (c, p) ->
        p.geometry() instanceof CircularPortGeometry g ? p.withGeometry(g.withDiameter(c.diameter())) : p));
    builder.add(t.portStrategy(UpdatePortWidthCommand.class, (c, p) ->
        p.geometry() instanceof RectangularPortGeometry g ? p.withGeometry(g.withWidth(c.width())) : p));
    builder.add(t.portStrategy(UpdatePortHeightCommand.class, (c, p) ->
        p.geometry() instanceof RectangularPortGeometry g ? p.withGeometry(g.withHeight(c.height())) : p));
    builder.add(t.portStrategy(UpdatePortGeometryCommand.class, (c, p) -> {
      var next = switch (c.geometry()) {
        case CIRCULAR -> p.geometry() instanceof CircularPortGeometry
            ? p.geometry() : new CircularPortGeometry(missing());
        case RECTANGULAR -> p.geometry() instanceof RectangularPortGeometry
            ? p.geometry() : new RectangularPortGeometry(missing(), missing());
      };
      var restored = c.restore().filter(saved -> switch (c.geometry()) {
        case CIRCULAR -> saved instanceof CircularPortGeometry;
        case RECTANGULAR -> saved instanceof RectangularPortGeometry;
      });
      return p.withGeometry(restored.orElse(next));
    }));
    builder.add(t.terminationStrategy(UpdatePortInletEndCorrectionCommand.class, (c, p) -> switch (p.inlet()) {
      case FlaredTermination v -> p.withInletTermination(new FlaredTermination(v.flareRadius(), c.coefficient()));
      case WallAdjacentTermination v -> p.withInletTermination(new WallAdjacentTermination(v.wallCount(), c.coefficient()));
      case UserDefinedTermination ignored -> p.withInletTermination(new UserDefinedTermination(c.coefficient()));
      default -> p;
    }));
    builder.add(t.terminationStrategy(UpdatePortOutletEndCorrectionCommand.class, (c, p) -> switch (p.outlet()) {
      case FlaredTermination v -> p.withOutletTermination(new FlaredTermination(v.flareRadius(), c.coefficient()));
      case UserDefinedTermination ignored -> p.withOutletTermination(new UserDefinedTermination(c.coefficient()));
      default -> p;
    }));
    builder.add(t.terminationStrategy(UpdatePortInletFlareRadiusCommand.class, (c, p) ->
        p.inlet() instanceof FlaredTermination v
            ? p.withInletTermination(new FlaredTermination(c.radius(), v.endCorrectionCoefficient())) : p));
    builder.add(t.terminationStrategy(UpdatePortOutletFlareRadiusCommand.class, (c, p) ->
        p.outlet() instanceof FlaredTermination v
            ? p.withOutletTermination(new FlaredTermination(c.radius(), v.endCorrectionCoefficient())) : p));
    builder.add(t.terminationStrategy(UpdatePortInletWallCountCommand.class, (c, p) ->
        p.inlet() instanceof WallAdjacentTermination v
            ? p.withInletTermination(new WallAdjacentTermination(c.wallCount(), v.endCorrectionCoefficient())) : p));
    builder.add(t.terminationStrategy(UpdatePortInletTerminationCommand.class, (c, p) ->
        p.withInletTermination(c.inlet())));
    builder.add(t.terminationStrategy(UpdatePortOutletTerminationCommand.class, (c, p) ->
        p.withOutletTermination(c.outlet())));
    return new ModelTransformer(builder);
  }
}
