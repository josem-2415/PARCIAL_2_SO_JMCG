package co.edu.os.simulator.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsible for reading and parsing the two TXT input formats accepted
 * by the application:
 *
 * <pre>
 * Page replacement file:
 *   3
 *   7 0 1 2 0 3 0 4 2 3 0 3
 *
 * Address translation file:
 *   pageSize=1024
 *   frames=8
 *   pages=16
 *   virtualAddress=12000
 * </pre>
 *
 * <p>All I/O and parsing errors are translated into a {@link ValidationException}
 * so that callers only have to deal with a single, descriptive error type.</p>
 */
public final class FileLoader {

    private FileLoader() {
        // Utility class: no instances.
    }

    public static ReplacementFileData loadReplacementFile(File file) throws ValidationException {
        List<String> lines = readNonBlankLines(file);
        if (lines.size() < 2) {
            throw new ValidationException("The file must contain two lines: the number of frames and the reference string.");
        }
        int numberOfFrames = InputValidator.parsePositiveInt(lines.get(0), "Number of frames (line 1)");
        List<Integer> references = InputValidator.parseReferenceString(lines.get(1));
        return new ReplacementFileData(numberOfFrames, references);
    }

    public static TranslationFileData loadTranslationFile(File file) throws ValidationException {
        List<String> lines = readNonBlankLines(file);
        Map<String, String> values = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.split("=", 2);
            if (parts.length != 2) {
                throw new ValidationException("Invalid line in translation file (expected key=value): '" + line + "'");
            }
            values.put(parts[0].trim().toLowerCase(), parts[1].trim());
        }
        int pageSize = InputValidator.parsePositiveInt(values.get("pagesize"), "pageSize");
        int frames = InputValidator.parsePositiveInt(values.get("frames"), "frames");
        int pages = InputValidator.parsePositiveInt(values.get("pages"), "pages");
        int virtualAddress = InputValidator.parseNonNegativeInt(values.get("virtualaddress"), "virtualAddress");
        return new TranslationFileData(pageSize, frames, pages, virtualAddress);
    }

    private static List<String> readNonBlankLines(File file) throws ValidationException {
        if (file == null || !file.exists()) {
            throw new ValidationException("The selected file does not exist.");
        }
        try {
            List<String> allLines = Files.readAllLines(file.toPath());
            List<String> nonBlank = new ArrayList<>();
            for (String line : allLines) {
                if (!line.isBlank()) {
                    nonBlank.add(line.trim());
                }
            }
            if (nonBlank.isEmpty()) {
                throw new ValidationException("The file is empty.");
            }
            return nonBlank;
        } catch (IOException exception) {
            throw new ValidationException("The file could not be read: " + exception.getMessage(), exception);
        }
    }
}
