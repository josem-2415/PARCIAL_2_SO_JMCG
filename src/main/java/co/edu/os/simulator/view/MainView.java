package co.edu.os.simulator.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main menu of the application. Offers access to the two independent
 * simulators and an exit action. Each simulator opens in its own
 * {@link Stage}, keeping the two features completely decoupled.
 */
public final class MainView {

    private final Stage primaryStage;

    public MainView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void show() {
        Label title = new Label("Administración de Memoria");
        title.getStyleClass().add("main-title");

        Label subtitle = new Label("Simuladores de Sistemas Operativos");
        subtitle.getStyleClass().add("main-subtitle");

        Button translationButton = new Button("Traducción de Direcciones");
        translationButton.getStyleClass().add("menu-button");
        translationButton.setMaxWidth(Double.MAX_VALUE);
        translationButton.setOnAction(event -> new AddressTranslationView().show());

        Button replacementButton = new Button("Reemplazo de Páginas");
        replacementButton.getStyleClass().add("menu-button");
        replacementButton.setMaxWidth(Double.MAX_VALUE);
        replacementButton.setOnAction(event -> new PageReplacementView().show());

        Button exitButton = new Button("Salir");
        exitButton.getStyleClass().add("menu-button-secondary");
        exitButton.setMaxWidth(Double.MAX_VALUE);
        exitButton.setOnAction(event -> primaryStage.close());

        VBox root = new VBox(16, title, subtitle, translationButton, replacementButton, exitButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.getStyleClass().add("main-root");

        Scene scene = new Scene(root, 480, 400);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

        primaryStage.setTitle("Administración de Memoria");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
