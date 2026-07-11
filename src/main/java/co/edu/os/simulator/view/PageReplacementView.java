package co.edu.os.simulator.view;

import co.edu.os.simulator.controller.PageReplacementController;
import co.edu.os.simulator.model.algorithm.AlgorithmType;
import co.edu.os.simulator.model.replacement.ComparisonResult;
import co.edu.os.simulator.model.replacement.FrameState;
import co.edu.os.simulator.model.replacement.SimulationResult;
import co.edu.os.simulator.util.InputValidator;
import co.edu.os.simulator.util.ValidationException;
import co.edu.os.simulator.view.navigation.FxmlPath;
import co.edu.os.simulator.view.navigation.SceneManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Controller for {@code /fxml/PageReplacementView.fxml}. Declared as
 * that file's {@code fx:controller}, so {@link javafx.fxml.FXMLLoader}
 * instantiates it automatically whenever {@link SceneManager} switches
 * to {@link FxmlPath#PAGE_REPLACEMENT}.
 *
 * <p>The static layout (fields, buttons, choice box) is entirely
 * defined in the FXML file. The only UI construction left in Java is
 * inside {@link #buildResultTab(SimulationResult)}, and that is
 * unavoidable: the number of result tabs and table rows depends on the
 * outcome of a simulation the user just ran, so it cannot be known
 * ahead of time and declared statically in FXML.</p>
 */
public final class PageReplacementView {

    private static final String COMPARE_OPTION = "Comparar los 3 algoritmos";

    private final PageReplacementController controller = new PageReplacementController();

    @FXML private TextField framesField;
    @FXML private TextField referencesField;
    @FXML private ChoiceBox<String> algorithmChoice;
    @FXML private Label summaryLabel;
    @FXML private TabPane resultsTabPane;

    @FXML
    private void initialize() {
        algorithmChoice.setItems(FXCollections.observableArrayList(
                AlgorithmType.FIFO.getDisplayName(),
                AlgorithmType.LRU.getDisplayName(),
                AlgorithmType.OPT.getDisplayName(),
                COMPARE_OPTION));
        algorithmChoice.getSelectionModel().selectFirst();
    }

    @FXML
    private void loadFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar archivo de referencias");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos de texto", "*.txt"));
        File file = chooser.showOpenDialog(SceneManager.getInstance().getPrimaryStage());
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

    @FXML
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

    /**
     * Builds one result tab (table + statistics) dynamically. This is
     * intentionally not in FXML: the content depends on runtime data
     * (the simulation result) that does not exist until the user clicks
     * "Ejecutar Simulación".
     */
    private Tab buildResultTab(SimulationResult result) {
        TableView<FrameState> table = new TableView<>();

        TableColumn<FrameState, Number> stepColumn = new TableColumn<>("#");
        stepColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getStep()));
        stepColumn.setPrefWidth(40);

        TableColumn<FrameState, Number> pageColumn = new TableColumn<>("Referencia");
        pageColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getReferencedPage()));

        TableColumn<FrameState, String> framesColumn = new TableColumn<>("Estado de los marcos");
        framesColumn.setCellValueFactory(data -> new SimpleStringProperty(formatFrames(data.getValue())));
        framesColumn.setPrefWidth(260);

        TableColumn<FrameState, String> outcomeColumn = new TableColumn<>("Resultado");
        outcomeColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isHit() ? "HIT" : "FALLO"));

        TableColumn<FrameState, String> evictedColumn = new TableColumn<>("Página reemplazada");
        evictedColumn.setCellValueFactory(data -> new SimpleStringProperty(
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

    @FXML
    private void goToMainMenu() {
        SceneManager.getInstance().switchTo(FxmlPath.MAIN_MENU);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Error de validación");
        alert.showAndWait();
    }
}
