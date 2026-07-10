package co.edu.os.simulator.model.algorithm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Least-Recently-Used page replacement algorithm.
 *
 * <p>Evicts the page that was accessed longest ago, taking both hits and
 * placements into account. Implemented with a map from page number to
 * the "logical time" (reference-string index) at which it was last used,
 * so that the victim can be found in O(numberOfFrames) per fault.</p>
 */
public final class LRUAlgorithm extends AbstractPageReplacementAlgorithm {

    private Map<Integer, Integer> lastUsedAt;

    @Override
    protected void onSimulationStart(int numberOfFrames, List<Integer> references) {
        this.lastUsedAt = new HashMap<>();
    }

    @Override
    protected void onAccess(int page, int frameIndex, List<Integer> frames, int currentIndex, List<Integer> references) {
        lastUsedAt.put(page, currentIndex);
    }

    @Override
    protected void onPlacement(int page, int frameIndex, List<Integer> frames, int currentIndex, List<Integer> references) {
        lastUsedAt.put(page, currentIndex);
    }

    @Override
    protected int selectVictimIndex(List<Integer> frames, int currentIndex, List<Integer> references) {
        int victimIndex = 0;
        int oldestUse = Integer.MAX_VALUE;
        for (int i = 0; i < frames.size(); i++) {
            int page = frames.get(i);
            int usedAt = lastUsedAt.getOrDefault(page, -1);
            if (usedAt < oldestUse) {
                oldestUse = usedAt;
                victimIndex = i;
            }
        }
        return victimIndex;
    }

    @Override
    public String getName() {
        return AlgorithmType.LRU.getDisplayName();
    }
}
