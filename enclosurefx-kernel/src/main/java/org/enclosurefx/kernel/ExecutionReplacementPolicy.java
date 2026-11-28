package org.enclosurefx.kernel;

public interface ExecutionReplacementPolicy {

  void beforeSubmit(Execution<?> previous);
}
