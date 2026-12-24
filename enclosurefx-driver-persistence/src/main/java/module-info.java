module org.enclosurefx.driver.persistence {
  requires java.sql;
  exports org.enclosurefx.driver.persistence;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.driver.catalog.domain;
  exports org.enclosurefx.driver.persistence.repositories;
}
