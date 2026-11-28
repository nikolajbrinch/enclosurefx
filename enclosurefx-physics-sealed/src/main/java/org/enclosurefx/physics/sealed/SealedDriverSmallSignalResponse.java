package org.enclosurefx.physics.sealed;

import java.util.List;
import org.enclosurefx.physics.Response;

public record SealedDriverSmallSignalResponse(List<SealedDriverSmallSignalPoint> points) implements
    Response<SealedDriverSmallSignalState, SealedDriverSmallSignalPoint> {

}
