package org.enclosurefx.ui.design;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.filter.FilterOrder;
import org.enclosurefx.domain.filter.FilterPass;
import org.enclosurefx.domain.filter.LinkwitzRileyFilter;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesign;
import org.enclosurefx.domain.quantity.Frequency;
import org.enclosurefx.ui.actions.DesignActions;
import org.enclosurefx.application.command.AddFilterCommand;
import org.enclosurefx.application.command.RemoveFilterCommand;
import org.enclosurefx.application.command.SetFilterEnabledCommand;
import org.enclosurefx.application.command.UpdateFilterCommand;

public final class FilterPaneController {

  private static final Filter DEFAULT_FILTER = new LinkwitzRileyFilter(FilterPass.HIGH, FilterOrder.of(4), Frequency.hertz("47"));

  @FXML
  private ListView<FilterEntry> filterList;

  private LoudspeakerDesign design;
  private DesignActions designActions;

  @FXML
  private void initialize() {
    filterList.setCellFactory(list -> new FilterListCell(this::updateFilterEnabled, this::updateFilter));

    clear();
  }

  public void setDesign(LoudspeakerDesign design) {
    this.design = design;
    refresh();
  }

  public void setDesignActions(DesignActions designActions) {
    this.designActions = designActions;
  }

  public void commitPendingEdits() {
    // Nothing to commit yet.
  }

  private void refresh() {
    filterList.setDisable(design == null);

    if (design == null) {
      clear();
      return;
    }

    filterList.getItems().setAll(design.filters());
  }

  private void clear() {
    filterList.getItems().clear();
    filterList.setDisable(true);
  }

  @FXML
  private void addFilter() {
    if (design == null || designActions == null) {
      return;
    }

    designActions.execute(new AddFilterCommand(design.id(),
        new FilterEntry(FilterId.create(), DEFAULT_FILTER, true)));
  }

  @FXML
  private void removeFilter() {
    if (design == null || designActions == null) {
      return;
    }

    var selected = filterList.getSelectionModel().getSelectedItem();

    if (selected == null) {
      return;
    }

    designActions.execute(new RemoveFilterCommand(design.id(), selected.id()));
  }

  private void updateFilterEnabled(FilterEntry entry, boolean enabled) {

    if (design == null || designActions == null) {
      return;
    }

    designActions.execute(new SetFilterEnabledCommand(design.id(), entry.id(), enabled));
  }

  private void updateFilter(FilterEntry entry, Filter filter) {

    if (design == null || designActions == null) {
      return;
    }

    designActions.execute(new UpdateFilterCommand(design.id(), entry.id(), filter));
  }
}
