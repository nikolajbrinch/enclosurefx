package org.enclosurefx.app;

import javafx.application.Application;
import javafx.stage.Stage;
import org.enclosurefx.application.context.ApplicationContext;
import org.enclosurefx.application.context.ApplicationContextFactory;
import org.enclosurefx.ui.context.UiContext;
import org.enclosurefx.ui.context.UiContextFactory;
import org.enclosurefx.ui.platform.PlatformUiFactory;

public final class EnclosureFxApplication
    extends Application {

  private ApplicationContext applicationContext;
  private UiContext uiContext;

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void init() throws Exception {
    applicationContext =
        ApplicationContextFactory.create();
  }

  @Override
  public void start(Stage stage) {
    var platformUi = PlatformUiFactory.getPlatformUi();
    platformUi.configure();

    uiContext = UiContextFactory.create(applicationContext, platformUi);

    uiContext.workspaceWindowManager()
        .startWorkspace(stage);
  }

  @Override
  public void stop() {
    ApplicationShutdown.close(applicationContext);
  }
}
