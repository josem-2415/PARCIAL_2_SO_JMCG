package co.edu.os.simulator.util;

import java.util.Collections;
import java.util.List;

/**
 * Data Transfer Object holding the number of frames and the reference
 * string parsed from a page-replacement-simulator input file.
 */
public final class ReplacementFileData {

    private final int numberOfFrames;
    private final List<Integer> references;

    public ReplacementFileData(int numberOfFrames, List<Integer> references) {
        this.numberOfFrames = numberOfFrames;
        this.references = Collections.unmodifiableList(references);
    }

    public int getNumberOfFrames() {
        return numberOfFrames;
    }

    public List<Integer> getReferences() {
        return references;
    }
}
