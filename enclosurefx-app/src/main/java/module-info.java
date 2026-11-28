module org.enclosurefx.app {
  requires javafx.controls;
  requires org.apache.logging.log4j.core;
  requires org.enclosurefx.ui;
  requires org.enclosurefx.application;
  exports org.enclosurefx.app to javafx.graphics;
}
