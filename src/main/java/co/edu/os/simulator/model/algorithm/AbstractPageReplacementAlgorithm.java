package co.edu.os.simulator.model.algorithm;

import co.edu.os.simulator.model.replacement.FrameState;
import co.edu.os.simulator.model.replacement.SimulationResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class that implements the common skeleton shared by every page
 * replacement algorithm (Template Method design pattern): iterate over
 * the reference string, detect hits/faults, fill empty frames first and
 * only ask the concrete subclass to choose a victim frame when all
 * frames are occupied.
 *
 * <p>This is the key design decision that satisfies the "no duplicated
 * code" requirement: FIFO, LRU and OPT only differ in <em>which frame to
 * evict</em> and in how they track recency/usage information. Everything
 * else (hit/fault bookkeeping, empty-frame filling, statistics, step
 * recording) lives here exactly once.</p>
 */
public abstract class AbstractPageReplacementAlgorithm implements PageReplacementAlgorithm {

    private static final int EMPTY_FRAME = -1;

    @Override
    public final SimulationResult simulate(List<Integer> references, int numberOfFrames) {
        if (numberOfFrames <= 0) {
            throw new IllegalArgumentException("The number of frames must be greater than zero.");
        }
        if (references == null || references.isEmpty()) {
            throw new IllegalArgumentException("The reference string must not be empty.");
        }

        onSimulationStart(numberOfFrames, references);

        List<Integer> frames = new ArrayList<>(Collections.nCopies(numberOfFrames, EMPTY_FRAME));
        List<FrameState> steps = new ArrayList<>();
        int hits = 0;
        int faults = 0;
        int replacements = 0;

        for (int index = 0; index < references.size(); index++) {
            int page = references.get(index);
            int existingIndex = frames.indexOf(page);
            Integer evictedPage = null;

            if (existingIndex >= 0) {
                hits++;
                onAccess(page, existingIndex, frames, index, references);
            } else {
                faults++;
                int emptyIndex = frames.indexOf(EMPTY_FRAME);
                int targetIndex;
                if (emptyIndex >= 0) {
                    targetIndex = emptyIndex;
                } else {
                    targetIndex = selectVictimIndex(frames, index, references);
                    evictedPage = frames.get(targetIndex);
                    replacements++;
                }
                frames.set(targetIndex, page);
                onPlacement(page, targetIndex, frames, index, references);
            }

            steps.add(new FrameState(index + 1, new ArrayList<>(frames), page,
                    existingIndex >= 0, existingIndex < 0, evictedPage));
        }

        double faultPercentage = (faults * 100.0) / references.size();
        return new SimulationResult(getName(), numberOfFrames, references, steps, hits, faults, replacements, faultPercentage);
    }

    /**
     * Hook invoked once before the simulation starts, so that subclasses
     * can reset any internal tracking structure (e.g. FIFO's insertion
     * queue or LRU's recency map).
     */
    protected void onSimulationStart(int numberOfFrames, List<Integer> references) {
        // Default: nothing to reset. Subclasses override when needed.
    }

    /**
     * Hook invoked when a referenced page is already present in a frame
     * (a hit), so that subclasses can update recency/usage information.
     */
    protected void onAccess(int page, int frameIndex, List<Integer> frames, int currentIndex, List<Integer> references) {
        // Default: no bookkeeping needed (e.g. FIFO and OPT ignore hits).
    }

    /**
     * Hook invoked right after a page has been placed into a frame,
     * whether that frame was empty or freed by an eviction, so that
     * subclasses can register the new occupant in their tracking
     * structures.
     */
    protected void onPlacement(int page, int frameIndex, List<Integer> frames, int currentIndex, List<Integer> references) {
        // Default: no bookkeeping needed.
    }

    /**
     * Asks the concrete algorithm which frame index must be evicted when
     * a page fault occurs and every frame is already occupied. This is
     * the single method that truly differentiates FIFO, LRU and OPT.
     */
    protected abstract int selectVictimIndex(List<Integer> frames, int currentIndex, List<Integer> references);
}
