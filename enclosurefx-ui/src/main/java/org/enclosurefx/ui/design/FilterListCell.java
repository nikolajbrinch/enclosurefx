package org.enclosurefx.ui.design;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.BiConsumer;
import org.enclosurefx.ui.fxml.FxmlViews;
import javafx.scene.Parent;
import javafx.scene.control.ListCell;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterEntry;

final class FilterListCell extends ListCell<FilterEntry> {

  private final Parent content;
  private final FilterListCellController controller;

  FilterListCell(BiConsumer<FilterEntry, Boolean> enabledChanged, BiConsumer<FilterEntry, Filter> filterChanged) {

    try {
      var view = FxmlViews.load(FilterListCell.class, "FilterListCell.fxml",
          FilterListCellController.class, null);
      content = view.root();
      controller = view.controller();
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
    controller.setEnabledChanged(enabledChanged);
    controller.setFilterChanged(filterChanged);
  }

  @Override
  protected void updateItem(FilterEntry entry, boolean empty) {

    super.updateItem(entry, empty);

    if (empty || entry == null) {
      controller.setEntry(null);
      setGraphic(null);
      setText(null);
      return;
    }

    controller.setEntry(entry);
    setGraphic(content);
    setText(null);
  }
}
