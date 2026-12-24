package org.enclosurefx.application.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.enclosurefx.driver.catalog.DriverService;
import org.enclosurefx.application.settings.ApplicationSettings;
import org.enclosurefx.application.settings.ApplicationSettingsStore;
import org.enclosurefx.application.settings.DefaultApplicationSettingsService;
import org.enclosurefx.kernel.DefaultKernel;
import org.enclosurefx.driver.persistence.repositories.DriverRepository;
import org.enclosurefx.driver.persistence.repositories.ManufacturerRepository;
import org.enclosurefx.serialization.v1.WorkspaceSerializer;
import org.enclosurefx.workspace.Workspace;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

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

  @Test
  @Timeout(10)
  void cancellingOneWorkspaceExecutionDoesNotCancelAnotherOnSharedKernel() throws Exception {
    var executor = Executors.newFixedThreadPool(2);
    var kernel = new DefaultKernel(executor);
    var releaseFirst = new CountDownLatch(1);
    var releaseSecond = new CountDownLatch(1);
    try {
      var firstStarted = new CountDownLatch(1);
      var secondStarted = new CountDownLatch(1);

      // Model separate workspace-owned executions on a single application kernel.
      var first = kernel.submit(context -> {
        firstStarted.countDown();
        releaseFirst.await();
        return "first";
      });
      var second = kernel.submit(context -> {
        secondStarted.countDown();
        if (!releaseSecond.await(5, TimeUnit.SECONDS)) {
          throw new IllegalStateException("Second calculation did not finish in time");
        }
        return "second";
      });

      assertTrue(firstStarted.await(5, TimeUnit.SECONDS), "First task did not start");
      assertTrue(secondStarted.await(5, TimeUnit.SECONDS), "Second task did not start");

      assertTrue(first.cancel(), "First workspace should be able to cancel its work");
      releaseSecond.countDown();

      assertEquals("second", second.stage().toCompletableFuture().get(5, TimeUnit.SECONDS));
      assertTrue(first.isCancelled(), "First execution is cancelled");
      assertTrue(!second.isCancelled(), "Second workspace remains unaffected");
    } finally {
      // Do not rely on cancellation interrupting a blocked worker before closing the pool.
      releaseFirst.countDown();
      releaseSecond.countDown();
      kernel.close();
    }
  }

  @Test
  @Timeout(10)
  void simultaneousCloseCallsWaitForDatabaseAndCloseResourcesOnlyOnce() throws Exception {
    var kernelCloses = new AtomicInteger();
    var databaseCloses = new AtomicInteger();
    var kernelStarted = new CountDownLatch(1);
    var releaseKernel = new CountDownLatch(1);
    var databaseStarted = new CountDownLatch(1);
    var releaseDatabase = new CountDownLatch(1);
    var kernel = stubKernel(() -> {
      kernelCloses.incrementAndGet();
      kernelStarted.countDown();
      await(releaseKernel);
    });
    var context = new ApplicationContext(driverService(), () -> {
      databaseCloses.incrementAndGet();
      databaseStarted.countDown();
      await(releaseDatabase);
    }, serializer(), settings(), kernel);
    var callers = Executors.newFixedThreadPool(2);
    try {
      var first = callers.submit(context::close);
      assertTrue(kernelStarted.await(5, TimeUnit.SECONDS));
      var secondAttempted = new CountDownLatch(1);
      var second = callers.submit(() -> {
        secondAttempted.countDown();
        context.close();
      });
      assertTrue(secondAttempted.await(5, TimeUnit.SECONDS));
      assertFalse(first.isDone());
      assertFalse(second.isDone());

      releaseKernel.countDown();
      assertTrue(databaseStarted.await(5, TimeUnit.SECONDS));
      assertFalse(first.isDone(), "First close cannot return before database shutdown");
      assertFalse(second.isDone(), "Second close must wait for first shutdown to finish");

      releaseDatabase.countDown();
      first.get(5, TimeUnit.SECONDS);
      second.get(5, TimeUnit.SECONDS);
      assertEquals(1, kernelCloses.get());
      assertEquals(1, databaseCloses.get());
      context.close();
      assertEquals(1, kernelCloses.get());
      assertEquals(1, databaseCloses.get());
    } finally {
      releaseKernel.countDown();
      releaseDatabase.countDown();
      callers.shutdownNow();
    }
  }

  @Test
  @Timeout(10)
  void failedCloseDoesNotRetryResourcesOnSecondCall() {
    var kernelCloses = new AtomicInteger();
    var databaseCloses = new AtomicInteger();
    var kernel = stubKernel(() -> {
      kernelCloses.incrementAndGet();
      throw new IllegalStateException("kernel failure");
    });
    var context = new ApplicationContext(driverService(), databaseCloses::incrementAndGet,
        serializer(), settings(), kernel);

    var error = assertThrows(IllegalStateException.class, context::close);
    assertEquals("Could not close application resources", error.getMessage());
    assertEquals("kernel failure", error.getCause().getMessage());
    context.close();
    assertEquals(1, kernelCloses.get());
    assertEquals(1, databaseCloses.get());
  }

  private static org.enclosurefx.kernel.Kernel stubKernel(Runnable close) {
    return (org.enclosurefx.kernel.Kernel) Proxy.newProxyInstance(
        org.enclosurefx.kernel.Kernel.class.getClassLoader(),
        new Class<?>[]{org.enclosurefx.kernel.Kernel.class},
        (proxy, method, args) -> {
          if (method.getName().equals("close")) {
            close.run();
            return null;
          }
          throw new AssertionError("Unexpected call: " + method);
        });
  }

  private static void await(CountDownLatch latch) {
    try {
      if (!latch.await(5, TimeUnit.SECONDS)) {
        throw new AssertionError("Shutdown test latch timed out");
      }
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new AssertionError("Shutdown test interrupted", exception);
    }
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
