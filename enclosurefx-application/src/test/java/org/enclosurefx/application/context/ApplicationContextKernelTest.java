package org.enclosurefx.application.context;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.concurrent.Executors;
import org.enclosurefx.application.services.DriverService;
import org.enclosurefx.application.settings.ApplicationSettings;
import org.enclosurefx.application.settings.ApplicationSettingsStore;
import org.enclosurefx.application.settings.DefaultApplicationSettingsService;
import org.enclosurefx.kernel.DefaultKernel;
import org.enclosurefx.persistence.repositories.DriverRepository;
import org.enclosurefx.persistence.repositories.ManufacturerRepository;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

final class ApplicationContextKernelTest {

  @Test
  void applicationContextOwnsOneKernelUntilApplicationShutdown() {
    var executor = Executors.newSingleThreadExecutor();
    var kernel = new DefaultKernel(executor);
    var databaseClosed = new boolean[1];
    var context = new ApplicationContext(driverService(), () -> databaseClosed[0] = true,
        serializer(), settings(), kernel);

    assertSame(kernel, context.kernel());
    assertSame(context.kernel(), context.kernel());
    assertTrue(!executor.isShutdown(), "Shared executor must remain alive while app is running");

    context.close();

    assertTrue(executor.isShutdown(), "Application shutdown closes the shared executor");
    assertTrue(databaseClosed[0], "Application shutdown also closes the database");
  }

  private static DriverService driverService() {
    return new DriverService(stub(DriverRepository.class), stub(ManufacturerRepository.class),
        Runnable::run);
  }

  private static <T> T stub(Class<T> type) {
    return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
        (proxy, method, args) -> { throw new AssertionError("Unexpected call: " + method); }));
  }

  private static WorkspaceSerializer serializer() {
    return new WorkspaceSerializer() {
      @Override public void write(Path path, Workspace workspace) {
        throw new AssertionError("Not used");
      }

      @Override public Workspace read(Path path) {
        throw new AssertionError("Not used");
      }
    };
  }

  private static DefaultApplicationSettingsService settings() {
    return new DefaultApplicationSettingsService(new ApplicationSettingsStore() {
      @Override public ApplicationSettings load() { return ApplicationSettings.defaults(); }
      @Override public void save(ApplicationSettings settings) { }
    });
  }
}
