package org.enclosurefx.workspace.graph;

/** Dimensions are expressed as columns × rows in the UI. */
public enum GraphMatrix {
  TWO_BY_ONE(2, 1),
  THREE_BY_ONE(3, 1),
  FOUR_BY_ONE(4, 1),
  TWO_BY_TWO(2, 2),
  THREE_BY_TWO(3, 2),
  FOUR_BY_TWO(4, 2);

  private final int columns;
  private final int rows;

  GraphMatrix(int columns, int rows) {
    this.columns = columns;
    this.rows = rows;
  }

  public int columns() { return columns; }
  public int rows() { return rows; }
  public int capacity() { return columns * rows; }
  public String label() { return columns + " × " + rows; }
}
