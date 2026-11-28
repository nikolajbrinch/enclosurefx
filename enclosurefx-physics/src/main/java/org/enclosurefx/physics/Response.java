package org.enclosurefx.physics;

import java.util.List;

public interface Response<V, R extends ResponsePoint<V>> {

  List<R> points();

}
