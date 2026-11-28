package org.enclosurefx.workspace.graph;

public enum GraphType {

  RESPONSE("Response"),
  EXCURSION("Excursion"),
  SPL("SPL"),
  IMPEDANCE("Impedance"),
  GROUP_DELAY("Group delay"),
  PORT_VELOCITY("Port velocity"),
  CURRENT("Current"),
  POWER("Power");

  private final String title;

  GraphType(String title) {
    this.title = title;
  }

  public String title() {
    return title;
  }

  @Override
  public String toString() {
    return title;
  }
}
