package co.edu.os.simulator.model.algorithm;

import java.util.List;

/**
 * Optimal (Belady's algorithm) page replacement algorithm.
 *
 * <p>Evicts the page that will not be used for the longest time in the
 * future (or that will never be used again). This algorithm is not
 * implementable in a real operating system because it requires knowledge
 * of future references, but it provides the theoretical lower bound on
 * the number of page faults, which is why it is included as a baseline
 * for comparison against FIFO and LRU.</p>
 */
public final class OPTAlgorithm extends AbstractPageReplacementAlgorithm {

    @Override
    protected int selectVictimIndex(List<Integer> frames, int currentIndex, List<Integer> references) {
        int victimIndex = 0;
        int farthestUse = -1;
        for (int i = 0; i < frames.size(); i++) {
            int page = frames.get(i);
            int nextUse = findNextUse(page, currentIndex, references);
            if (nextUse == Integer.MAX_VALUE) {
                // This page is never referenced again: it is the best possible victim.
                return i;
            }
            if (nextUse > farthestUse) {
                farthestUse = nextUse;
                victimIndex = i;
            }
        }
        return victimIndex;
    }

    private int findNextUse(int page, int currentIndex, List<Integer> references) {
        for (int i = currentIndex + 1; i < references.size(); i++) {
            if (references.get(i) == page) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }

    @Override
    public String getName() {
        return AlgorithmType.OPT.getDisplayName();
    }
}
