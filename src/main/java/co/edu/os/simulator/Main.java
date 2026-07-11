package co.edu.os.simulator;

import co.edu.os.simulator.view.navigation.FxmlPath;
import co.edu.os.simulator.view.navigation.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Application entry point. Initializes the {@link SceneManager} with
 * the primary stage and asks it to display the main menu; from that
 * point on, all navigation between screens goes through the
 * SceneManager, never through {@code Main} again.
 */
public final class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.initialize(primaryStage);
        SceneManager.getInstance().switchTo(FxmlPath.MAIN_MENU);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
