module org.enclosurefx.model.codec {
  requires org.enclosurefx.domain;
  requires org.enclosurefx.math;
  requires tools.jackson.databind;
  requires static org.mapstruct;
  requires static java.compiler;

  exports org.enclosurefx.model.codec.v1.driver;
  exports org.enclosurefx.model.codec.v1.math;
  exports org.enclosurefx.model.codec.v1.parameters;
  exports org.enclosurefx.model.codec.v1.quantity;

  opens org.enclosurefx.model.codec.v1.driver;
  opens org.enclosurefx.model.codec.v1.math;
  opens org.enclosurefx.model.codec.v1.parameters;
}
