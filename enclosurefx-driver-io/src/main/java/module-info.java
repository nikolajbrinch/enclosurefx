module org.enclosurefx.driver.io {
  requires org.enclosurefx.domain;
  requires org.enclosurefx.driver.catalog.domain;
  requires org.enclosurefx.math;
  requires org.enclosurefx.serialization;
  requires tools.jackson.databind;

  exports org.enclosurefx.driver.importing;
  exports org.enclosurefx.driver.importing.winisd;
  exports org.enclosurefx.driver.importing.vituixcad;
  exports org.enclosurefx.driver.io.bundle;
}
