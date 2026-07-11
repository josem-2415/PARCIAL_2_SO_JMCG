package co.edu.os.simulator.view;

import co.edu.os.simulator.view.navigation.FxmlPath;
import co.edu.os.simulator.view.navigation.SceneManager;
import javafx.fxml.FXML;

/**
 * Controller for {@code /fxml/MainView.fxml}: the main menu of the
 * application. Declared as the FXML file's {@code fx:controller}, so
 * {@link javafx.fxml.FXMLLoader} instantiates it automatically (no
 * constructor arguments needed anymore — navigation, including closing
 * the application, goes entirely through {@link SceneManager}).
 */
public final class MainView {

    @FXML
    private void openTranslationSimulator() {
        SceneManager.getInstance().switchTo(FxmlPath.ADDRESS_TRANSLATION);
    }

    @FXML
    private void openReplacementSimulator() {
        SceneManager.getInstance().switchTo(FxmlPath.PAGE_REPLACEMENT);
    }

    @FXML
    private void exitApplication() {
        SceneManager.getInstance().getPrimaryStage().close();
    }
}
