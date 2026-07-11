package co.edu.os.simulator.view.navigation;

/**
 * Enumerates every FXML screen the application can display, together
 * with the classpath location of its {@code .fxml} file, the window
 * title to show while it is active, and the preferred scene size.
 *
 * <p>{@link SceneManager} is the only class that reads these values.
 * Every other class navigates purely by referring to one of these
 * constants (e.g. {@code FxmlPath.PAGE_REPLACEMENT}) — nobody else in
 * the codebase types a raw {@code "/fxml/..."} string, which avoids
 * typos and keeps all paths in exactly one place.</p>
 */
public enum FxmlPath {

    MAIN_MENU(
            "/fxml/MainView.fxml",
            "Administración de Memoria",
            480, 400),

    ADDRESS_TRANSLATION(
            "/fxml/AddressTranslationView.fxml",
            "Traducción de Direcciones Virtuales a Físicas",
            720, 780),

    PAGE_REPLACEMENT(
            "/fxml/PageReplacementView.fxml",
            "Simulador de Reemplazo de Páginas",
            780, 620);

    private final String path;
    private final String title;
    private final double width;
    private final double height;

    FxmlPath(String path, String title, double width, double height) {
        this.path = path;
        this.title = title;
        this.width = width;
        this.height = height;
    }

    /**
     * @return the classpath location of the {@code .fxml} file, e.g.
     * {@code "/fxml/MainView.fxml"}, ready to be passed to
     * {@code Class#getResource(String)}.
     */
    public String getPath() {
        return path;
    }

    /**
     * @return the window title to display while this screen is active.
     */
    public String getTitle() {
        return title;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
