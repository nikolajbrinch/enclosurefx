module org.enclosurefx.persistence {
  requires java.sql;
  exports org.enclosurefx.persistence;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.driver.catalog.domain;
  exports org.enclosurefx.persistence.repositories;
}
