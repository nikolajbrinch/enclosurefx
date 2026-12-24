module org.enclosurefx.driver.persistence.v1 {
  requires java.sql;
  requires org.enclosurefx.persistence.jdbc;
  requires org.hsqldb;
  requires tools.jackson.databind;
  requires org.enclosurefx.driver.persistence;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.driver.catalog.domain;
  requires org.enclosurefx.math;

  exports org.enclosurefx.driver.persistence.v1;
  exports org.enclosurefx.driver.persistence.v1.repositories;

  opens org.enclosurefx.driver.persistence.v1.documents.math to tools.jackson.databind;
  opens org.enclosurefx.driver.persistence.v1.documents.parameter to tools.jackson.databind;
  opens org.enclosurefx.driver.persistence.v1.documents.catalog to tools.jackson.databind;
}
