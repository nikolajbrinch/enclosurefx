package org.enclosurefx.ui.graph;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.graph.DesignColourPalette;
import org.enclosurefx.workspace.graph.DesignLineStyle;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.StackPane;
import org.enclosurefx.workspace.graph.AxisRange;
import org.enclosurefx.workspace.graph.GridPreferences;

public abstract class AbstractGraph {

  protected static final double MIN_FREQUENCY = 5;
  protected static final double MAX_FREQUENCY = 25_000;

  private GridLineChart chart;
  private StackPane root;
  private LogarithmicAxis xAxis;
  private NumberAxis yAxis;
  private GraphData data;
  private final Map<XYChart.Series<Number, Number>, LoudspeakerDesignId> designSeries = new IdentityHashMap<>();
  private Function<LoudspeakerDesignId, String> colourForDesign =
      id -> DesignColourPalette.COLOURS.get(DesignColourPalette.defaultIndex(id));
  private Function<LoudspeakerDesignId, DesignLineStyle> lineStyleForDesign = id -> DesignLineStyle.SOLID;
  private double designLineWidth = 1.0;
  private AxisRange xRange = AxisRange.auto();
  private AxisRange yRange = AxisRange.auto();

  protected LineChart<Number, Number> createChart(LogarithmicAxis xAxis, NumberAxis yAxis) {
    this.xAxis = xAxis;
    this.yAxis = yAxis;
    chart = new GridLineChart(xAxis, yAxis);
    chart.setMarkerTooltip(this::markerTooltip);
    chart.setAnimated(false);
    chart.setCreateSymbols(false);
    chart.setLegendVisible(false);

    root = new StackPane(chart);

    return chart;
  }

  protected LineChart<Number, Number> chart() {
    return chart;
  }

  public Node node() {
    return root;
  }

  public void setData(GraphData data) {
    clear();

    this.data = data;

    data.series().forEach(this::addSeries);
    data.referenceLines().forEach(this::addReferenceLine);

    applyRanges();

    chart.setMarkers(data.markers());
  }

  public void setDesignColourResolver(Function<LoudspeakerDesignId, String> resolver) {
    colourForDesign = java.util.Objects.requireNonNull(resolver);
    designSeries.forEach((series, id) -> styleSeries(series, id));
  }

  public void setDesignLineStyleResolver(Function<LoudspeakerDesignId, DesignLineStyle> resolver) {
    lineStyleForDesign = java.util.Objects.requireNonNull(resolver);
    designSeries.forEach((series, id) -> styleSeries(series, id));
  }

  public void setDesignLineWidth(double width) {
    if (!Double.isFinite(width) || width < 0.25 || width > 10.0) {
      throw new IllegalArgumentException("Invalid graph line width: " + width);
    }
    designLineWidth = width;
    designSeries.forEach(this::styleSeries);
  }

  private void styleSeries(XYChart.Series<Number, Number> series, LoudspeakerDesignId id) {
    if (id != null && series.getNode() != null) {
      var lineStyle = lineStyleForDesign.apply(id);
      var css = "-fx-stroke: " + colourForDesign.apply(id)
          + "; -fx-stroke-width: " + designLineWidth + ";";
      if (lineStyle != DesignLineStyle.SOLID) {
        css += " -fx-stroke-dash-array: " + lineStyle.dashArray() + ";";
      } else {
        css += " -fx-stroke-dash-array: null;";
      }
      series.getNode().setStyle(css);
    }
  }

  protected void addSeries(GraphSeries series) {
    var chartSeries = new XYChart.Series<Number, Number>();

    chartSeries.setName(series.name());
    if (series.designId() != null) {
      designSeries.put(chartSeries, series.designId());
      chartSeries.nodeProperty().addListener((observable, oldNode, newNode) ->
          styleSeries(chartSeries, series.designId()));
    }

    for (var point : series.points()) {
      chartSeries.getData().add(new XYChart.Data<>(point.x(), point.y()));
    }

    chart.getData().add(chartSeries);
    styleSeries(chartSeries, series.designId());
  }

  private void addReferenceLine(GraphReferenceLine referenceLine) {
    var series = new XYChart.Series<Number, Number>();

    series.setName(referenceLine.label());
    series.getData().add(new XYChart.Data<>(MIN_FREQUENCY, referenceLine.y()));
    series.getData().add(new XYChart.Data<>(MAX_FREQUENCY, referenceLine.y()));

    chart.getData().add(series);
  }

  public void setLegendVisible(boolean visible) {
    chart.setLegendVisible(visible);
  }

  public void clear() {
    data = null;

    chart.getData().clear();
    designSeries.clear();
    chart.setMarkers(java.util.List.of());
  }

  public void setGridPreferences(GridPreferences preferences) {
    chart.setGridPreferences(preferences);
  }

  public void setAxisRanges(AxisRange x, AxisRange y) {
    xRange = java.util.Objects.requireNonNull(x);
    yRange = java.util.Objects.requireNonNull(y);
    applyRanges();
  }

  private void applyRanges() {
    xAxis.setFrequencyBounds(
        xRange.isAuto() ? MIN_FREQUENCY : xRange.minimum(),
        xRange.isAuto() ? MAX_FREQUENCY : xRange.maximum());

    yAxis.setAutoRanging(yRange.isAuto());
    if (!yRange.isAuto()) {
      yAxis.setLowerBound(yRange.minimum());
      yAxis.setUpperBound(yRange.maximum());
      yAxis.setTickUnit((yRange.maximum() - yRange.minimum()) / 5.0);
    }
  }

  protected String markerTooltip(GraphMarker marker) {
    return "%s%n%.1f%n%.1f".formatted(marker.label(), marker.x(), marker.y());
  }

}
