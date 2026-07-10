package co.edu.os.simulator.controller;

import co.edu.os.simulator.model.translation.AddressTranslator;
import co.edu.os.simulator.model.translation.MemoryConfiguration;
import co.edu.os.simulator.model.translation.PageTable;
import co.edu.os.simulator.model.translation.TranslationResult;
import co.edu.os.simulator.util.FileLoader;
import co.edu.os.simulator.util.TranslationFileData;
import co.edu.os.simulator.util.ValidationException;

import java.io.File;

/**
 * Mediates between the address-translation view and the translation
 * domain model. Owns the current {@link MemoryConfiguration} and
 * {@link PageTable}, and exposes simple operations the view can call
 * without knowing anything about paging arithmetic.
 */
public final class AddressTranslationController {

    private final AddressTranslator translator = new AddressTranslator();

    private MemoryConfiguration configuration;
    private PageTable pageTable;

    public void configure(int numberOfPages, int numberOfFrames, int pageSize) {
        this.configuration = new MemoryConfiguration(numberOfPages, numberOfFrames, pageSize);
        this.pageTable = PageTable.buildDefault(configuration);
    }

    public TranslationFileData loadConfigurationFromFile(File file) throws ValidationException {
        TranslationFileData data = FileLoader.loadTranslationFile(file);
        configure(data.getPages(), data.getFrames(), data.getPageSize());
        return data;
    }

    public TranslationResult translate(int virtualAddress) throws ValidationException {
        if (configuration == null || pageTable == null) {
            throw new ValidationException("The memory configuration must be set before translating an address.");
        }
        try {
            return translator.translate(virtualAddress, configuration, pageTable);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage(), exception);
        }
    }

    public MemoryConfiguration getConfiguration() {
        return configuration;
    }

    public PageTable getPageTable() {
        return pageTable;
    }

    public boolean isConfigured() {
        return configuration != null && pageTable != null;
    }
}
