package org.enclosurefx.kernel;

public final class KeepPreviousExecutionPolicy implements ExecutionReplacementPolicy {

  @Override
  public void beforeSubmit(Execution<?> previous) {
    // Intentionally keep previous execution running.
  }
}
