package org.enclosurefx.application.calculation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;

class CalculationGenerationTest {
  @Test
  void oldResultsCannotReplaceNewPrecisionResultsWhenTheyCompleteOutOfOrder() {
    var generations = new CalculationGeneration();
    var first = new CompletableFuture<String>();
    var second = new CompletableFuture<String>();
    var published = new ArrayList<String>();

    long oldToken = generations.next();
    first.thenAccept(value -> {
      if (generations.isCurrent(oldToken)) published.add(value);
    });

    // Changing precision invalidates all callbacks from the previous run.
    long newToken = generations.next();
    second.thenAccept(value -> {
      if (generations.isCurrent(newToken)) published.add(value);
    });
    assertFalse(generations.isCurrent(oldToken));
    assertTrue(generations.isCurrent(newToken));

    second.complete("new strategy");
    first.complete("old strategy");

    assertEquals(List.of("new strategy"), published);
  }

  @Test
  void closingWorkspaceInvalidatesOutstandingCallbacks() {
    var generations = new CalculationGeneration();
    long inFlight = generations.next();
    generations.next(); // workspace shutdown or replacement
    assertFalse(generations.isCurrent(inFlight));
  }
}
