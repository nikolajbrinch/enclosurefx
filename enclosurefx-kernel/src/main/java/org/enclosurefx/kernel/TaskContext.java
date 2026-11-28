package org.enclosurefx.kernel;

public interface TaskContext {

  boolean isCancelled();

  void checkCancelled();
}
