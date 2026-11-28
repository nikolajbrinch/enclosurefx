package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Time;

public record GroupDelayResponse(
    List<GroupDelayResponsePoint> points
) implements Response<Time, GroupDelayResponsePoint> {

}
