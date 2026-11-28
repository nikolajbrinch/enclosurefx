package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.chart.NumberAxis;

public final class ExcursionGraph extends AbstractGraph {

  public ExcursionGraph() {
    var frequencyAxis = new LogarithmicAxis(MIN_FREQUENCY, MAX_FREQUENCY);

    frequencyAxis.setLabel(Messages.get("graph_excursion_graph_frequency_axis"));
    frequencyAxis.setMinorTickVisible(true);

    NumberAxis excursionAxis = new NumberAxis();
    excursionAxis.setForceZeroInRange(true);
    excursionAxis.setAutoRanging(true);
    excursionAxis.setLabel(Messages.get("graph_excursion_graph_value_axis"));

    createChart(frequencyAxis, excursionAxis);
  }

}
