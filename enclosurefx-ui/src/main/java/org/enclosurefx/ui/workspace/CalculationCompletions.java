package org.enclosurefx.ui.workspace;

import java.util.Objects;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Coordinates completion delivery without depending on the JavaFX runtime.
 * The caller supplies its UI dispatcher and checks the current generation
 * on that dispatch thread before publishing a result or a failure.
 */
final class CalculationCompletions {

  private CalculationCompletions() {
  }

  static <R> void subscribe(
      CompletionStage<R> stage,
      BooleanSupplier isCurrent,
      Consumer<Runnable> dispatch,
      Consumer<R> onSuccess,
      Consumer<Throwable> onFailure) {

    Objects.requireNonNull(stage);
    Objects.requireNonNull(isCurrent);
    Objects.requireNonNull(dispatch);
    Objects.requireNonNull(onSuccess);
    Objects.requireNonNull(onFailure);

    stage.whenComplete((result, error) -> dispatch.accept(() -> {
      if (!isCurrent.getAsBoolean()) {
        return;
      }

      if (error != null) {
        onFailure.accept(unwrap(error));
        return;
      }

      try {
        onSuccess.accept(result);
      } catch (RuntimeException failure) {
        // A failed result conversion/publication must not leave the output pending.
        onFailure.accept(failure);
      }
    }));
  }

  private static Throwable unwrap(Throwable failure) {
    var cause = failure;
    while ((cause instanceof CompletionException || cause instanceof ExecutionException)
        && cause.getCause() != null) {
      cause = cause.getCause();
    }
    return cause;
  }
}
