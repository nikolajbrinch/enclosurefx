module org.enclosurefx.catalog.generator {
  requires java.sql;
  requires org.hsqldb;
  requires org.enclosurefx.application;
  requires org.enclosurefx.driver.importing;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.math;
  requires org.enclosurefx.persistence;
  requires org.enclosurefx.persistence.v1;
  requires org.enclosurefx.serialization;
  requires tools.jackson.databind;
  exports org.enclosurefx.catalog.generator;
}
