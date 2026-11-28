package org.enclosurefx.ui.graph;

import org.enclosurefx.ui.i18n.Messages;

import javafx.scene.chart.NumberAxis;

public final class SplGraph extends AbstractGraph {

  public SplGraph() {
    var frequencyAxis = new LogarithmicAxis(MIN_FREQUENCY, MAX_FREQUENCY);

    frequencyAxis.setLabel(Messages.get("graph_spl_graph_frequency_axis"));
    frequencyAxis.setMinorTickVisible(true);

    var magnitudeAxis = new NumberAxis();
    magnitudeAxis.setLabel(Messages.get("graph_spl_graph_value_axis"));
    magnitudeAxis.setAutoRanging(true);
    magnitudeAxis.setForceZeroInRange(true);

    createChart(frequencyAxis, magnitudeAxis);
  }

  @Override
  protected String markerTooltip(GraphMarker marker) {
    return Messages.get("graph_spl_marker_tooltip", marker.label(), marker.x(), marker.y());
  }
}
