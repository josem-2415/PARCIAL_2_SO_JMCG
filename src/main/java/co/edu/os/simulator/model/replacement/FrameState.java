package co.edu.os.simulator.model.replacement;

import java.util.Collections;
import java.util.List;

/**
 * Immutable snapshot of the content of the frames right after a single
 * reference from the reference string has been processed by a page
 * replacement algorithm. A value of {@code -1} inside {@link #getFrames()}
 * represents an empty frame.
 */
public final class FrameState {

    private final int step;
    private final List<Integer> frames;
    private final int referencedPage;
    private final boolean hit;
    private final boolean fault;
    private final Integer evictedPage;

    public FrameState(int step, List<Integer> frames, int referencedPage, boolean hit, boolean fault, Integer evictedPage) {
        this.step = step;
        this.frames = Collections.unmodifiableList(frames);
        this.referencedPage = referencedPage;
        this.hit = hit;
        this.fault = fault;
        this.evictedPage = evictedPage;
    }

    public int getStep() {
        return step;
    }

    public List<Integer> getFrames() {
        return frames;
    }

    public int getReferencedPage() {
        return referencedPage;
    }

    public boolean isHit() {
        return hit;
    }

    public boolean isFault() {
        return fault;
    }

    public Integer getEvictedPage() {
        return evictedPage;
    }
}
