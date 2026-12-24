module org.enclosurefx.driver.catalog {
  requires org.enclosurefx.domain;
  requires transitive org.enclosurefx.driver.catalog.domain;
  requires org.enclosurefx.driver.persistence;
  requires org.enclosurefx.driver.io;

  exports org.enclosurefx.driver.catalog;
}
