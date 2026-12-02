package org.enclosurefx.ui.graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import org.enclosurefx.application.calculation.CalculationResultSet;
import org.enclosurefx.application.calculation.CalculationResultSet.Output;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.GraphPreferences;
import org.enclosurefx.workspace.graph.GraphMatrix;
import org.enclosurefx.workspace.WorkspaceState;

public final class GraphAreaController {

  private static final List<GraphType> DEFAULT_GRAPHS = List.of(
      GraphType.RESPONSE,
      GraphType.EXCURSION,
      GraphType.SPL,
      GraphType.IMPEDANCE,
      GraphType.GROUP_DELAY,
      GraphType.PORT_VELOCITY,
      GraphType.CURRENT,
      GraphType.POWER);

  private GraphPreferences graphPreferences = GraphPreferences.defaults();
  private WorkspaceState designAppearance = WorkspaceState.defaults();
  private double designLineWidth = 1.0;

  public void setDesignLineWidth(double width) {
    designLineWidth = width;
    for (var slot : graphSlots) {
      if (slot.binding() != null) slot.binding().graph().setDesignLineWidth(width);
    }
  }
  private java.util.List<String> graphPalette = org.enclosurefx.workspace.graph.DesignColourPalette.COLOURS;
  private java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> linePalette =
      org.enclosurefx.workspace.graph.DesignLineStyle.DEFAULT_PALETTE;

  public void setLinePalette(java.util.List<org.enclosurefx.workspace.graph.DesignLineStyle> palette) {
    linePalette = java.util.List.copyOf(palette);
    for (var slot : graphSlots) {
      if (slot.binding() != null) applyDesignAppearance(slot.binding().graph());
    }
  }

  public void setGraphPalette(java.util.List<String> palette) {
    graphPalette = java.util.List.copyOf(palette);
    for (var slot : graphSlots) {
      if (slot.binding() != null) applyDesignAppearance(slot.binding().graph());
    }
  }

  /** Restyle existing JavaFX paths; do not request a new graph calculation. */
  public void setDesignAppearance(WorkspaceState appearance) {
    designAppearance = Objects.requireNonNull(appearance);
    for (var slot : graphSlots) {
      if (slot.binding() != null) applyDesignAppearance(slot.binding().graph());
    }
  }

  private void applyDesignAppearance(AbstractGraph graph) {
    graph.setDesignLineWidth(designLineWidth);
    graph.setDesignColourResolver(id -> graphPalette.get(designAppearance.colourSlotFor(id).palettePosition()));
    graph.setDesignLineStyleResolver(id -> designAppearance.lineStyleFor(id));
  }

  public void setGraphPreferences(GraphPreferences preferences) {
    graphPreferences = Objects.requireNonNull(preferences);
    for (var slot : graphSlots) {
      applyAxisPreferences(slot);
    }
  }

  private void applyAxisPreferences(GraphSlot slot) {
    if (slot.type() == null || slot.binding() == null) {
      return;
    }
    var type = slot.type();
    slot.binding().graph().setAxisRanges(
        graphPreferences.x().forType(type),
        graphPreferences.y().forType(type));
    slot.binding().graph().setGridPreferences(graphPreferences.grid());
  }

  private GraphMatrix currentLayout = GraphMatrix.THREE_BY_TWO;

  private final List<GraphSlot> graphSlots = new ArrayList<>();

  @FXML
  private StackPane graphRoot;

  @FXML
  private StackPane graphContainer;

  @FXML
  private StackPane expandedGraphContainer;

  private GridPane graphGrid;

  private GraphRegistry graphRegistry;

  private GraphSlot expandedGraph;

  private BiConsumer<Integer, GraphType> onGraphTypeCommit;

  private CalculationResultSet calculationResults = CalculationResultSet.begin(List.of());

  @FXML
  private void initialize() {
    initializeLayout();

    for (var index = 0; index < DEFAULT_GRAPHS.size(); index++) {
      addSlot(index);
    }
  }

  private void initializeLayout() {
    graphGrid = loadLayout(currentLayout);
    graphContainer.getChildren().setAll(graphGrid);
  }

  private GridPane loadLayout(GraphMatrix layout) {
    var grid = new GridPane();
    for (int column = 0; column < layout.columns(); column++) {
      var constraint = new ColumnConstraints();
      constraint.setPercentWidth(100.0 / layout.columns());
      constraint.setHgrow(Priority.ALWAYS);
      grid.getColumnConstraints().add(constraint);
    }
    for (int row = 0; row < layout.rows(); row++) {
      var constraint = new RowConstraints();
      constraint.setPercentHeight(100.0 / layout.rows());
      constraint.setVgrow(Priority.ALWAYS);
      grid.getRowConstraints().add(constraint);
    }
    return grid;
  }

  private void addSlot(int index) {
    var pane = new GraphPane();
    var slot = new GraphSlot(pane);

    pane.setMaxSize(
        Double.MAX_VALUE,
        Double.MAX_VALUE);

    pane.setOnExpand(() -> toggleExpanded(slot));

    pane.setOnGraphTypeCommit(
        type -> {
          if (onGraphTypeCommit != null) {
            onGraphTypeCommit.accept(index, type);
          }
        });

    graphSlots.add(slot);

    placeGraph(graphGrid, slot, currentLayout);
  }

  public void setGraphRegistry(GraphRegistry registry) {
    this.graphRegistry = Objects.requireNonNull(registry);

    var availableTypes = List.of(GraphType.values());

    for (var slot : graphSlots) {
      slot.pane().setAvailableGraphTypes(availableTypes);
    }

    setGraphTypes(DEFAULT_GRAPHS);
  }

  public void setOnGraphTypeCommit(
      BiConsumer<Integer, GraphType> action) {

    onGraphTypeCommit = action;
  }

  public void setGraphTypes(List<GraphType> types) {
    if (graphRegistry == null) {
      throw new IllegalStateException(
          "Graph registry has not been configured");
    }

    if (types.size() != graphSlots.size()) {
      throw new IllegalArgumentException(
          "Expected " + graphSlots.size()
              + " graph types, got " + types.size());
    }

    for (var index = 0; index < graphSlots.size(); index++) {
      setGraphType(index, types.get(index));
    }
  }

  public void setGraphType(int index, GraphType type) {
    if (graphRegistry == null) {
      throw new IllegalStateException(
          "Graph registry has not been configured");
    }

    var slot = graphSlots.get(index);

    if (slot.type() == type) {
      return;
    }

    var binding = graphRegistry.create(type);

    slot.setBinding(type, binding);
    applyDesignAppearance(binding.graph());

    applyAxisPreferences(slot);

    binding.graph().setLegendVisible(
        slot == expandedGraph);

    refreshSlot(slot);
  }

  public void setLayout(GraphMatrix layout) {
    if (layout == currentLayout) {
      return;
    }

    applyLayout(layout);
  }

  public GraphMatrix getLayout() {
    return currentLayout;
  }

  private void applyLayout(GraphMatrix layout) {
    var newGrid = loadLayout(layout);

    showGrid();

    graphGrid.getChildren().clear();

    for (var index = 0;
        index < Math.min(layout.capacity(), graphSlots.size());
        index++) {

      placeGraph(newGrid, graphSlots.get(index), layout);
    }

    graphContainer.getChildren().setAll(newGrid);

    graphGrid = newGrid;
    currentLayout = layout;

    Platform.runLater(this::refresh);
  }

  private void placeGraph(
      GridPane grid,
      GraphSlot slot,
      GraphMatrix layout) {

    var index = graphSlots.indexOf(slot);

    if (index < 0 || index >= layout.capacity()) {
      return;
    }

    var column = index % layout.columns();
    var row = index / layout.columns();

    var pane = slot.pane();

    pane.getStyleClass().removeAll(
        "graph-right",
        "graph-bottom");

    if (column == layout.columns() - 1) {
      pane.getStyleClass().add("graph-right");
    }

    if (row == layout.rows() - 1) {
      pane.getStyleClass().add("graph-bottom");
    }

    GridPane.setHgrow(pane, Priority.ALWAYS);
    GridPane.setVgrow(pane, Priority.ALWAYS);

    grid.add(pane, column, row);
  }

  private void toggleExpanded(GraphSlot slot) {
    if (expandedGraph == slot) {
      showGrid();
    } else {
      showExpanded(slot);
    }

    Platform.runLater(this::refresh);
  }

  private void showExpanded(GraphSlot slot) {
    if (expandedGraph != null) {
      showGrid();
    }

    graphGrid.getChildren().remove(slot.pane());

    slot.pane().getStyleClass().removeAll(
        "graph-right",
        "graph-bottom");

    slot.pane().setLegendVisible(true);
    slot.pane().setExpanded(true);

    expandedGraphContainer.getChildren().setAll(slot.pane());

    graphGrid.setVisible(false);
    graphGrid.setManaged(false);

    expandedGraphContainer.setVisible(true);
    expandedGraphContainer.setManaged(true);

    expandedGraph = slot;
  }

  private void showGrid() {
    if (expandedGraph == null) {
      return;
    }

    expandedGraph.pane().setLegendVisible(false);
    expandedGraph.pane().setExpanded(false);

    expandedGraphContainer.getChildren().clear();

    restoreGraph(expandedGraph);

    expandedGraphContainer.setVisible(false);
    expandedGraphContainer.setManaged(false);

    graphGrid.setVisible(true);
    graphGrid.setManaged(true);

    expandedGraph = null;
  }

  private void restoreGraph(GraphSlot slot) {
    if (!graphGrid.getChildren().contains(slot.pane())) {
      placeGraph(graphGrid, slot, currentLayout);
    }
  }

  /** Bind the current results and their validity together, avoiding stale UI state. */
  public void setCalculationResults(CalculationResultSet results, boolean refresh) {
    calculationResults = Objects.requireNonNull(results);
    if (refresh) {
      refresh();
    }
  }

  public void refreshGraphType(GraphType type) {
    for (var index = 0;
        index < Math.min(currentLayout.capacity(), graphSlots.size());
        index++) {

      var slot = graphSlots.get(index);

      if (slot.type() == type) {
        refreshSlot(slot);
      }
    }
  }

  private void refresh() {
    if (expandedGraph != null) {
      refreshSlot(expandedGraph);
      return;
    }

    for (var index = 0;
        index < Math.min(currentLayout.capacity(), graphSlots.size());
        index++) {

      refreshSlot(graphSlots.get(index));
    }
  }

  private static Output outputFor(GraphType type) {
    return switch (type) {
      case RESPONSE -> Output.RESPONSE;
      case IMPEDANCE -> Output.IMPEDANCE;
      case CURRENT -> Output.CURRENT;
      case POWER -> Output.POWER;
      case EXCURSION -> Output.EXCURSION;
      case SPL -> Output.SPL;
      case GROUP_DELAY -> Output.GROUP_DELAY;
      case PORT_VELOCITY -> Output.PORT_VELOCITY;
    };
  }

  private void refreshSlot(GraphSlot slot) {
    var binding = slot.binding();

    if (binding == null) {
      return;
    }

    var graph = binding.graph();
    var pane = slot.pane();
    pane.setCalculationFailed(calculationResults.hasFailure(outputFor(slot.type())));
    var calculatedDesigns = calculationResults.results();

    if (calculatedDesigns.isEmpty()) {
      graph.clear();
      pane.clearMetrics();
      return;
    }

    var graphData = binding.graphData(calculatedDesigns)
        .orElse(null);

    if (graphData == null) {
      graph.clear();
      pane.clearMetrics();
      return;
    }

    graph.setData(graphData);

    if (graphData.metrics() != null) {
      pane.setMetrics(graphData.metrics());
    } else {
      pane.clearMetrics();
    }
  }
}
