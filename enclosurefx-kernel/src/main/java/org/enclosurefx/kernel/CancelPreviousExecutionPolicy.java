package org.enclosurefx.kernel;

public final class CancelPreviousExecutionPolicy implements ExecutionReplacementPolicy {

  @Override
  public void beforeSubmit(Execution<?> previous) {
    if (previous != null) {
      previous.cancel();
    }
  }
}
