package co.edu.os.simulator.model.algorithm;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * First-In-First-Out page replacement algorithm.
 *
 * <p>Evicts the frame that has been occupied the longest, regardless of
 * how recently or how often it has been accessed. Implemented with a
 * {@link Deque} that stores frame indices in the order they were filled.</p>
 */
public final class FIFOAlgorithm extends AbstractPageReplacementAlgorithm {

    private Deque<Integer> insertionOrder;

    @Override
    protected void onSimulationStart(int numberOfFrames, List<Integer> references) {
        this.insertionOrder = new ArrayDeque<>();
    }

    @Override
    protected void onPlacement(int page, int frameIndex, List<Integer> frames, int currentIndex, List<Integer> references) {
        insertionOrder.addLast(frameIndex);
    }

    @Override
    protected int selectVictimIndex(List<Integer> frames, int currentIndex, List<Integer> references) {
        return insertionOrder.removeFirst();
    }

    @Override
    public String getName() {
        return AlgorithmType.FIFO.getDisplayName();
    }
}
