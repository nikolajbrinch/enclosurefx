package org.enclosurefx.kernel;

import java.util.concurrent.CompletionStage;

public interface Execution<T> {

  CompletionStage<T> stage();

  boolean cancel();

  boolean isCancelled();

  boolean isDone();
}
