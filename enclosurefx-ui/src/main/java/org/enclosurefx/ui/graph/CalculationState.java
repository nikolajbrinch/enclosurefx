package org.enclosurefx.ui.graph;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import org.enclosurefx.physics.CalculatedDesign;

public final class CalculationState {

  private final ReadOnlyObjectWrapper<CalculatedDesign> calculatedDesign = new ReadOnlyObjectWrapper<>(CalculatedDesign.empty());

  public ReadOnlyObjectProperty<CalculatedDesign> calculatedDesignProperty() {
    return calculatedDesign.getReadOnlyProperty();
  }

  public CalculatedDesign calculatedDesign() {
    return calculatedDesign.get();
  }

  public void update(CalculatedDesign calculatedDesign) {
    this.calculatedDesign.set(calculatedDesign);
  }

  public void clear() {
    update(CalculatedDesign.empty());
  }
}
