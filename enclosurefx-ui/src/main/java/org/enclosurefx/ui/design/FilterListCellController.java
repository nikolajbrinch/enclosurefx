package org.enclosurefx.ui.design;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.util.StringConverter;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.math.function.DoubleEvaluator;
import org.enclosurefx.ui.ValueFormatter;

public final class FilterListCellController {

  private static final double CUTOFF_MIN_HZ = 1.0;
  private static final double CUTOFF_MAX_HZ = 20_000.0;

  @FXML
  private CheckBox enabled;

  @FXML
  private ComboBox<FilterChoice> filterType;

  @FXML
  private ComboBox<FilterOrder> order;

  @FXML
  private Spinner<Double> cutoff;

  private final DoubleEvaluator evaluator = new DoubleEvaluator();

  private final ValueFormatter valueFormatter = new ValueFormatter();

  private BiConsumer<FilterEntry, Boolean> enabledChanged;
  private BiConsumer<FilterEntry, Filter> filterChanged;

  private FilterEntry entry;
  private boolean updating;

  @FXML
  private void initialize() {
    filterType.getItems().setAll(FilterChoice.VALUES);

    filterType.setConverter(new StringConverter<>() {
      @Override
      public String toString(FilterChoice value) {
        return value == null ? "" : value.displayName();
      }

      @Override
      public FilterChoice fromString(String value) {
        throw new UnsupportedOperationException("Filter type is selected, not entered as text");
      }
    });

    order.setConverter(new StringConverter<>() {
      @Override
      public String toString(FilterOrder value) {
        return value == null ? "" : Integer.toString(value.value());
      }

      @Override
      public FilterOrder fromString(String value) {
        return FilterOrder.of(Integer.parseInt(value));
      }
    });

    enabled.setOnAction(event -> {
      if (!updating && entry != null && enabledChanged != null) {
        enabledChanged.accept(entry, enabled.isSelected());
      }
    });

    filterType.valueProperty().addListener((observable, oldValue, newValue) -> filterTypeChanged(newValue));

    order.valueProperty().addListener((observable, oldValue, newValue) -> editFilter());

    cutoff.valueProperty().addListener((observable, oldValue, newValue) -> editFilter());

    cutoff.getEditor().setOnAction(event -> commitCutoffEditor());

    cutoff.getEditor().focusedProperty().addListener((observable, oldValue, focused) -> {
      if (oldValue && !focused) {
        commitCutoffEditor();
      }
    });
  }

  void setEnabledChanged(BiConsumer<FilterEntry, Boolean> enabledChanged) {
    this.enabledChanged = enabledChanged;
  }

  void setFilterChanged(BiConsumer<FilterEntry, Filter> filterChanged) {
    this.filterChanged = filterChanged;
  }

  void setEntry(FilterEntry entry) {
    this.entry = entry;

    if (entry == null) {
      return;
    }

    updating = true;

    try {
      enabled.setSelected(entry.enabled());

      var filter = entry.filter();

      filterType.setValue(FilterChoice.from(filter));

      setOrderChoices(filter.allowedOrders(), filter.order());

      var valueFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(CUTOFF_MIN_HZ, CUTOFF_MAX_HZ, cutoffHertz(filter), 1.0);

      valueFactory.setConverter(new StringConverter<>() {
        @Override
        public String toString(Double value) {
          return valueFormatter.formatValue(BigDecimal.valueOf(value));
        }

        @Override
        public Double fromString(String value) {
          return valueFormatter.parseValue(value).doubleValue();
        }
      });

      cutoff.setValueFactory(valueFactory);

      cutoff.getEditor().setText(valueFactory.getConverter().toString(valueFactory.getValue()));

    } finally {
      updating = false;
    }
  }

  private double cutoffHertz(Filter filter) {
    return evaluator.toDouble(evaluator.apply(filter.cutoff().hertz()));
  }

  private void commitCutoffEditor() {
    var valueFactory = cutoff.getValueFactory();

    if (valueFactory == null) {
      return;
    }

    var editor = cutoff.getEditor();
    var converter = valueFactory.getConverter();

    try {
      valueFactory.setValue(converter.fromString(editor.getText()));

      editor.setText(converter.toString(valueFactory.getValue()));

    } catch (RuntimeException exception) {
      editor.setText(converter.toString(valueFactory.getValue()));
    }
  }

  private void editFilter() {
    var selectedType = filterType.getValue();
    var selectedOrder = order.getValue();
    var selectedCutoff = cutoff.getValue();

    if (updating || entry == null || selectedType == null || selectedOrder == null || selectedCutoff == null
        || !selectedType.allowedOrders().contains(selectedOrder) || selectedCutoff <= 0 || filterChanged == null) {
      return;
    }

    filterChanged.accept(entry, selectedType.create(selectedOrder, selectedCutoff));
  }

  private void filterTypeChanged(FilterChoice selectedType) {

    if (updating || selectedType == null) {
      return;
    }

    updating = true;

    try {
      var previousOrder = order.getValue();
      var orders = selectedType.allowedOrders();

      setOrderChoices(orders, orders.contains(previousOrder) ? previousOrder : orders.getFirst());

    } finally {
      updating = false;
    }

    editFilter();
  }

  private void setOrderChoices(List<FilterOrder> orders, FilterOrder selectedOrder) {

    var canonicalOrder = orders.stream().filter(selectedOrder::equals).findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Selected filter order is not supported: " + selectedOrder.value()));

    order.getItems().setAll(orders);
    order.setValue(canonicalOrder);
  }
}
