package org.enclosurefx.application.transition;

import org.enclosurefx.application.command.WorkspaceCommand;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;

/** Applies a command and its dependent parameter changes as one immutable transition. */
public interface ModelTransformationStrategy<C extends WorkspaceCommand> {
  Class<C> commandType();
  LoudspeakerDesign transform(C command, LoudspeakerDesign design);
}
