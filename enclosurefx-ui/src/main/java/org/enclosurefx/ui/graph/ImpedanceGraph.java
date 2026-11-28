package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.chart.NumberAxis;

public final class ImpedanceGraph extends AbstractGraph {

  public ImpedanceGraph() {
    var frequencyAxis = new LogarithmicAxis(MIN_FREQUENCY, MAX_FREQUENCY);

    frequencyAxis.setLabel(Messages.get("graph_impedance_graph_frequency_axis"));
    frequencyAxis.setMinorTickVisible(true);

    var impedanceAxis = new NumberAxis();
    impedanceAxis.setLabel(Messages.get("graph_impedance_graph_value_axis"));
    impedanceAxis.setAutoRanging(true);
    impedanceAxis.setForceZeroInRange(true);

    createChart(frequencyAxis, impedanceAxis);
  }

}
