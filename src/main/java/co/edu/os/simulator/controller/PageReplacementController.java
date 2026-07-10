package co.edu.os.simulator.controller;

import co.edu.os.simulator.model.algorithm.AlgorithmType;
import co.edu.os.simulator.model.algorithm.FIFOAlgorithm;
import co.edu.os.simulator.model.algorithm.LRUAlgorithm;
import co.edu.os.simulator.model.algorithm.OPTAlgorithm;
import co.edu.os.simulator.model.algorithm.PageReplacementAlgorithm;
import co.edu.os.simulator.model.replacement.ComparisonResult;
import co.edu.os.simulator.model.replacement.SimulationResult;
import co.edu.os.simulator.util.FileLoader;
import co.edu.os.simulator.util.InputValidator;
import co.edu.os.simulator.util.ReplacementFileData;
import co.edu.os.simulator.util.ValidationException;

import java.io.File;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Mediates between the page-replacement view and the replacement domain
 * model. Holds one instance of every supported {@link PageReplacementAlgorithm}
 * (registered by {@link AlgorithmType}) and dispatches simulation
 * requests polymorphically, without any if/else chain over algorithm
 * names.
 */
public final class PageReplacementController {

    private final Map<AlgorithmType, PageReplacementAlgorithm> algorithms = new EnumMap<>(AlgorithmType.class);

    public PageReplacementController() {
        algorithms.put(AlgorithmType.FIFO, new FIFOAlgorithm());
        algorithms.put(AlgorithmType.LRU, new LRUAlgorithm());
        algorithms.put(AlgorithmType.OPT, new OPTAlgorithm());
    }

    public SimulationResult runSingle(AlgorithmType type, List<Integer> references, int numberOfFrames) throws ValidationException {
        InputValidator.validateFramesNotGreaterThanUniquePages(numberOfFrames, references);
        PageReplacementAlgorithm algorithm = algorithms.get(type);
        return algorithm.simulate(references, numberOfFrames);
    }

    public ComparisonResult runComparison(List<Integer> references, int numberOfFrames) throws ValidationException {
        InputValidator.validateFramesNotGreaterThanUniquePages(numberOfFrames, references);
        SimulationResult fifo = algorithms.get(AlgorithmType.FIFO).simulate(references, numberOfFrames);
        SimulationResult lru = algorithms.get(AlgorithmType.LRU).simulate(references, numberOfFrames);
        SimulationResult opt = algorithms.get(AlgorithmType.OPT).simulate(references, numberOfFrames);
        return new ComparisonResult(fifo, lru, opt);
    }

    public ReplacementFileData loadFromFile(File file) throws ValidationException {
        return FileLoader.loadReplacementFile(file);
    }
}
