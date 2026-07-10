package co.edu.os.simulator;

/**
 * Real entry point of the packaged JAR.
 *
 * <p>This class intentionally does NOT extend {@code javafx.application.Application}.
 * When a fat/shaded JAR is launched with {@code java -jar app.jar}, the JVM
 * inspects whether the class containing {@code main()} extends
 * {@code Application}; if it does and JavaFX is only on the classpath
 * (not the module path, which is the case for a shaded JAR), the launch
 * fails with "JavaFX runtime components are missing". Delegating to
 * {@link Main#main(String[])} from this separate class avoids that check
 * entirely while keeping {@link Main} as the conceptual JavaFX application
 * class used by {@code mvn javafx:run} during development.</p>
 */
public final class Launcher {

    public static void main(String[] args) {
        Main.main(args);
    }
}
