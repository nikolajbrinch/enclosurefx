package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Decibel;

public record FrequencyResponse(
    List<FrequencyResponsePoint> points
) implements Response<Decibel, FrequencyResponsePoint> {

}
