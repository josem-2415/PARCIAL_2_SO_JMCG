package co.edu.os.simulator.view.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Central place responsible for switching the application's single
 * primary {@link Stage} between the three FXML screens declared in
 * {@link FxmlPath}.
 *
 * <p>Without a scene manager, every controller would need its own copy
 * of "how to load an FXML file, build a Scene, attach the stylesheet
 * and show it" — exactly the kind of duplicated, easy-to-typo code this
 * class exists to remove. Controllers simply call
 * {@code SceneManager.getInstance().switchTo(FxmlPath.PAGE_REPLACEMENT)}
 * and never touch {@link FXMLLoader} directly.</p>
 *
 * <p>Implemented as a classic Singleton: exactly one instance exists
 * per running application, created once in {@code Main.start(Stage)}
 * and tied to that one primary stage for the lifetime of the app.</p>
 */
public final class SceneManager {

    private static final String STYLESHEET_PATH = "/styles/application.css";

    private static SceneManager instance;

    private final Stage primaryStage;

    private SceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Creates the single {@code SceneManager} instance for this
     * application run. Must be called exactly once, from
     * {@code Main.start(Stage)}, before any call to
     * {@link #getInstance()} or {@link #switchTo(FxmlPath)}.
     *
     * @throws IllegalStateException if called more than once.
     */
    public static SceneManager initialize(Stage primaryStage) {
        if (instance != null) {
            throw new IllegalStateException("SceneManager has already been initialized.");
        }
        instance = new SceneManager(primaryStage);
        return instance;
    }

    /**
     * @return the single {@code SceneManager} instance.
     * @throws IllegalStateException if {@link #initialize(Stage)} has
     * not been called yet.
     */
    public static SceneManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SceneManager.initialize(Stage) must be called before getInstance().");
        }
        return instance;
    }

    /**
     * @return the single primary stage that every screen is rendered
     * into. Controllers that need a {@code Window} owner for a dialog
     * (e.g. {@link javafx.stage.FileChooser}) can use this instead of
     * keeping their own stage reference.
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Loads the FXML file referenced by {@code fxmlPath}, builds a new
     * {@link Scene} sized and titled according to that constant,
     * attaches the shared application stylesheet, and swaps it into the
     * primary stage. This is the single method every controller in the
     * application uses to navigate.
     *
     * @throws IllegalStateException if the FXML file cannot be found or
     * fails to load.
     */
    public void switchTo(FxmlPath fxmlPath) {
        URL location = SceneManager.class.getResource(fxmlPath.getPath());
        if (location == null) {
            throw new IllegalStateException("FXML resource not found on the classpath: " + fxmlPath.getPath());
        }

        try {
            Parent root = new FXMLLoader(location).load();

            Scene scene = new Scene(root, fxmlPath.getWidth(), fxmlPath.getHeight());
            URL stylesheet = SceneManager.class.getResource(STYLESHEET_PATH);
            if (stylesheet != null) {
                scene.getStylesheets().add(stylesheet.toExternalForm());
            }

            primaryStage.setTitle(fxmlPath.getTitle());
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load FXML: " + fxmlPath.getPath(), exception);
        }
    }
}
