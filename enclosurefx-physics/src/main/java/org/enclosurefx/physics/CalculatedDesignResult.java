package org.enclosurefx.physics;

import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;

public record CalculatedDesignResult(LoudspeakerDesignId designId, String name,
                                     CalculatedDesign calculatedDesign) {

}
