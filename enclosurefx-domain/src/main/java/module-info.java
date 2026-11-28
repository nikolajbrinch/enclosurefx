module org.enclosurefx.domain {
  requires transitive org.enclosurefx.math;
  requires static org.jspecify;

  exports org.enclosurefx.domain.catalog;
  exports org.enclosurefx.domain.driver;
  exports org.enclosurefx.domain.enclosure;
  exports org.enclosurefx.domain.filter;
  exports org.enclosurefx.domain.loudspeaker;
  exports org.enclosurefx.domain.parameter;
  exports org.enclosurefx.domain.port;
  exports org.enclosurefx.domain.quantity;
  exports org.enclosurefx.domain.signal;
}
