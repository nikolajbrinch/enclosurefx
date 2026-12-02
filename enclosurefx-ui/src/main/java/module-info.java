module org.enclosurefx.ui {
  requires nsmenufx;
  requires javafx.controls;
  requires javafx.fxml;
  requires org.apache.logging.log4j;
  requires org.enclosurefx.application;
  requires org.enclosurefx.physics.sealed;
  requires org.enclosurefx.physics.vented;
  requires org.enclosurefx.domain;
  requires org.enclosurefx.physics;
  requires org.enclosurefx.persistence;
  requires static org.jspecify;
  requires org.enclosurefx.math;
  requires org.enclosurefx.kernel;
  requires org.enclosurefx.workspace;
  requires org.enclosurefx.serialization;
  exports org.enclosurefx.ui.context;
  exports org.enclosurefx.ui.workspace;
  exports org.enclosurefx.ui.actions;
  exports org.enclosurefx.ui.platform;
  opens org.enclosurefx.ui.i18n;
  opens org.enclosurefx.ui.design to javafx.fxml;
  opens org.enclosurefx.ui.driver to javafx.fxml;
  opens org.enclosurefx.ui.graph to javafx.fxml;
  opens org.enclosurefx.ui.menu to javafx.fxml;
  opens org.enclosurefx.ui.settings to javafx.fxml;
  opens org.enclosurefx.ui.workspace to javafx.fxml;
  opens org.enclosurefx.ui.units to javafx.fxml;
}
