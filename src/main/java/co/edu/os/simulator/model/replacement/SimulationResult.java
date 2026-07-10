package co.edu.os.simulator.model.replacement;

import java.util.Collections;
import java.util.List;

/**
 * Immutable object that aggregates the complete outcome of running a page
 * replacement algorithm over a reference string: the step-by-step frame
 * states plus the summary statistics (hits, faults, replacements and
 * fault percentage).
 */
public final class SimulationResult {

    private final String algorithmName;
    private final int numberOfFrames;
    private final List<Integer> references;
    private final List<FrameState> steps;
    private final int hits;
    private final int faults;
    private final int replacements;
    private final double faultPercentage;

    public SimulationResult(String algorithmName, int numberOfFrames, List<Integer> references,
                             List<FrameState> steps, int hits, int faults, int replacements, double faultPercentage) {
        this.algorithmName = algorithmName;
        this.numberOfFrames = numberOfFrames;
        this.references = Collections.unmodifiableList(references);
        this.steps = Collections.unmodifiableList(steps);
        this.hits = hits;
        this.faults = faults;
        this.replacements = replacements;
        this.faultPercentage = faultPercentage;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getNumberOfFrames() {
        return numberOfFrames;
    }

    public List<Integer> getReferences() {
        return references;
    }

    public List<FrameState> getSteps() {
        return steps;
    }

    public int getHits() {
        return hits;
    }

    public int getFaults() {
        return faults;
    }

    public int getReplacements() {
        return replacements;
    }

    public double getFaultPercentage() {
        return faultPercentage;
    }
}
