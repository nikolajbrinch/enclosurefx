package org.enclosurefx.physics.sealed;

import java.util.List;
import org.enclosurefx.math.ComplexValue;
import org.enclosurefx.physics.Response;

public record SealedTransferFunctionResponse(List<SealedTransferFunctionPoint> points) implements
    Response<ComplexValue, SealedTransferFunctionPoint> {

}
