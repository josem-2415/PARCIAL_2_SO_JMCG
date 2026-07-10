package co.edu.os.simulator.view;

import co.edu.os.simulator.controller.AddressTranslationController;
import co.edu.os.simulator.model.translation.PageTableEntry;
import co.edu.os.simulator.model.translation.TranslationResult;
import co.edu.os.simulator.model.translation.TranslationStep;
import co.edu.os.simulator.util.InputValidator;
import co.edu.os.simulator.util.ValidationException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * Window for the address-translation simulator. Lets the user configure
 * the paging system (either by typing values or loading a TXT file),
 * inspect the generated page table, translate a virtual address and see
 * the full step-by-step breakdown of the translation.
 */
public final class AddressTranslationView {

    private final AddressTranslationController controller = new AddressTranslationController();

    private final TextField pagesField = new TextField();
    private final TextField framesField = new TextField();
    private final TextField pageSizeField = new TextField();
    private final TextField virtualAddressField = new TextField();

    private final TableView<PageTableEntry> pageTableView = new TableView<>();
    private final TableView<TranslationStep> stepsTableView = new TableView<>();
    private final Label resultLabel = new Label();

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Traducción de Direcciones Virtuales a Físicas");

        Label header = new Label("Configuración de Memoria");
        header.getStyleClass().add("section-title");

        GridPane configGrid = buildConfigGrid();

        Button loadFileButton = new Button("Cargar archivo TXT");
        loadFileButton.setOnAction(event -> loadFile(stage));

        Button applyConfigButton = new Button("Aplicar Configuración");
        applyConfigButton.setOnAction(event -> applyConfiguration());

        HBox configButtons = new HBox(10, applyConfigButton, loadFileButton);

        Label pageTableHeader = new Label("Tabla de Páginas");
        pageTableHeader.getStyleClass().add("section-title");
        configurePageTableColumns();
        pageTableView.setPrefHeight(180);

        Label translateHeader = new Label("Traducción de Dirección Virtual");
        translateHeader.getStyleClass().add("section-title");

        Label vaLabel = new Label("Dirección Virtual:");
        Button translateButton = new Button("Traducir");
        translateButton.setOnAction(event -> translateAddress());
        HBox translateBox = new HBox(10, vaLabel, virtualAddressField, translateButton);

        configureStepsTableColumns();
        stepsTableView.setPrefHeight(180);

        resultLabel.getStyleClass().add("result-label");
        resultLabel.setWrapText(true);

        VBox root = new VBox(14,
                header, configGrid, configButtons,
                pageTableHeader, pageTableView,
                translateHeader, translateBox,
                stepsTableView, resultLabel);
        root.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 720, 780);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    private GridPane buildConfigGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Número de páginas:"), 0, 0);
        grid.add(pagesField, 1, 0);
        grid.add(new Label("Número de marcos:"), 0, 1);
        grid.add(framesField, 1, 1);
        grid.add(new Label("Tamaño de página (bytes):"), 0, 2);
        grid.add(pageSizeField, 1, 2);

        pagesField.setPromptText("Ej: 16");
        framesField.setPromptText("Ej: 8");
        pageSizeField.setPromptText("Ej: 1024");
        return grid;
    }

    private void configurePageTableColumns() {
        TableColumn<PageTableEntry, Number> pageColumn = new TableColumn<>("Página");
        pageColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getPageNumber()));

        TableColumn<PageTableEntry, String> frameColumn = new TableColumn<>("Marco");
        frameColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().isValid() ? String.valueOf(data.getValue().getFrameNumber()) : "-"));

        TableColumn<PageTableEntry, String> validColumn = new TableColumn<>("Estado");
        validColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().isValid() ? "Cargada" : "No cargada"));

        pageTableView.getColumns().setAll(pageColumn, frameColumn, validColumn);
    }

    private void configureStepsTableColumns() {
        TableColumn<TranslationStep, Number> orderColumn = new TableColumn<>("#");
        orderColumn.setCellValueFactory(new PropertyValueFactory<>("order"));
        orderColumn.setPrefWidth(40);

        TableColumn<TranslationStep, String> titleColumn = new TableColumn<>("Paso");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setPrefWidth(200);

        TableColumn<TranslationStep, String> detailColumn = new TableColumn<>("Detalle");
        detailColumn.setCellValueFactory(new PropertyValueFactory<>("detail"));
        detailColumn.setPrefWidth(440);

        stepsTableView.getColumns().setAll(orderColumn, titleColumn, detailColumn);
    }

    private void applyConfiguration() {
        try {
            int pages = InputValidator.parsePositiveInt(pagesField.getText(), "Número de páginas");
            int frames = InputValidator.parsePositiveInt(framesField.getText(), "Número de marcos");
            int pageSize = InputValidator.parsePositiveInt(pageSizeField.getText(), "Tamaño de página");
            controller.configure(pages, frames, pageSize);
            refreshPageTable();
            resultLabel.setText("Configuración aplicada correctamente. Ya puede traducir una dirección virtual.");
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private void loadFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar archivo de configuración");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos de texto", "*.txt"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        try {
            var data = controller.loadConfigurationFromFile(file);
            pagesField.setText(String.valueOf(data.getPages()));
            framesField.setText(String.valueOf(data.getFrames()));
            pageSizeField.setText(String.valueOf(data.getPageSize()));
            virtualAddressField.setText(String.valueOf(data.getVirtualAddress()));
            refreshPageTable();
            resultLabel.setText("Archivo cargado correctamente.");
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private void refreshPageTable() {
        pageTableView.setItems(FXCollections.observableArrayList(controller.getPageTable().getEntries()));
    }

    private void translateAddress() {
        try {
            if (!controller.isConfigured()) {
                throw new ValidationException("Debe aplicar una configuración antes de traducir.");
            }
            int virtualAddress = InputValidator.parseNonNegativeInt(virtualAddressField.getText(), "Dirección virtual");
            TranslationResult result = controller.translate(virtualAddress);
            stepsTableView.setItems(FXCollections.observableArrayList(result.getSteps()));
            if (result.isPageFault()) {
                resultLabel.setText("FALLO DE PÁGINA: la página " + result.getPageNumber()
                        + " no está cargada en memoria física. No es posible obtener una dirección física.");
            } else {
                resultLabel.setText(String.format(
                        "Dirección virtual %d -> Página %d, Offset %d -> Marco %d -> Dirección física %d",
                        result.getVirtualAddress(), result.getPageNumber(), result.getOffset(),
                        result.getFrameNumber(), result.getPhysicalAddress()));
            }
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Error de validación");
        alert.showAndWait();
    }
}
