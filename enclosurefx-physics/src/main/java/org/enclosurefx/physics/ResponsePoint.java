package org.enclosurefx.physics;

import org.enclosurefx.domain.quantity.Frequency;

public interface ResponsePoint<V> {

  Frequency frequency();

  V value();

}
