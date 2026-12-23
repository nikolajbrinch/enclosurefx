module org.enclosurefx.catalog {
  requires org.enclosurefx.domain;
  requires org.enclosurefx.model.codec;
  requires tools.jackson.databind;
  exports org.enclosurefx.catalog.v1;
  opens org.enclosurefx.catalog.v1;
}
