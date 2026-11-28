package org.enclosurefx.workspace;

import java.util.UUID;

public record WorkspaceId(UUID value) {

  public static WorkspaceId create() {
    return new WorkspaceId(UUID.randomUUID());
  }
}
