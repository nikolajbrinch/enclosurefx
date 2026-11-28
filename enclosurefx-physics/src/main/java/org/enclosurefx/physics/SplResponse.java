package org.enclosurefx.physics;

import java.util.List;
import org.enclosurefx.domain.quantity.Decibel;

public record SplResponse(
    List<SplResponsePoint> points
) implements Response<Decibel, SplResponsePoint> {

}
