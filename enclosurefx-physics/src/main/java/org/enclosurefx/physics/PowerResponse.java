package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Power;

public record PowerResponse(List<PowerResponsePoint> points) implements Response<Power, PowerResponsePoint> {

}
