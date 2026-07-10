package co.edu.os.simulator.model.translation;

/**
 * Represents a single row of a one-level page table: the mapping between
 * a logical page number and a physical frame number, together with the
 * validity (presence) bit that a real MMU would use to trigger a page
 * fault when the page is not currently loaded in physical memory.
 */
public final class PageTableEntry {

    private final int pageNumber;
    private final int frameNumber;
    private final boolean valid;

    public PageTableEntry(int pageNumber, int frameNumber, boolean valid) {
        this.pageNumber = pageNumber;
        this.frameNumber = frameNumber;
        this.valid = valid;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getFrameNumber() {
        return frameNumber;
    }

    public boolean isValid() {
        return valid;
    }

    @Override
    public String toString() {
        return "Page " + pageNumber + " -> " + (valid ? "Frame " + frameNumber : "NOT LOADED");
    }
}
