package org.enclosurefx.ui.graph;

import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.ui.i18n.Messages;

public final class GraphPane extends VBox {

  private static final double METRICS_GAP = 20.0;

  private AbstractGraph graph;
  private GraphType graphType;

  private final MenuButton graphSelector;
  private final Button expandButton;
  private final Label metricsLabel;
  private final Label calculationFailureLabel;
  private final StackPane toolbar;

  private GraphMetrics metrics;

  private Consumer<GraphType> onGraphTypeCommit;

  public GraphPane() {

    graphSelector = new MenuButton();
    graphSelector.getStyleClass().add("graph-title");

    StackPane.setAlignment(
        graphSelector,
        Pos.CENTER_LEFT);

    metricsLabel = new Label();
    metricsLabel.getStyleClass().add("graph-metrics");
    metricsLabel.setVisible(false);
    metricsLabel.setManaged(false);

    StackPane.setAlignment(
        metricsLabel,
        Pos.CENTER);

    expandButton = new Button("⛶");
    expandButton.getStyleClass().add("graph-toolbar-button");
    expandButton.getStyleClass().add("icon-button");

    StackPane.setAlignment(expandButton, Pos.CENTER_RIGHT);
    toolbar = new StackPane(graphSelector, metricsLabel, expandButton);

    toolbar.getStyleClass().add("graph-toolbar");

    calculationFailureLabel = new Label(Messages.get("graph_calculation_failed"));
    calculationFailureLabel.getStyleClass().add("graph-calculation-error");
    calculationFailureLabel.setVisible(false);
    calculationFailureLabel.setManaged(false);

    getChildren().addAll(toolbar, calculationFailureLabel);

    setPadding(new Insets(4, 4, 4, 4));
    getStyleClass().add("graph-pane");

    toolbar.widthProperty().addListener(
        (observable, oldValue, newValue) -> updateMetricsText());
  }

  public void setAvailableGraphTypes(List<GraphType> types) {
    graphSelector.getItems().clear();

    for (var type : types) {
      var item = new MenuItem(Messages.get("graph_type_" + type.name().toLowerCase(java.util.Locale.ROOT)));

      item.setOnAction(event -> {
        if (type != graphType && onGraphTypeCommit != null) {
          onGraphTypeCommit.accept(type);
        }
      });

      graphSelector.getItems().add(item);
    }
  }

  public void setOnGraphTypeCommit(Consumer<GraphType> action) {
    onGraphTypeCommit = action;
  }

  public void setGraph(GraphType type, AbstractGraph graph) {
    if (this.graph != null) {
      getChildren().remove(this.graph.node());
    }

    this.graphType = type;
    this.graph = graph;

    graphSelector.setText(Messages.get("graph_type_" + type.name().toLowerCase(java.util.Locale.ROOT)));

    var node = graph.node();

    getChildren().add(node);

    VBox.setVgrow(node, Priority.ALWAYS);

    if (node instanceof Region region) {
      region.setMaxSize(
          Double.MAX_VALUE,
          Double.MAX_VALUE);
    }

    clearMetrics();
  }

  public GraphType graphType() {
    return graphType;
  }

  public AbstractGraph graph() {
    return graph;
  }

  public void setMetrics(GraphMetrics metrics) {
    this.metrics = metrics;

    metricsLabel.setVisible(true);
    metricsLabel.setManaged(true);

    updateMetricsText();
  }

  public void clearMetrics() {
    metrics = null;

    metricsLabel.setText("");
    metricsLabel.setVisible(false);
    metricsLabel.setManaged(false);
  }

  /** Show a nonblocking warning when any design's calculation for this graph failed. */
  public void setCalculationFailed(boolean failed) {
    calculationFailureLabel.setVisible(failed);
    calculationFailureLabel.setManaged(failed);
  }

  public void setExpanded(boolean expanded) {
    // Metrics use the long representation in both modes.
  }

  public void setOnExpand(Runnable action) {
    expandButton.setOnAction(event -> action.run());
  }

  public void setLegendVisible(boolean visible) {
    if (graph != null) {
      graph.setLegendVisible(visible);
    }
  }

  private void updateMetricsText() {
    if (metrics == null || toolbar.getWidth() <= 0) {
      return;
    }

    double center = toolbar.getWidth() / 2.0;

    double leftBoundary =
        graphSelector.getWidth() + METRICS_GAP;

    double rightBoundary =
        toolbar.getWidth()
            - expandButton.getWidth()
            - METRICS_GAP;

    double availableWidth = 2.0 * Math.max(
        0,
        Math.min(
            center - leftBoundary,
            rightBoundary - center));

    String longText = metrics.longText();

    metricsLabel.setText(
        textWidth(longText, metricsLabel.getFont()) <= availableWidth
            ? longText
            : metrics.shortText());
  }

  private static double textWidth(String value, Font font) {
    Text text = new Text(value);
    text.setFont(font);
    return text.getLayoutBounds().getWidth();
  }
}
