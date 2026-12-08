package org.enclosurefx.application.context;

import java.util.Objects;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.kernel.Kernel;
import org.enclosurefx.application.settings.ApplicationSettingsService;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;

/** Application-owned services and resources. */
public final class ApplicationContext implements AutoCloseable {
  private final DriverService driverService;
  private final Kernel kernel;
  private final AutoCloseable database;
  private final WorkspaceSerializer workspaceSerializer;
  private final ApplicationSettingsService applicationSettingsService;
  private boolean closed;

  public ApplicationContext(DriverService driverService, AutoCloseable database,
      WorkspaceSerializer workspaceSerializer, ApplicationSettingsService applicationSettingsService,
      Kernel kernel) {
    this.driverService = Objects.requireNonNull(driverService);
    this.kernel = Objects.requireNonNull(kernel);
    this.database = Objects.requireNonNull(database);
    this.workspaceSerializer = Objects.requireNonNull(workspaceSerializer);
    this.applicationSettingsService = Objects.requireNonNull(applicationSettingsService);
  }

  /** The application-owned calculation kernel, shared by every workspace. */
  public Kernel kernel() {
    return kernel;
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

  /**
   * Synchronously close the application-owned kernel before its database.
   * Concurrent callers wait for the first close attempt to finish, so a
   * returning call never races with an in-progress database shutdown.
   *
   * Resources are closed at most once. If the first attempt fails, that
   * caller receives the failure; subsequent calls return without retrying
   * either resource, even if the first attempt did not complete successfully.
   */
  @Override
  public synchronized void close() {
    if (closed) {
      return;
    }
    closed = true;

    Exception failure = null;
    try {
      kernel.close();
    } catch (Exception e) {
      failure = e;
    }
    try {
      database.close();
    } catch (Exception e) {
      if (failure != null) {
        failure.addSuppressed(e);
      } else {
        failure = e;
      }
    }
    if (failure != null) {
      throw new IllegalStateException("Could not close application resources", failure);
    }
  }
}
