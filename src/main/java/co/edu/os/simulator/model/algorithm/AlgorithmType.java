package co.edu.os.simulator.model.algorithm;

/**
 * Enumerates the page replacement algorithms supported by the simulator.
 */
public enum AlgorithmType {
    FIFO("FIFO (First In, First Out)"),
    LRU("LRU (Least Recently Used)"),
    OPT("OPT (Optimal / Belady)");

    private final String displayName;

    AlgorithmType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
