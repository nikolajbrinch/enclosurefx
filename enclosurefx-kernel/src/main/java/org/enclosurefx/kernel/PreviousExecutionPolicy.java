package org.enclosurefx.kernel;

public interface PreviousExecutionPolicy {

  void beforeSubmit(Execution<?> current);
}
