package co.edu.os.simulator.model.replacement;

/**
 * Bundles the {@link SimulationResult} produced by FIFO, LRU and OPT over
 * the exact same reference string and number of frames, so that the view
 * can render a side-by-side comparison.
 */
public final class ComparisonResult {

    private final SimulationResult fifoResult;
    private final SimulationResult lruResult;
    private final SimulationResult optResult;

    public ComparisonResult(SimulationResult fifoResult, SimulationResult lruResult, SimulationResult optResult) {
        this.fifoResult = fifoResult;
        this.lruResult = lruResult;
        this.optResult = optResult;
    }

    public SimulationResult getFifoResult() {
        return fifoResult;
    }

    public SimulationResult getLruResult() {
        return lruResult;
    }

    public SimulationResult getOptResult() {
        return optResult;
    }

    /**
     * @return the name of the algorithm with the fewest page faults
     * (the "winner" of the comparison). In case of a tie, FIFO is
     * reported first, following insertion order.
     */
    public String getBestAlgorithmName() {
        SimulationResult best = fifoResult;
        if (lruResult.getFaults() < best.getFaults()) {
            best = lruResult;
        }
        if (optResult.getFaults() < best.getFaults()) {
            best = optResult;
        }
        return best.getAlgorithmName();
    }
}
