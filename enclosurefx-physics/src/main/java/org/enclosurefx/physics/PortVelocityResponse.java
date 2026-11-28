package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Velocity;

public record PortVelocityResponse(List<PortVelocityResponsePoint> points) implements Response<Velocity, PortVelocityResponsePoint> {

}
