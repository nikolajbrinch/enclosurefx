package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.chart.NumberAxis;

public final class PowerGraph extends AbstractGraph {

  public PowerGraph() {
    var frequencyAxis = new LogarithmicAxis(
        MIN_FREQUENCY, MAX_FREQUENCY);

    frequencyAxis.setLabel(Messages.get("graph_power_graph_frequency_axis"));
    frequencyAxis.setMinorTickVisible(true);

    var powerAxis = new NumberAxis();
    powerAxis.setLabel(Messages.get("graph_power_graph_value_axis"));
    powerAxis.setAutoRanging(true);
    powerAxis.setForceZeroInRange(true);

    createChart(frequencyAxis, powerAxis);
  }
}
