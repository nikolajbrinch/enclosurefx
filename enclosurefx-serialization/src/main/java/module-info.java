module org.enclosurefx.serialization {
  requires org.enclosurefx.platform;
  requires org.enclosurefx.workspace;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.driver.catalog.domain;
  requires org.jspecify;
  requires tools.jackson.databind;
  requires static org.mapstruct;
  requires static java.compiler;

  exports org.enclosurefx.serialization.v1.serialization;
  exports org.enclosurefx.serialization.v1.catalog;
  exports org.enclosurefx.serialization.v1.driver;
  opens org.enclosurefx.serialization.v1.driver;
  opens org.enclosurefx.serialization.v1.enclosure;
  opens org.enclosurefx.serialization.v1.filter;
  opens org.enclosurefx.serialization.v1.loudspeaker;
  opens org.enclosurefx.serialization.v1.math;
  opens org.enclosurefx.serialization.v1.parameters;
  opens org.enclosurefx.serialization.v1.port;
  opens org.enclosurefx.serialization.v1.quantity;
  opens org.enclosurefx.serialization.v1.workspace;
  opens org.enclosurefx.serialization.v1.catalog;
  exports org.enclosurefx.serialization.v1;
}
