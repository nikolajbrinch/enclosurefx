package org.enclosurefx.ui.driver;

import org.enclosurefx.ui.i18n.Messages;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumn.SortType;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.Callback;
import org.enclosurefx.driver.catalog.domain.DriverCatalogEntry;
import org.enclosurefx.driver.catalog.domain.DriverSource;
import org.enclosurefx.domain.driver.Driver;
import org.enclosurefx.domain.parameter.CalculatedValue;
import org.enclosurefx.domain.parameter.ParameterValue;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.domain.quantity.Length;
import org.enclosurefx.domain.quantity.NominalImpedance;
import org.enclosurefx.domain.quantity.Power;
import org.enclosurefx.domain.quantity.QFactor;
import org.enclosurefx.domain.quantity.Volume;
import org.enclosurefx.math.Value;
import org.enclosurefx.math.Values;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.ui.ValueFormatter;
import org.enclosurefx.ui.window.DialogWindowManager;


public final class DriverSearchController {

  private final ValueFormatter formatter = new ValueFormatter();

  private final DoubleEvaluator doubleEvaluator = new DoubleEvaluator();
  private final ObservableList<DriverCatalogEntry> drivers = FXCollections.observableArrayList();
  private final FilteredList<DriverCatalogEntry> filteredDrivers = new FilteredList<>(drivers);

  private DriverService driverService;

  @FXML
  private TextField searchField;
  @FXML
  private TableView<DriverCatalogEntry> driverTable;
  @FXML
  private TableColumn<DriverCatalogEntry, String> manufacturerColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, String> modelColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, ParameterValue<Length>> sizeColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> powerColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> impedanceColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> resonanceFrequencyColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> qtsColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> vasColumn;
  @FXML
  private TableColumn<DriverCatalogEntry, Value> xmaxColumn;
  @FXML
  private CheckBox activeOnlyCheckBox;
  @FXML
  private Label driverCountLabel;
  @FXML
  private Button selectButton;
  @FXML
  private Button duplicateButton;

  @FXML
  private Button editButton;

  private DialogWindowManager dialogWindowManager;

  private DriverCatalogEntry selectedDriver;

  private static ChangeListener<SortType> columnSortTypeChangeListener(TableColumn<DriverCatalogEntry, Value> column,
      Comparator<Value> numericComparator) {
    return (observable, oldValue, newValue) -> {
      if (newValue == SortType.DESCENDING) {
        // JavaFX reverses this afterwards,
        // so nullsFirst becomes nullsLast in the result.
        column.setComparator(Comparator.nullsFirst(numericComparator));
      } else {
        column.setComparator(Comparator.nullsLast(numericComparator));
      }
    };
  }

  @FXML
  private void initialize() {
    manufacturerColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().driver().manufacturer()));
    modelColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().driver().model()));
    sizeColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().nominalDiameter()));
    sizeColumn.setCellFactory(column -> new TableCell<>() {
      @Override
      protected void updateItem(ParameterValue<Length> parameter, boolean empty) {
        super.updateItem(parameter, empty);

        if (empty || parameter == null || !parameter.hasValue()) {
          setText("—");
          return;
        }

        var value = parameter.optional().map(DriverSearchController.this::inches).orElseThrow();

        var text = formatter.formatValue(value) + "\"";

        if (parameter instanceof CalculatedValue<?>) {
          text = "(" + text + ")";
        }

        setText(text);
      }
    });
    sizeColumn.setComparator(Comparator.comparingDouble(this::diameterValue));

    powerColumn.setCellValueFactory(
        data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().limits().aesPower().optional().map(Power::watts).orElse(null)));
    powerColumn.setCellFactory(cellFactory("W"));
    configureValueColumn(powerColumn);

    impedanceColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
        data.getValue().driver().nominalImpedance().optional().map(NominalImpedance::ohms).orElse(null)));
    impedanceColumn.setCellFactory(cellFactory("Ω"));
    configureValueColumn(impedanceColumn);

    resonanceFrequencyColumn.setCellValueFactory(
        data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().parameters().fs().optional().map(Frequency::hertz).orElse(null)));
    resonanceFrequencyColumn.setCellFactory(cellFactory("Hz"));
    configureValueColumn(resonanceFrequencyColumn);

    qtsColumn.setCellValueFactory(
        data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().parameters().qts().optional().map(QFactor::value).orElse(null)));
    qtsColumn.setCellFactory(cellFactory(null));
    configureValueColumn(qtsColumn);

    vasColumn.setCellValueFactory(
        data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().parameters().vas().optional().map(Volume::litres).orElse(null)));
    vasColumn.setCellFactory(cellFactory("L"));
    configureValueColumn(vasColumn);

    xmaxColumn.setCellValueFactory(
        data -> new ReadOnlyObjectWrapper<>(data.getValue().driver().limits().xmax().optional().map(Length::millimetres).orElse(null)));
    xmaxColumn.setCellFactory(cellFactory("mm"));
    configureValueColumn(xmaxColumn);

    var sortedDrivers = new SortedList<>(filteredDrivers);

    driverTable.setItems(sortedDrivers);

    driverTable.setSortPolicy(table -> {
      Comparator<DriverCatalogEntry> sourceComparator = Comparator.comparingInt(entry -> entry.source() == DriverSource.USER ? 0 : 1);

      var tableComparator = table.getComparator();

      sortedDrivers.setComparator(tableComparator == null ? sourceComparator : sourceComparator.thenComparing(tableComparator));

      return true;
    });

    driverTable.setRowFactory(table -> {
      var row = new TableRow<DriverCatalogEntry>();

      Runnable updateSeparator = () -> {
        int index = row.getIndex();
        var items = table.getItems();

        boolean sectionStart = items != null && index > 0 && index < items.size() && items.get(index).source() == DriverSource.SYSTEM
            && items.get(index - 1).source() == DriverSource.USER;

        if (sectionStart) {
          if (!row.getStyleClass().contains("driver-section-start")) {
            row.getStyleClass().add("driver-section-start");
          }
        } else {
          row.getStyleClass().remove("driver-section-start");
        }
      };

      row.indexProperty().addListener((obs, oldIndex, newIndex) -> updateSeparator.run());

      row.itemProperty().addListener((obs, oldItem, newItem) -> updateSeparator.run());

      return row;
    });

    driverTable.getItems().addListener((ListChangeListener<DriverCatalogEntry>) change -> driverTable.refresh());

    manufacturerColumn.setSortType(TableColumn.SortType.ASCENDING);
    modelColumn.setSortType(TableColumn.SortType.ASCENDING);

    driverTable.getSortOrder().setAll(List.of(manufacturerColumn, modelColumn));
    searchField.textProperty().addListener(searchTextChangeListener());

    driverTable.setOnMouseClicked(event -> {
      if (event.getClickCount() == 2) {
        select();
      }
    });

    activeOnlyCheckBox.selectedProperty().addListener(activeOnlyChangeListener());
    driverCountLabel.textProperty().bind(Bindings.createStringBinding(() -> Messages.get("driver_search_count", filteredDrivers.size()), filteredDrivers));
    driverTable.getSelectionModel().selectedItemProperty().addListener(selectionChangeListener());
  }

  private Value inches(Length length) {
    return length.metres().divide(Values.decimal("0.0254"));
  }

  private Callback<TableColumn<DriverCatalogEntry, Value>, TableCell<DriverCatalogEntry, Value>> cellFactory(String unit) {
    return column -> new TableCell<>() {
      @Override
      protected void updateItem(Value value, boolean empty) {
        super.updateItem(value, empty);

        if (empty || value == null) {
          setText("—");
        } else {
          setText(formatter.formatValue(value) + (unit != null ? " " + unit : ""));
        }
      }
    };
  }

  private void configureValueColumn(TableColumn<DriverCatalogEntry, Value> column) {
    var numericComparator = Comparator.comparingDouble(doubleEvaluator);

    column.setComparator(Comparator.nullsLast(numericComparator));

    column.sortTypeProperty().addListener(columnSortTypeChangeListener(column, numericComparator));
  }

  private double diameterValue(ParameterValue<Length> parameter) {
    return parameter.optional().map(this::inches).map(doubleEvaluator::applyAsDouble).orElse(Double.POSITIVE_INFINITY);
  }

  public void setDriverService(DriverService driverService) {
    this.driverService = java.util.Objects.requireNonNull(driverService);

    refreshDrivers();
  }

  public void setDialogWindowManager(DialogWindowManager dialogWindowManager) {
    this.dialogWindowManager = dialogWindowManager;
  }

  public Optional<DriverCatalogEntry> selectedDriver() {
    return Optional.ofNullable(selectedDriver);
  }

  private void refreshDrivers() {
    var entries = new ArrayList<DriverCatalogEntry>();

    entries.addAll(driverService.findBySource(DriverSource.USER));
    entries.addAll(driverService.findBySource(DriverSource.SYSTEM));

    drivers.setAll(entries);
  }

  private void updateFilter(String text) {
    driverTable.getSelectionModel().clearSelection();

    var activeOnly = activeOnlyCheckBox.isSelected();

    if (text == null || text.isBlank()) {
      filteredDrivers.setPredicate(driver -> !activeOnly || driver.driver().active());
      return;
    }

    var terms = text.toLowerCase(Locale.ROOT).split("\\s+");

    filteredDrivers.setPredicate(driver -> (!activeOnly || driver.driver().active()) && match(
        new String[]{driver.driver().manufacturer().toLowerCase(Locale.ROOT), driver.driver().model().toLowerCase(Locale.ROOT)}, terms));
  }

  private boolean match(String[] texts, String[] terms) {
    var matches = new ArrayList<Boolean>();

    for (String term : terms) {
      for (var text : texts) {
        if (text.contains(term)) {
          matches.add(Boolean.TRUE);
          break;
        }
      }
    }

    return matches.size() == terms.length;
  }

  @FXML
  private void select() {
    var driver = driverTable.getSelectionModel().getSelectedItem();

    if (driver == null) {
      return;
    }

    selectedDriver = driver;
    close();
  }

  @FXML
  private void cancel() {
    close();
  }

  @FXML
  private void newDriver() {
    DriverEditorDialog.create(dialogWindowManager, driverTable.getScene().getWindow(), manufacturers()).ifPresent(driver -> {
      var id = driverService.save(DriverSource.USER, driver.driver());

      refreshDrivers();

      drivers.stream()
          .filter(entry -> entry.id().equals(id))
          .findFirst()
          .ifPresent(driverTable.getSelectionModel()::select);
    });
  }

  @FXML
  private void duplicateDriver() {
    var selected = driverTable.getSelectionModel().getSelectedItem();

    if (selected == null) {
      return;
    }

    DriverEditorDialog.duplicate(dialogWindowManager, driverTable.getScene().getWindow(), manufacturers(), selected).ifPresent(driver -> {
      var id = driverService.save(DriverSource.USER, driver.driver());

      refreshDrivers();

      drivers.stream()
          .filter(entry -> entry.id().equals(id))
          .findFirst()
          .ifPresent(driverTable.getSelectionModel()::select);
    });
  }

  @FXML
  private void editDriver() {
    var selected = driverTable.getSelectionModel().getSelectedItem();

    if (selected == null || selected.source() != DriverSource.USER) {
      return;
    }

    DriverEditorDialog.edit(
        dialogWindowManager,
        driverTable.getScene().getWindow(),
        manufacturers(),
        selected
    ).ifPresent(edited -> {
      driverService.update(edited);

      refreshDrivers();

      drivers.stream()
          .filter(entry -> entry.id().equals(edited.id()))
          .findFirst()
          .ifPresent(driverTable.getSelectionModel()::select);
    });
  }


  private List<String> manufacturers() {
    return drivers.stream().map(DriverCatalogEntry::driver).map(Driver::manufacturer).filter(name -> name != null && !name.isBlank())
        .distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
  }

  private ChangeListener<String> searchTextChangeListener() {
    return (observable, oldValue, newValue) -> updateFilter(newValue);
  }

  private ChangeListener<Boolean> activeOnlyChangeListener() {
    return (observable, oldValue, newValue) -> updateFilter(searchField.getText());
  }

  private ChangeListener<DriverCatalogEntry> selectionChangeListener() {
    return (observable, oldValue, newValue) -> {
      boolean selected = newValue != null;

      selectButton.setDisable(!selected);
      duplicateButton.setDisable(!selected);

      editButton.setDisable(
          !selected || newValue.source() != DriverSource.USER
      );
    };
  }

  private void close() {
    driverTable.getScene().getWindow().hide();
  }
}
