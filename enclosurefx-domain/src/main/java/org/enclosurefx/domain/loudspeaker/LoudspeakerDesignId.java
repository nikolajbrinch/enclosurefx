package org.enclosurefx.domain.loudspeaker;

import java.util.UUID;

public record LoudspeakerDesignId(UUID value) {

  public static LoudspeakerDesignId create() {
    return new LoudspeakerDesignId(UUID.randomUUID());
  }
}
