package co.edu.os.simulator.model.translation;

/**
 * Immutable value object that represents the configuration of a one-level
 * paging system: the total number of logical pages, the total number of
 * physical frames and the size (in bytes) of a page/frame.
 *
 * <p>This class encapsulates the invariants of a valid paging configuration
 * (all values must be strictly positive) so that no other class in the
 * system has to repeat that validation logic.</p>
 */
public final class MemoryConfiguration {

    private final int numberOfPages;
    private final int numberOfFrames;
    private final int pageSize;

    public MemoryConfiguration(int numberOfPages, int numberOfFrames, int pageSize) {
        if (numberOfPages <= 0) {
            throw new IllegalArgumentException("The number of pages must be greater than zero.");
        }
        if (numberOfFrames <= 0) {
            throw new IllegalArgumentException("The number of frames must be greater than zero.");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("The page size must be greater than zero.");
        }
        this.numberOfPages = numberOfPages;
        this.numberOfFrames = numberOfFrames;
        this.pageSize = pageSize;
    }

    public int getNumberOfPages() {
        return numberOfPages;
    }

    public int getNumberOfFrames() {
        return numberOfFrames;
    }

    public int getPageSize() {
        return pageSize;
    }

    /**
     * @return the total addressable virtual memory space, in bytes.
     */
    public long getVirtualSpaceSize() {
        return (long) numberOfPages * pageSize;
    }

    /**
     * @return the total addressable physical memory space, in bytes.
     */
    public long getPhysicalSpaceSize() {
        return (long) numberOfFrames * pageSize;
    }

    @Override
    public String toString() {
        return "MemoryConfiguration{pages=" + numberOfPages
                + ", frames=" + numberOfFrames
                + ", pageSize=" + pageSize + "}";
    }
}
