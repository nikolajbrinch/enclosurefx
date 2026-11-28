package org.enclosurefx.ui.graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import org.enclosurefx.workspace.graph.GridPreferences;

/** Owns the layout of plot grid lines and markers in chart plot coordinates. */
public final class GridLineChart extends LineChart<Number, Number> {
  private final LogarithmicAxis frequencyAxis;
  private final NumberAxis valueAxis;
  private final List<Line> minorLines = new ArrayList<>();
  private final List<MarkerNodes> markers = new ArrayList<>();
  private GridPreferences grid = GridPreferences.defaults();
  private Function<GraphMarker, String> markerTooltip = marker ->
      "%s%n%.1f%n%.1f".formatted(marker.label(), marker.x(), marker.y());

  private record MarkerNodes(GraphMarker marker, Circle circle, Label label) {}

  public GridLineChart(LogarithmicAxis xAxis, NumberAxis yAxis) {
    super(xAxis, yAxis);
    frequencyAxis = xAxis;
    valueAxis = yAxis;
  }

  public void setGridPreferences(GridPreferences preferences) {
    grid = preferences;
    setVerticalGridLinesVisible(grid.xMajor());
    setHorizontalGridLinesVisible(grid.yMajor());
    requestChartLayout();
  }

  public void setMarkerTooltip(Function<GraphMarker, String> formatter) {
    markerTooltip = Objects.requireNonNull(formatter);
  }

  public void setMarkers(List<GraphMarker> values) {
    for (var marker : markers) {
      getPlotChildren().removeAll(marker.circle(), marker.label());
    }
    markers.clear();

    for (var value : values) {
      var circle = new Circle(2);
      circle.getStyleClass().add("graph-marker");
      circle.setManaged(false);

      var label = new Label(value.label());
      label.getStyleClass().add("graph-marker-label");
      label.setManaged(false);

      var tooltip = new Tooltip(markerTooltip.apply(value));
      tooltip.getStyleClass().add("graph-marker-tooltip");
      Tooltip.install(circle, tooltip);
      Tooltip.install(label, tooltip);

      markers.add(new MarkerNodes(value, circle, label));
      getPlotChildren().addAll(circle, label);
    }
    requestChartLayout();
  }

  @Override
  protected void layoutPlotChildren() {
    super.layoutPlotChildren();
    getPlotChildren().removeAll(minorLines);
    minorLines.clear();

    var width = frequencyAxis.getWidth();
    var height = valueAxis.getHeight();

    if (width > 0 && height > 0) {
      if (grid.xMinor()) {
        for (var tick : frequencyAxis.minorFrequencies()) {
          double x = frequencyAxis.getDisplayPosition(tick);
          addLine(x, 0, x, height);
        }
      }

      if (grid.yMinor()) {
        double lower = valueAxis.getLowerBound();
        double upper = valueAxis.getUpperBound();
        double step = valueAxis.getTickUnit();
        if (step > 0 && Double.isFinite(step)) {
          int divisions = Math.max(2, valueAxis.getMinorTickCount());
          for (int index = 0; index < 2000; index++) {
            double major = Math.floor(lower / step) * step + index * step;
            if (major > upper) {
              break;
            }
            for (int part = 1; part < divisions; part++) {
              double value = major + part * step / divisions;
              if (value <= lower || value >= upper) {
                continue;
              }
              double y = valueAxis.getDisplayPosition(value);
              addLine(0, y, width, y);
            }
          }
        }
      }
    }

    getPlotChildren().addAll(0, minorLines);

    for (var marker : markers) {
      var x = frequencyAxis.getDisplayPosition(marker.marker().x());
      var y = valueAxis.getDisplayPosition(marker.marker().y());
      boolean visible = Double.isFinite(x) && Double.isFinite(y)
          && frequencyAxis.isValueOnAxis(marker.marker().x())
          && valueAxis.isValueOnAxis(marker.marker().y());

      marker.circle().setVisible(visible);
      marker.label().setVisible(visible);
      if (visible) {
        marker.circle().setCenterX(x);
        marker.circle().setCenterY(y);
        marker.label().relocate(x - 20, y - 4);
      }
    }
  }

  private void addLine(double x1, double y1, double x2, double y2) {
    if (!Double.isFinite(x1) || !Double.isFinite(y1)
        || !Double.isFinite(x2) || !Double.isFinite(y2)) {
      return;
    }

    var line = new Line(x1, y1, x2, y2);
    line.getStyleClass().add("chart-minor-grid-line");
    line.setMouseTransparent(true);
    minorLines.add(line);
  }
}
