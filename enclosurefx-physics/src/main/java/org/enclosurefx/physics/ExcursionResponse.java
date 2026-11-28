package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Length;

public record ExcursionResponse(List<ExcursionResponsePoint> points) implements Response<Length, ExcursionResponsePoint> {


}
