package co.edu.os.simulator.model.translation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Represents the complete page table of a process: an ordered collection
 * of {@link PageTableEntry} objects, one per logical page.
 *
 * <p>The class is responsible only for storing entries and answering
 * lookup queries (single responsibility principle); it knows nothing
 * about how the mapping was generated, nor how a virtual address is
 * split into page number and offset (that is the responsibility of
 * {@link AddressTranslator}).</p>
 */
public final class PageTable {

    private final List<PageTableEntry> entries;

    public PageTable(List<PageTableEntry> entries) {
        this.entries = new ArrayList<>(entries);
    }

    /**
     * Builds a default page table for the given configuration.
     *
     * <p>Since this simulator focuses on address translation and not on
     * demand-paging replacement, the first {@code min(pages, frames)}
     * logical pages are considered "loaded" in physical memory. To make
     * the translation pedagogically interesting (i.e. so that the
     * physical address is not trivially equal to the virtual address)
     * the mapping is assigned in reverse order: page 0 goes to the last
     * available frame, page 1 to the second-to-last, and so on. Pages
     * beyond the number of available frames are marked as not valid
     * (not currently loaded), which correctly triggers a page fault
     * during translation.</p>
     */
    public static PageTable buildDefault(MemoryConfiguration configuration) {
        List<PageTableEntry> generated = new ArrayList<>();
        int loadablePages = Math.min(configuration.getNumberOfPages(), configuration.getNumberOfFrames());
        for (int page = 0; page < configuration.getNumberOfPages(); page++) {
            if (page < loadablePages) {
                int frame = configuration.getNumberOfFrames() - 1 - page;
                generated.add(new PageTableEntry(page, frame, true));
            } else {
                generated.add(new PageTableEntry(page, -1, false));
            }
        }
        return new PageTable(generated);
    }

    public Optional<PageTableEntry> findByPageNumber(int pageNumber) {
        return entries.stream()
                .filter(entry -> entry.getPageNumber() == pageNumber)
                .findFirst();
    }

    public List<PageTableEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }
}
