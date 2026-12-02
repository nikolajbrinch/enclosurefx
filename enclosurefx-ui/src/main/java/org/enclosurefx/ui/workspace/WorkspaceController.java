package org.enclosurefx.ui.workspace;

import java.util.ArrayList;
import java.util.concurrent.CancellationException;
import java.util.concurrent.RejectedExecutionException;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.stage.Window;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import org.enclosurefx.application.settings.ApplicationSettingsService;
import org.enclosurefx.application.settings.ApplicationPreferences;
import org.enclosurefx.application.settings.CalculationPrecision;
import org.enclosurefx.application.calculation.CalculationGeneration;
import org.enclosurefx.application.calculation.DesignCalculator;
import org.enclosurefx.application.calculation.CalculationResultSet;
import org.enclosurefx.application.calculation.CalculationResultSet.Output;
import org.enclosurefx.application.calculation.PrecisionStrategies;
import org.enclosurefx.application.workspace.WorkspaceSession;
import org.enclosurefx.workspace.WorkspaceState;
import org.enclosurefx.kernel.Execution;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.physics.CalculatedDesign;
import org.enclosurefx.physics.calculations.DesignCalculation;
import org.enclosurefx.ui.actions.ApplicationActions;
import org.enclosurefx.ui.actions.DefaultDesignActions;
import org.enclosurefx.ui.actions.EditActions;
import org.enclosurefx.ui.actions.WindowActions;
import org.enclosurefx.ui.actions.WorkspaceActions;
import org.enclosurefx.ui.design.DesignInspectorController;
import org.enclosurefx.ui.design.DesignSelectionPanelController;
import org.enclosurefx.ui.graph.CurrentGraph;
import org.enclosurefx.ui.graph.CurrentGraphProvider;
import org.enclosurefx.ui.graph.ExcursionGraph;
import org.enclosurefx.ui.graph.ExcursionGraphProvider;
import org.enclosurefx.ui.graph.GraphAreaController;
import org.enclosurefx.ui.graph.GraphBinding;
import org.enclosurefx.ui.graph.GraphRegistry;
import org.enclosurefx.ui.graph.GroupDelayGraph;
import org.enclosurefx.ui.graph.GroupDelayGraphProvider;
import org.enclosurefx.ui.graph.ImpedanceGraph;
import org.enclosurefx.ui.graph.ImpedanceGraphProvider;
import org.enclosurefx.ui.graph.PortVelocityGraph;
import org.enclosurefx.ui.graph.PortVelocityGraphProvider;
import org.enclosurefx.ui.graph.PowerGraph;
import org.enclosurefx.ui.graph.PowerGraphProvider;
import org.enclosurefx.ui.graph.ResponseGraph;
import org.enclosurefx.ui.graph.ResponseGraphProvider;
import org.enclosurefx.ui.graph.SplGraph;
import org.enclosurefx.ui.graph.SplGraphProvider;
import org.enclosurefx.ui.menu.MenuBarController;
import org.enclosurefx.ui.settings.WorkspaceSettingsDialog;
import org.enclosurefx.ui.menu.MenuBarConfigurer;
import org.enclosurefx.ui.window.DialogWindowManager;
import org.enclosurefx.workspace.graph.GraphType;
import org.enclosurefx.workspace.graph.GraphMatrix;
import org.enclosurefx.workspace.graph.GraphPreferences;

public final class WorkspaceController {

  private static final Logger LOG = LogManager.getLogger(WorkspaceController.class);

  @FXML
  private MenuBarController menuBarController;

  @FXML
  private DesignInspectorController designInspectorController;

  @FXML
  private GraphAreaController graphAreaController;

  @FXML
  private DesignSelectionPanelController designSelectionPanelController;

  private Kernel kernel;

  private DesignCalculator calculator;
  private CalculationPrecision calculationPrecision = CalculationPrecision.FAST;
  private final List<DesignCalculation> activeCalculations = new ArrayList<>();

  private WorkspaceSession workspaceSession;

  private CalculationResultSet calculationResults = CalculationResultSet.begin(List.of());

  private final CalculationGeneration calculationGeneration = new CalculationGeneration();

  @FXML
  private void initialize() {
    var evaluator = new DoubleEvaluator();

    graphAreaController.setGraphRegistry(createGraphRegistry(evaluator));

    /*
     * User changes are committed to WorkspaceState.
     *
     * The view is subsequently refreshed from the updated state.
     */
    graphAreaController.setOnGraphTypeCommit(this::commitGraphType);
    menuBarController.setOnGraphMatrixCommit(this::commitGraphMatrix);

    designSelectionPanelController.selectedDesignProperty().addListener(
        (observable, oldDesign, newDesign) ->
            designInspectorController.setDesign(newDesign));

    designSelectionPanelController.setOnDesignUpdated(updatedDesign -> {
      designInspectorController.setDesign(updatedDesign);
      calculateDesigns();
    });

    designSelectionPanelController.setOnGraphedDesignsChanged(
        this::calculateDesigns);
    designSelectionPanelController.setOnHistoryChanged(this::refreshHistoryAvailability);
    designSelectionPanelController.setOnAppearanceChanged(() ->
        graphAreaController.setDesignAppearance(workspaceSession.state()));

    var selectedDesign =
        designSelectionPanelController.selectedDesignProperty().get();

    designInspectorController.setDesign(selectedDesign);
  }

  private GraphRegistry createGraphRegistry(DoubleEvaluator evaluator) {
    var registry = new GraphRegistry();

    var responseProvider = new ResponseGraphProvider<>(evaluator);
    var excursionProvider = new ExcursionGraphProvider<>(evaluator);
    var splProvider = new SplGraphProvider<>(evaluator);
    var impedanceProvider = new ImpedanceGraphProvider<>(evaluator);
    var groupDelayProvider = new GroupDelayGraphProvider<>(evaluator);
    var portVelocityProvider = new PortVelocityGraphProvider<>(evaluator);
    var currentProvider = new CurrentGraphProvider<>(evaluator);
    var powerProvider = new PowerGraphProvider<>(evaluator);

    registry.register(
        GraphType.RESPONSE,
        () -> new GraphBinding(
            new ResponseGraph(),
            responseProvider::graphData));

    registry.register(
        GraphType.EXCURSION,
        () -> new GraphBinding(
            new ExcursionGraph(),
            excursionProvider::graphData));

    registry.register(
        GraphType.SPL,
        () -> new GraphBinding(
            new SplGraph(),
            splProvider::graphData));

    registry.register(
        GraphType.IMPEDANCE,
        () -> new GraphBinding(
            new ImpedanceGraph(),
            impedanceProvider::graphData));

    registry.register(
        GraphType.GROUP_DELAY,
        () -> new GraphBinding(
            new GroupDelayGraph(),
            groupDelayProvider::graphData));

    registry.register(
        GraphType.PORT_VELOCITY,
        () -> new GraphBinding(
            new PortVelocityGraph(),
            portVelocityProvider::graphData));

    registry.register(
        GraphType.CURRENT,
        () -> new GraphBinding(
            new CurrentGraph(),
            currentProvider::graphData));

    registry.register(
        GraphType.POWER,
        () -> new GraphBinding(
            new PowerGraph(),
            powerProvider::graphData));

    return registry;
  }

  /** Bind the shared kernel before assigning the workspace session. */
  public void setKernel(Kernel kernel) {
    if (this.kernel != null) {
      throw new IllegalStateException("Kernel is already configured");
    }
    this.kernel = java.util.Objects.requireNonNull(kernel);
    calculator = PrecisionStrategies.create(calculationPrecision, kernel);
  }

  /**
   * Change numeric backend without changing the workspace model or undo history.
   * Previous asynchronous completions are ignored by their generation token.
   */
  public void setCalculationPrecision(CalculationPrecision precision) {
    java.util.Objects.requireNonNull(precision);
    if (precision == calculationPrecision) {
      return;
    }
    calculationGeneration.next();
    cancelActiveCalculations();
    calculationPrecision = precision;
    calculator = PrecisionStrategies.create(precision, kernel);
    calculationResults = CalculationResultSet.begin(List.of());
    graphAreaController.setCalculationResults(calculationResults, true);
    if (workspaceSession != null) {
      calculateDesigns();
    }
  }

  private void cancelActiveCalculations() {
    for (var calculation : activeCalculations) {
      calculation.cancel();
    }
    activeCalculations.clear();
  }

  /** Apply app-wide palettes without changing workspace data or recalculating physics. */
  public void setGraphPalettes(ApplicationPreferences preferences) {
    graphAreaController.setDesignLineWidth(preferences.graphLineWidth());
    designSelectionPanelController.setGraphPalette(preferences.graphPalette());
    designSelectionPanelController.setLinePalette(preferences.linePalette());
    graphAreaController.setGraphPalette(preferences.graphPalette());
    graphAreaController.setLinePalette(preferences.linePalette());
  }

  /*
   * Workspace lifecycle
   */

  public void setWorkspaceMenuOpen(boolean open) {
    menuBarController.setWorkspaceOpen(open);
  }

  public void setWorkspaceSession(WorkspaceSession workspaceSession) {
    java.util.Objects.requireNonNull(calculator, "kernel not set");
    this.workspaceSession = workspaceSession;

    designSelectionPanelController.setWorkspaceSession(workspaceSession);
    graphAreaController.setDesignAppearance(workspaceSession.state());
    refreshHistoryAvailability();
    menuBarController.setWorkspaceOpen(workspaceSession != null);

    if (workspaceSession == null) {
      graphAreaController.setGraphTypes(
          WorkspaceState.defaults().graphTypes());
      graphAreaController.setLayout(GraphMatrix.THREE_BY_TWO);
      menuBarController.setGraphMatrix(GraphMatrix.THREE_BY_TWO);
      graphAreaController.setGraphPreferences(GraphPreferences.defaults());
      return;
    }

    refreshGraphState();
    graphAreaController.setGraphPreferences(workspaceSession.preferences().graphs());

    // Restoring an already-valid selection does not emit a state-change event.
    // A newly loaded workspace must nevertheless calculate its visible graphs.
    calculateDesigns();
  }

  private void refreshHistoryAvailability() {
    menuBarController.setHistoryAvailability(
        workspaceSession == null ? java.util.Optional.empty() : workspaceSession.undoDescriptionKey(),
        workspaceSession == null ? java.util.Optional.empty() : workspaceSession.redoDescriptionKey());
  }

  public void refreshAfterHistoryNavigation() {
    designSelectionPanelController.refreshAfterHistoryNavigation();
    graphAreaController.setDesignAppearance(workspaceSession.state());
    refreshGraphState();
    graphAreaController.setGraphPreferences(workspaceSession.preferences().graphs());
    refreshHistoryAvailability();
  }

  /*
   * Graph state
   */

  private void commitGraphPreferences(GraphPreferences preferences) {
    if (workspaceSession == null) {
      return;
    }
    workspaceSession.updatePreferences(workspaceSession.preferences().withGraphs(preferences));
    graphAreaController.setGraphPreferences(workspaceSession.preferences().graphs());
    refreshHistoryAvailability();
  }

  private void commitGraphMatrix(GraphMatrix matrix) {
    if (workspaceSession == null) return;
    if (workspaceSession.execute(new org.enclosurefx.application.command.SetGraphMatrixCommand(matrix))) {
      graphAreaController.setLayout(matrix);
      menuBarController.setGraphMatrix(matrix);
    }
  }

  private void commitGraphType(int slotIndex, GraphType type) {
    if (workspaceSession == null) {
      return;
    }
    if (workspaceSession.execute(new org.enclosurefx.application.command.SetGraphTypeCommand(slotIndex, type))) {
      refreshGraphState();
      refreshHistoryAvailability();
    }
  }

  private void refreshGraphState() {
    if (workspaceSession == null) {
      return;
    }

    graphAreaController.setGraphTypes(
        workspaceSession.state().graphTypes());
    graphAreaController.setLayout(workspaceSession.state().graphMatrix());
    menuBarController.setGraphMatrix(workspaceSession.state().graphMatrix());
  }

  /*
   * Design actions
   */

  public void configureDesignActions(
      DriverService driverService,
      DialogWindowManager dialogWindowManager,
      Window owner) {

    designInspectorController.setDesignActions(
        new DefaultDesignActions(
            designSelectionPanelController,
            driverService,
            dialogWindowManager,
            () -> owner));
  }

  public void commitPendingEdits() {
    designInspectorController.commitPendingEdits();
  }

  /** Stop background calculations when this window is closed or repurposed. */
  public void dispose() {
    calculationGeneration.next();
    cancelActiveCalculations();
    // The application owns the shared kernel; other workspaces may still use it.
  }

  /*
   * Menu
   */

  public void configureMenuBar(
      WorkspaceActions workspaceActions,
      EditActions editActions,
      WindowActions windowActions,
      ApplicationSettingsService applicationSettingsService,
      ApplicationActions applicationActions, DialogWindowManager dialogWindowManager, MenuBarConfigurer menuBarConfigurer) {

    menuBarController.setOnWorkspacePreferences(() -> {
      if (workspaceSession != null) {
        var owner = (javafx.stage.Stage) menuBarController.menuBar().getScene().getWindow();
        WorkspaceSettingsDialog.show(owner, dialogWindowManager,
            workspaceSession.preferences().graphs(), this::commitGraphPreferences);
      }
    });
    menuBarController.configure(
        workspaceActions,
        editActions,
        windowActions,
        applicationActions,
        applicationSettingsService,
        menuBarConfigurer);
  }

  /*
   * Calculations
   */

  private void calculateDesigns() {
    var generation = calculationGeneration.next();
    cancelActiveCalculations();

    var designs = designSelectionPanelController.graphedDesigns();
    /*
     * A new generation always begins without results from an old design
     * configuration. Reusing the previous curves without a validity marker
     * can silently display wrong engineering results when input is removed.
     *
     * Until explicitly stale curves can be represented in the graph model,
     * clear them immediately; asynchronous results will progressively fill
     * only the current generation.
     */
    calculationResults = CalculationResultSet.begin(designs.stream()
        .map(design -> new CalculationResultSet.DesignRef(
            design.id(), design.loudspeaker().name()))
        .toList());
    graphAreaController.setCalculationResults(calculationResults, true);

    for (int index = 0; index < designs.size(); index++) {
      var design = designs.get(index);

      DesignCalculation calculation;
      try {
        calculation = calculator.calculate(design);
      } catch (RuntimeException failure) {
        LOG.error("Calculation setup failed for design {} in generation {} (precision {})",
            design.id(), generation, calculationPrecision, failure);
        calculationResults = calculationResults.failedDesign(index);
        // Continue processing other designs; failed outputs remain visible as errors.
        continue;
      }
      activeCalculations.add(calculation);
      var resultIndex = index;

      // Include only limits from this calculation; absent values stay absent.
      calculationResults = calculationResults.withCalculation(resultIndex, calculation);
      subscribe(
          generation,
          resultIndex,
          calculation.frequencyResponse(),
          Output.RESPONSE,
          CalculatedDesign::withFrequencyResult,
          () -> graphAreaController.refreshGraphType(GraphType.RESPONSE));

      subscribe(
          generation,
          resultIndex,
          calculation.impedance(),
          Output.IMPEDANCE,
          CalculatedDesign::withImpedanceResult,
          () -> graphAreaController.refreshGraphType(GraphType.IMPEDANCE));

      subscribe(
          generation,
          resultIndex,
          calculation.current(),
          Output.CURRENT,
          CalculatedDesign::withCurrentResult,
          () -> graphAreaController.refreshGraphType(GraphType.CURRENT));

      subscribe(
          generation,
          resultIndex,
          calculation.power(),
          Output.POWER,
          CalculatedDesign::withPowerResult,
          () -> graphAreaController.refreshGraphType(GraphType.POWER));

      subscribe(
          generation,
          resultIndex,
          calculation.excursion(),
          Output.EXCURSION,
          CalculatedDesign::withExcursionResult,
          () -> graphAreaController.refreshGraphType(GraphType.EXCURSION));

      subscribe(
          generation,
          resultIndex,
          calculation.spl(),
          Output.SPL,
          CalculatedDesign::withSplResult,
          () -> graphAreaController.refreshGraphType(GraphType.SPL));

      subscribe(
          generation,
          resultIndex,
          calculation.groupDelay(),
          Output.GROUP_DELAY,
          CalculatedDesign::withGroupDelayResult,
          () -> graphAreaController.refreshGraphType(GraphType.GROUP_DELAY));

      subscribe(
          generation,
          resultIndex,
          calculation.portVelocity(),
          Output.PORT_VELOCITY,
          CalculatedDesign::withPortVelocityResult,
          () -> graphAreaController.refreshGraphType(GraphType.PORT_VELOCITY));
    }

    // Publish the synchronous driver limits once, after all designs have
    // registered their new calculations. Later async completions update
    // their individual graph types as before.
    graphAreaController.setCalculationResults(calculationResults, true);
  }

  private void updateCalculatedDesign(
      int index,
      Output output,
      UnaryOperator<CalculatedDesign> updater) {
    calculationResults = calculationResults.completed(index, output, updater);
  }

  private <R> void subscribe(
      long generation,
      int resultIndex,
      Execution<R> execution,
      Output output,
      BiFunction<CalculatedDesign, R, CalculatedDesign> updater,
      Runnable graphRefresh) {

    if (execution == null) {
      return;
    }

    var designId = calculationResults.results().get(resultIndex).designId();
    var precision = calculationPrecision;
    CalculationCompletions.subscribe(
        execution.stage(),
        () -> calculationGeneration.isCurrent(generation),
        Platform::runLater,
        result -> {
          updateCalculatedDesign(
              resultIndex,
              output,
              calculated -> updater.apply(calculated, result));
        },
        failure -> {
          if (failure instanceof CancellationException) {
            LOG.warn("Current calculation cancelled for design {} / {} in generation {} (precision {})",
                designId, output, generation, precision);
          } else if (failure instanceof RejectedExecutionException) {
            LOG.error("Calculation rejected for design {} / {} in generation {} (precision {})",
                designId, output, generation, precision, failure);
          } else {
            LOG.error("Calculation failed for design {} / {} in generation {} (precision {})",
                designId, output, generation, precision, failure);
          }
          calculationResults = calculationResults.failed(resultIndex, output);
        },
        () -> {
          graphAreaController.setCalculationResults(calculationResults, false);
          graphRefresh.run();
        });
  }
}
