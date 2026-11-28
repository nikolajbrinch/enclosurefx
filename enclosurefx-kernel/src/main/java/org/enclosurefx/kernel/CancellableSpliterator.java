package org.enclosurefx.kernel;

import java.util.Spliterators;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

public abstract class CancellableSpliterator<T> extends Spliterators.AbstractSpliterator<T> {

  protected CancellableSpliterator(long estimatedSize, int characteristics) {
    super(estimatedSize, characteristics);
  }

  @Override
  public final boolean tryAdvance(Consumer<? super T> action) {
    checkCancellation();
    return tryAdvanceCancellable(action);
  }

  protected abstract boolean tryAdvanceCancellable(Consumer<? super T> action);

  protected final void checkCancellation() {
    if (Thread.currentThread().isInterrupted()) {
      throw new CancellationException();
    }
  }
}
