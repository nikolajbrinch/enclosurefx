package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Resistance;

public record ImpedanceResponse(List<ImpedanceResponsePoint> points) implements Response<Resistance, ImpedanceResponsePoint> {

}
