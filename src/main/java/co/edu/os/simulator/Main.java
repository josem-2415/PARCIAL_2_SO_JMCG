package co.edu.os.simulator;

import co.edu.os.simulator.view.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Application entry point. Delegates directly to {@link MainView}: the
 * JavaFX {@link Application} class itself has no business logic, keeping
 * bootstrapping and presentation cleanly separated.
 */
public final class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        new MainView(primaryStage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
