package org.enclosurefx.application.context;

import java.util.Objects;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.application.settings.ApplicationSettingsService;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;

/** Application-owned services and resources. */
public final class ApplicationContext implements AutoCloseable {
  private final DriverService driverService;
  private final AutoCloseable database;
  private final WorkspaceSerializer workspaceSerializer;
  private final ApplicationSettingsService applicationSettingsService;

  public ApplicationContext(DriverService driverService, AutoCloseable database,
      WorkspaceSerializer workspaceSerializer, ApplicationSettingsService applicationSettingsService) {
    this.driverService = Objects.requireNonNull(driverService);
    this.database = Objects.requireNonNull(database);
    this.workspaceSerializer = Objects.requireNonNull(workspaceSerializer);
    this.applicationSettingsService = Objects.requireNonNull(applicationSettingsService);
  }

  public DriverService driverService() {
    return driverService;
  }

  public WorkspaceSerializer getWorkspaceSerializer() {
    return workspaceSerializer;
  }

  public ApplicationSettingsService applicationSettingsService() {
    return applicationSettingsService;
  }

  @Override
  public void close() {
    try {
      database.close();
    } catch (Exception e) {
      throw new IllegalStateException("Could not close driver database", e);
    }
  }
}
