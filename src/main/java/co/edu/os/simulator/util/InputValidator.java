package co.edu.os.simulator.util;

import java.util.List;

/**
 * Centralises the validation rules used across the application, so that
 * neither the controllers nor the views have to repeat parsing and range
 * checks (avoids duplicated code and keeps validation consistent).
 */
public final class InputValidator {

    private InputValidator() {
        // Utility class: no instances.
    }

    public static int parsePositiveInt(String rawValue, String fieldName) throws ValidationException {
        int value = parseInt(rawValue, fieldName);
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be a positive integer (received " + value + ").");
        }
        return value;
    }

    public static int parseNonNegativeInt(String rawValue, String fieldName) throws ValidationException {
        int value = parseInt(rawValue, fieldName);
        if (value < 0) {
            throw new ValidationException(fieldName + " must be zero or a positive integer (received " + value + ").");
        }
        return value;
    }

    private static int parseInt(String rawValue, String fieldName) throws ValidationException {
        if (rawValue == null || rawValue.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException exception) {
            throw new ValidationException(fieldName + " must be a valid integer (received '" + rawValue + "').", exception);
        }
    }

    public static List<Integer> parseReferenceString(String rawValue) throws ValidationException {
        if (rawValue == null || rawValue.isBlank()) {
            throw new ValidationException("The reference string is required.");
        }
        String[] tokens = rawValue.trim().split("\\s+");
        List<Integer> references = new java.util.ArrayList<>();
        for (String token : tokens) {
            try {
                references.add(Integer.parseInt(token));
            } catch (NumberFormatException exception) {
                throw new ValidationException("'" + token + "' is not a valid page number in the reference string.", exception);
            }
        }
        if (references.isEmpty()) {
            throw new ValidationException("The reference string must contain at least one page number.");
        }
        return references;
    }

    public static void validateFramesNotGreaterThanUniquePages(int numberOfFrames, List<Integer> references) throws ValidationException {
        if (numberOfFrames <= 0) {
            throw new ValidationException("The number of frames must be a positive integer.");
        }
        if (references == null || references.isEmpty()) {
            throw new ValidationException("The reference string must contain at least one page number.");
        }
    }
}
