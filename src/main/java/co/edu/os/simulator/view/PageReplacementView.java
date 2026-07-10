package co.edu.os.simulator.view;

import co.edu.os.simulator.controller.PageReplacementController;
import co.edu.os.simulator.model.algorithm.AlgorithmType;
import co.edu.os.simulator.model.replacement.ComparisonResult;
import co.edu.os.simulator.model.replacement.FrameState;
import co.edu.os.simulator.model.replacement.SimulationResult;
import co.edu.os.simulator.util.InputValidator;
import co.edu.os.simulator.util.ValidationException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

/**
 * Window for the page-replacement simulator. Lets the user configure the
 * number of frames and the reference string (typed or loaded from a TXT
 * file), run a single algorithm (FIFO, LRU or OPT) or compare all three
 * side by side over the exact same input.
 */
public final class PageReplacementView {

    private static final String COMPARE_OPTION = "Comparar los 3 algoritmos";

    private final PageReplacementController controller = new PageReplacementController();

    private final TextField framesField = new TextField();
    private final TextField referencesField = new TextField();
    private final ChoiceBox<String> algorithmChoice = new ChoiceBox<>();

    private final TabPane resultsTabPane = new TabPane();
    private final Label summaryLabel = new Label();

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Simulador de Reemplazo de Páginas");

        Label header = new Label("Configuración");
        header.getStyleClass().add("section-title");

        GridPane configGrid = new GridPane();
        configGrid.setHgap(10);
        configGrid.setVgap(10);
        configGrid.add(new Label("Número de marcos:"), 0, 0);
        configGrid.add(framesField, 1, 0);
        configGrid.add(new Label("Cadena de referencias:"), 0, 1);
        configGrid.add(referencesField, 1, 1);
        configGrid.add(new Label("Algoritmo:"), 0, 2);
        configGrid.add(algorithmChoice, 1, 2);

        framesField.setPromptText("Ej: 3");
        referencesField.setPromptText("Ej: 7 0 1 2 0 3 0 4 2 3 0 3");
        algorithmChoice.setItems(FXCollections.observableArrayList(
                AlgorithmType.FIFO.getDisplayName(),
                AlgorithmType.LRU.getDisplayName(),
                AlgorithmType.OPT.getDisplayName(),
                COMPARE_OPTION));
        algorithmChoice.getSelectionModel().selectFirst();

        Button loadFileButton = new Button("Cargar archivo TXT");
        loadFileButton.setOnAction(event -> loadFile(stage));

        Button runButton = new Button("Ejecutar Simulación");
        runButton.setOnAction(event -> runSimulation());

        HBox actions = new HBox(10, runButton, loadFileButton);

        summaryLabel.getStyleClass().add("result-label");
        summaryLabel.setWrapText(true);

        resultsTabPane.setPrefHeight(360);

        VBox root = new VBox(14, header, configGrid, actions, summaryLabel, resultsTabPane);
        root.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 780, 620);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private void loadFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar archivo de referencias");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos de texto", "*.txt"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        try {
            var data = controller.loadFromFile(file);
            framesField.setText(String.valueOf(data.getNumberOfFrames()));
            StringBuilder builder = new StringBuilder();
            for (int reference : data.getReferences()) {
                builder.append(reference).append(' ');
            }
            referencesField.setText(builder.toString().trim());
            summaryLabel.setText("Archivo cargado correctamente.");
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private void runSimulation() {
        try {
            int numberOfFrames = InputValidator.parsePositiveInt(framesField.getText(), "Número de marcos");
            List<Integer> references = InputValidator.parseReferenceString(referencesField.getText());
            String selected = algorithmChoice.getValue();

            resultsTabPane.getTabs().clear();

            if (COMPARE_OPTION.equals(selected)) {
                ComparisonResult comparison = controller.runComparison(references, numberOfFrames);
                resultsTabPane.getTabs().add(buildResultTab(comparison.getFifoResult()));
                resultsTabPane.getTabs().add(buildResultTab(comparison.getLruResult()));
                resultsTabPane.getTabs().add(buildResultTab(comparison.getOptResult()));
                summaryLabel.setText(String.format(
                        "Comparación completa. FIFO: %d fallos (%.1f%%) | LRU: %d fallos (%.1f%%) | OPT: %d fallos (%.1f%%) -> Mejor algoritmo: %s",
                        comparison.getFifoResult().getFaults(), comparison.getFifoResult().getFaultPercentage(),
                        comparison.getLruResult().getFaults(), comparison.getLruResult().getFaultPercentage(),
                        comparison.getOptResult().getFaults(), comparison.getOptResult().getFaultPercentage(),
                        comparison.getBestAlgorithmName()));
            } else {
                AlgorithmType type = resolveAlgorithmType(selected);
                SimulationResult result = controller.runSingle(type, references, numberOfFrames);
                resultsTabPane.getTabs().add(buildResultTab(result));
                summaryLabel.setText(buildSummaryText(result));
            }
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private AlgorithmType resolveAlgorithmType(String displayName) {
        for (AlgorithmType type : AlgorithmType.values()) {
            if (type.getDisplayName().equals(displayName)) {
                return type;
            }
        }
        throw new IllegalStateException("Unknown algorithm selection: " + displayName);
    }

    private String buildSummaryText(SimulationResult result) {
        return String.format("%s -> Hits: %d | Fallos: %d | Reemplazos: %d | %% de fallos: %.1f%%",
                result.getAlgorithmName(), result.getHits(), result.getFaults(),
                result.getReplacements(), result.getFaultPercentage());
    }

    private Tab buildResultTab(SimulationResult result) {
        TableView<FrameState> table = new TableView<>();

        TableColumn<FrameState, Number> stepColumn = new TableColumn<>("#");
        stepColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getStep()));
        stepColumn.setPrefWidth(40);

        TableColumn<FrameState, Number> pageColumn = new TableColumn<>("Referencia");
        pageColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getReferencedPage()));

        TableColumn<FrameState, String> framesColumn = new TableColumn<>("Estado de los marcos");
        framesColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(formatFrames(data.getValue())));
        framesColumn.setPrefWidth(260);

        TableColumn<FrameState, String> outcomeColumn = new TableColumn<>("Resultado");
        outcomeColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().isHit() ? "HIT" : "FALLO"));

        TableColumn<FrameState, String> evictedColumn = new TableColumn<>("Página reemplazada");
        evictedColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getEvictedPage() == null ? "-" : String.valueOf(data.getValue().getEvictedPage())));

        table.getColumns().setAll(stepColumn, pageColumn, framesColumn, outcomeColumn, evictedColumn);
        table.setItems(FXCollections.observableArrayList(result.getSteps()));

        Label statsLabel = new Label(buildSummaryText(result));
        statsLabel.getStyleClass().add("result-label");
        statsLabel.setWrapText(true);
        statsLabel.setPadding(new Insets(8, 0, 0, 0));

        VBox content = new VBox(8, table, statsLabel);
        content.setPadding(new Insets(8));

        Tab tab = new Tab(result.getAlgorithmName());
        tab.setClosable(false);
        tab.setContent(content);
        return tab;
    }

    private String formatFrames(FrameState state) {
        StringBuilder builder = new StringBuilder("[ ");
        for (Integer value : state.getFrames()) {
            builder.append(value == -1 ? "_" : value).append(' ');
        }
        return builder.append(']').toString();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Error de validación");
        alert.showAndWait();
    }
}
