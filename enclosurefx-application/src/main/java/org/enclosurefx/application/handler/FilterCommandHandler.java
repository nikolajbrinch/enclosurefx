package org.enclosurefx.application.handler;

import java.util.ArrayList;
import java.util.Objects;
import org.enclosurefx.application.command.AddFilterCommand;
import org.enclosurefx.application.command.RemoveFilterCommand;
import org.enclosurefx.application.command.SetFilterEnabledCommand;
import org.enclosurefx.application.command.UpdateFilterCommand;
import org.enclosurefx.domain.filter.Filter;
import org.enclosurefx.domain.filter.FilterEntry;
import org.enclosurefx.domain.filter.FilterId;
import org.enclosurefx.domain.loudspeaker.LoudspeakerDesignId;
import org.enclosurefx.workspace.Workspace;

public final class FilterCommandHandler {
  private FilterCommandHandler() {}

  public static Workspace handle(AddFilterCommand command, Workspace workspace) {
    var designId = command.designId();
    var entry = command.entry();

    return workspace.updateDesign(designId, design -> {
      var filters = new ArrayList<>(design.filters());
      filters.add(entry);
      return design.withFilters(filters);
    });
  
  }

  public static Workspace handle(RemoveFilterCommand command, Workspace workspace) {
    var designId = command.designId();
    var filterId = command.filterId();

    return workspace.updateDesign(designId, design -> design.withFilters(
        design.filters().stream().filter(entry -> !entry.id().equals(filterId)).toList()));
  
  }

  public static Workspace handle(SetFilterEnabledCommand command, Workspace workspace) {
    var designId = command.designId();
    var filterId = command.filterId();
    var enabled = command.enabled();

    return workspace.updateDesign(designId, design -> design.withFilters(
        design.filters().stream().map(entry ->
            entry.id().equals(filterId) ? entry.withEnabled(enabled) : entry).toList()));
  
  }

  public static Workspace handle(UpdateFilterCommand command, Workspace workspace) {
    var designId = command.designId();
    var filterId = command.filterId();
    var filter = command.filter();

    return workspace.updateDesign(designId, design -> design.withFilters(
        design.filters().stream().map(entry ->
            entry.id().equals(filterId) ? new FilterEntry(entry.id(), filter, entry.enabled()) : entry).toList()));
  
  }
}
