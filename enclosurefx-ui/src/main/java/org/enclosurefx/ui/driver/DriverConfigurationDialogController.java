package org.enclosurefx.ui.driver;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.stage.Stage;

import org.enclosurefx.domain.loudspeaker.DriverConfiguration;
import org.enclosurefx.domain.loudspeaker.DriverConfigurations;
import org.enclosurefx.domain.loudspeaker.ParallelDrivers;
import org.enclosurefx.domain.loudspeaker.SeriesDrivers;
import org.enclosurefx.domain.loudspeaker.SingleDriver;

public final class DriverConfigurationDialogController {

  @FXML
  private TreeView<DriverConfigurationNode> configurationTree;

  @FXML
  private Label driverCountLabel;

  @FXML
  private Spinner<Integer> driverCount;

  private DriverConfiguration result;

  @FXML
  private void initialize() {
    driverCount.setValueFactory(
        new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 16, 2)
    );

    configurationTree.setCellFactory(tree -> new TreeCell<>() {
      @Override
      protected void updateItem(
          DriverConfigurationNode item,
          boolean empty
      ) {
        super.updateItem(item, empty);

        if (empty || item == null) {
          setText(null);
          return;
        }

        setText(switch (item.wiring()) {
          case SINGLE -> "Single";
          case SERIES -> "Series × " + item.count();
          case PARALLEL -> "Parallel × " + item.count();
        });
      }
    });

    configurationTree.getSelectionModel()
        .selectedItemProperty()
        .addListener((observable, oldValue, newValue) ->
            selectionChanged(newValue)
        );

    driverCount.valueProperty()
        .addListener((observable, oldValue, newValue) ->
            updateSelectedCount(newValue)
        );

    updateCountState(null);
  }

  public void setConfiguration(DriverConfiguration configuration) {
    var root = toTree(
        configuration != null
            ? configuration
            : DriverConfigurations.single()
    );

    configurationTree.setRoot(root);
    configurationTree.setShowRoot(true);

    expand(root);

    configurationTree.getSelectionModel().select(root);
  }

  @FXML
  private void addSeries() {
    wrapSelected(Wiring.SERIES);
  }

  @FXML
  private void addParallel() {
    wrapSelected(Wiring.PARALLEL);
  }

  @FXML
  private void removeSelected() {
    unwrapSelected();
  }

  @FXML
  private void accept() {
    var root = configurationTree.getRoot();

    if (root == null) {
      return;
    }

    result = toConfiguration(root);
    close();
  }

  @FXML
  private void cancel() {
    result = null;
    close();
  }

  public DriverConfiguration result() {
    return result;
  }

  private void wrapSelected(Wiring wiring) {
    var selected =
        configurationTree.getSelectionModel().getSelectedItem();

    if (selected == null) {
      return;
    }

    var wrapper = new TreeItem<>(
        new DriverConfigurationNode(wiring, 2)
    );

    var parent = selected.getParent();

    if (parent == null) {
      configurationTree.setRoot(wrapper);
    } else {
      var index = parent.getChildren().indexOf(selected);
      parent.getChildren().set(index, wrapper);
    }

    wrapper.getChildren().add(selected);
    wrapper.setExpanded(true);

    configurationTree.getSelectionModel().select(wrapper);
  }

  private void unwrapSelected() {
    var selected =
        configurationTree.getSelectionModel().getSelectedItem();

    if (selected == null) {
      return;
    }

    if (selected.getValue().wiring() == Wiring.SINGLE) {
      return;
    }

    var child = selected.getChildren().getFirst();
    var parent = selected.getParent();

    if (parent == null) {
      configurationTree.setRoot(child);
    } else {
      var index = parent.getChildren().indexOf(selected);
      parent.getChildren().set(index, child);
    }

    configurationTree.getSelectionModel().select(child);
  }

  private void selectionChanged(
      TreeItem<DriverConfigurationNode> selected
  ) {
    updateCountState(selected);

    if (selected == null) {
      return;
    }

    var node = selected.getValue();

    if (node.wiring() != Wiring.SINGLE) {
      driverCount.getValueFactory().setValue(node.count());
    }
  }

  private void updateCountState(
      TreeItem<DriverConfigurationNode> selected
  ) {
    var visible =
        selected != null
            && selected.getValue().wiring() != Wiring.SINGLE;

    driverCountLabel.setVisible(visible);
    driverCountLabel.setManaged(visible);

    driverCount.setVisible(visible);
    driverCount.setManaged(visible);
  }

  private void updateSelectedCount(Integer count) {
    if (count == null) {
      return;
    }

    var selected =
        configurationTree.getSelectionModel().getSelectedItem();

    if (selected == null) {
      return;
    }

    var node = selected.getValue();

    if (node.wiring() == Wiring.SINGLE) {
      return;
    }

    selected.setValue(
        new DriverConfigurationNode(
            node.wiring(),
            count
        )
    );
  }

  private TreeItem<DriverConfigurationNode> toTree(
      DriverConfiguration configuration
  ) {
    return switch (configuration) {
      case SingleDriver ignored ->
          new TreeItem<>(
              new DriverConfigurationNode(
                  Wiring.SINGLE,
                  1
              )
          );

      case SeriesDrivers series -> {
        var item = new TreeItem<>(
            new DriverConfigurationNode(
                Wiring.SERIES,
                series.count()
            )
        );

        item.getChildren().add(
            toTree(series.configuration())
        );

        yield item;
      }

      case ParallelDrivers parallel -> {
        var item = new TreeItem<>(
            new DriverConfigurationNode(
                Wiring.PARALLEL,
                parallel.count()
            )
        );

        item.getChildren().add(
            toTree(parallel.configuration())
        );

        yield item;
      }
    };
  }

  private DriverConfiguration toConfiguration(
      TreeItem<DriverConfigurationNode> item
  ) {
    var node = item.getValue();

    return switch (node.wiring()) {
      case SINGLE ->
          DriverConfigurations.single();

      case SERIES ->
          DriverConfigurations.series(
              node.count(),
              toConfiguration(
                  item.getChildren().getFirst()
              )
          );

      case PARALLEL ->
          DriverConfigurations.parallel(
              node.count(),
              toConfiguration(
                  item.getChildren().getFirst()
              )
          );
    };
  }

  private void expand(TreeItem<?> item) {
    item.setExpanded(true);
    item.getChildren().forEach(this::expand);
  }

  private void close() {
    ((Stage) configurationTree
        .getScene()
        .getWindow())
        .close();
  }
}
