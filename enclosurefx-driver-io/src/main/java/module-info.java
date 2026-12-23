module org.enclosurefx.driver.io {
  requires org.enclosurefx.domain;
  requires org.enclosurefx.math;
  requires tools.jackson.databind;
  requires static org.mapstruct;
  requires static java.compiler;

  exports org.enclosurefx.driver.importing;
  exports org.enclosurefx.driver.importing.winisd;
  exports org.enclosurefx.driver.importing.vituixcad;
  exports org.enclosurefx.driver.io.bundle;

  opens org.enclosurefx.driver.io.bundle.v1;
  opens org.enclosurefx.driver.io.bundle.v1.driver;
  opens org.enclosurefx.driver.io.bundle.v1.math;
  opens org.enclosurefx.driver.io.bundle.v1.parameters;
}
