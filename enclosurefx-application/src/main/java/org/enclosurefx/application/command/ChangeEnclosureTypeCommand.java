package org.enclosurefx.application.command;

import java.util.Objects;
import java.util.Optional;
import org.enclosurefx.domain.enclosure.Enclosure;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

/** Switch enclosure type, optionally restoring a previously selected editor configuration. */
public record ChangeEnclosureTypeCommand(
    LoudspeakerDesignId designId,
    Type type,
    Optional<Enclosure> restore
) implements HistoryCommand {
  public enum Type { SEALED, VENTED }

  public ChangeEnclosureTypeCommand(LoudspeakerDesignId designId, Type type) {
    this(designId, type, Optional.empty());
  }

  public ChangeEnclosureTypeCommand {
    Objects.requireNonNull(designId);
    Objects.requireNonNull(type);
    Objects.requireNonNull(restore);
  }
}
