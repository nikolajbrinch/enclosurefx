package org.enclosurefx.physics.vented;

import java.util.List;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.physics.Response;

public record VentedTransferFunctionResponse(List<VentedTransferFunctionPoint> points) implements
    Response<ComplexValue, VentedTransferFunctionPoint> {

}
