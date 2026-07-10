package co.edu.os.simulator.model.algorithm;

import co.edu.os.simulator.model.replacement.SimulationResult;

import java.util.List;

/**
 * Abstraction implemented by every page replacement algorithm supported
 * by the simulator (FIFO, LRU, OPT). Programming against this interface
 * (rather than against concrete classes) allows the controller and the
 * view to treat all algorithms polymorphically and lets new algorithms
 * be added later without modifying existing code (open/closed principle).
 */
public interface PageReplacementAlgorithm {

    /**
     * Runs the algorithm over the given reference string.
     *
     * @param references   the ordered sequence of page references.
     * @param numberOfFrames the number of available physical frames.
     * @return the full, step-by-step simulation result.
     */
    SimulationResult simulate(List<Integer> references, int numberOfFrames);

    /**
     * @return a human-readable name for the algorithm, used both for
     * display purposes and as the key stored inside {@link SimulationResult}.
     */
    String getName();
}
