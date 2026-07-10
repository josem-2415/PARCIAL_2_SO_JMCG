package co.edu.os.simulator.util;

/**
 * Checked exception thrown whenever user input (typed values or the
 * contents of a loaded TXT file) fails validation. Kept as a distinct
 * type so that the view layer can catch it specifically and show a
 * friendly error dialog, instead of a generic stack trace.
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
