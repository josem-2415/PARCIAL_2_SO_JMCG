package co.edu.os.simulator.view;

import co.edu.os.simulator.controller.AddressTranslationController;
import co.edu.os.simulator.model.translation.PageTableEntry;
import co.edu.os.simulator.model.translation.TranslationResult;
import co.edu.os.simulator.model.translation.TranslationStep;
import co.edu.os.simulator.util.InputValidator;
import co.edu.os.simulator.util.ValidationException;
import co.edu.os.simulator.view.navigation.FxmlPath;
import co.edu.os.simulator.view.navigation.SceneManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Controller for {@code /fxml/AddressTranslationView.fxml}. Declared as
 * that file's {@code fx:controller}, so {@link javafx.fxml.FXMLLoader}
 * instantiates it automatically whenever {@link SceneManager} switches
 * to {@link FxmlPath#ADDRESS_TRANSLATION}.
 *
 * <p>Contains only behaviour: reading field values, calling
 * {@link AddressTranslationController}, and pushing results back into
 * the controls injected by {@link FXML}. All structure, layout and
 * styling live exclusively in the FXML file; the only Java-side UI code
 * left is the {@code cellValueFactory} wiring inside {@link #initialize()},
 * because FXML cannot express Java lambdas.</p>
 */
public final class AddressTranslationView {

    private final AddressTranslationController controller = new AddressTranslationController();

    @FXML private TextField pagesField;
    @FXML private TextField framesField;
    @FXML private TextField pageSizeField;
    @FXML private TextField virtualAddressField;

    @FXML private TableView<PageTableEntry> pageTableView;
    @FXML private TableColumn<PageTableEntry, Number> pageColumn;
    @FXML private TableColumn<PageTableEntry, String> frameColumn;
    @FXML private TableColumn<PageTableEntry, String> validColumn;

    @FXML private TableView<TranslationStep> stepsTableView;
    @FXML private TableColumn<TranslationStep, Number> orderColumn;
    @FXML private TableColumn<TranslationStep, String> titleColumn;
    @FXML private TableColumn<TranslationStep, String> detailColumn;

    @FXML private Label resultLabel;

    /**
     * Called automatically by {@link javafx.fxml.FXMLLoader} right
     * after the FXML fields above have been injected. Only responsible
     * for wiring the table columns to the model getters; this is the
     * one piece of table configuration that genuinely cannot be
     * expressed in FXML.
     */
    @FXML
    private void initialize() {
        pageColumn.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getPageNumber()));
        frameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isValid()
                        ? String.valueOf(data.getValue().getFrameNumber()) : "-"));
        validColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isValid() ? "Cargada" : "No cargada"));

        orderColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getOrder()));
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));
        detailColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDetail()));
    }

    @FXML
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

    @FXML
    private void loadFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar archivo de configuración");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos de texto", "*.txt"));
        File file = chooser.showOpenDialog(SceneManager.getInstance().getPrimaryStage());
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

    @FXML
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
