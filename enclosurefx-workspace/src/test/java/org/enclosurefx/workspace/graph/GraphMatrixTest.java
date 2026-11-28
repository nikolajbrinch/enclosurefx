package org.enclosurefx.workspace.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class GraphMatrixTest {
  @Test
  void supportsSixRequestedColumnByRowLayouts() {
    var matrices = Set.of(GraphMatrix.values());
    assertEquals(6, matrices.size());
    assertEquals(Set.of("2 × 1", "3 × 1", "4 × 1", "2 × 2", "3 × 2", "4 × 2"),
        matrices.stream().map(GraphMatrix::label).collect(Collectors.toSet()));
    for (var matrix : matrices) {
      assertTrue(matrix.columns() >= 2 && matrix.columns() <= 4);
      assertTrue(matrix.rows() >= 1 && matrix.rows() <= 2);
      assertEquals(matrix.columns() * matrix.rows(), matrix.capacity());
    }
  }
}
