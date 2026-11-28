module org.enclosurefx.persistence {
  requires java.sql;
  exports org.enclosurefx.persistence;
  requires org.enclosurefx.domain;
  exports org.enclosurefx.persistence.repositories;
  exports org.enclosurefx.persistence.identity;
}
