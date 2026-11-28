package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.chart.NumberAxis;

public final class CurrentGraph extends AbstractGraph {

  public CurrentGraph() {
    var frequencyAxis = new LogarithmicAxis(
        MIN_FREQUENCY, MAX_FREQUENCY);

    frequencyAxis.setLabel(Messages.get("graph_current_graph_frequency_axis"));
    frequencyAxis.setMinorTickVisible(true);

    var currentAxis = new NumberAxis();
    currentAxis.setLabel(Messages.get("graph_current_graph_value_axis"));
    currentAxis.setAutoRanging(true);
    currentAxis.setForceZeroInRange(true);

    createChart(frequencyAxis, currentAxis);
  }
}
