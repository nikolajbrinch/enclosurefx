package org.enclosurefx.physics.vented;

import java.util.List;
import org.enclosurefx.physics.Response;

public record VentedSmallSignalResponse(List<VentedSmallSignalPoint> points) implements
    Response<VentedSmallSignalState, VentedSmallSignalPoint> {


}
