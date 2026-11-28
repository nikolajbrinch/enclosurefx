package org.enclosurefx.application.command;

import java.util.Objects;
import java.util.Optional;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.domain.port.PortGeometry;

/** Switch the port geometry, optionally restoring an editor-held configuration. */
public record UpdatePortGeometryCommand(
    LoudspeakerDesignId designId,
    Type geometry,
    Optional<PortGeometry> restore
) implements HistoryCommand {
  public enum Type { CIRCULAR, RECTANGULAR }

  public UpdatePortGeometryCommand(LoudspeakerDesignId designId, Type geometry) {
    this(designId, geometry, Optional.empty());
  }

  public UpdatePortGeometryCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(geometry);
    Objects.requireNonNull(restore);
  }
}
