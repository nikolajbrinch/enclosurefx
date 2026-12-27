package org.enclosurefx.driver.catalog.domain;

public enum CatalogDriverType implements CatalogToken {
  DRIVER("driver"),
  PASSIVE_RADIATOR("passive-radiator");

  private final String token;

  CatalogDriverType(String token) {
    this.token = token;
  }

  @Override
  public String token() {
    return token;
  }
}
