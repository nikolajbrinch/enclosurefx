package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Current;

public record CurrentResponse(List<CurrentResponsePoint> points) implements Response<Current, CurrentResponsePoint> {

}
