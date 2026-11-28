package org.enclosurefx.kernel;

import java.util.concurrent.CancellationException;

final class DefaultTaskContext implements TaskContext {

  @Override
  public boolean isCancelled() {
    return Thread.currentThread().isInterrupted();
  }

  @Override
  public void checkCancelled() {
    if (isCancelled()) {
      throw new CancellationException();
    }
  }
}
