package org.enclosurefx.ui.graph;

import java.util.List;
import java.util.Optional;
import org.enclosurefx.physics.CalculatedDesignResult;
import org.enclosurefx.physics.Response;
import org.enclosurefx.physics.ResponsePoint;

public interface GraphProvider<V, R extends Response<V, ? extends ResponsePoint<V>>> {

  Optional<GraphData> graphData(List<CalculatedDesignResult> designs);

}
