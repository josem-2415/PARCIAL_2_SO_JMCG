package co.edu.os.simulator.model.translation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Performs one-level-paging address translation.
 *
 * <p>This is the only class that knows how to split a virtual address
 * into a page number and an offset, and how to combine a frame number
 * with an offset to obtain a physical address. Keeping this logic in a
 * single, focused class follows the single-responsibility principle and
 * avoids duplicating the arithmetic in the controller or the view.</p>
 */
public final class AddressTranslator {

    public TranslationResult translate(int virtualAddress, MemoryConfiguration configuration, PageTable pageTable) {
        long virtualSpaceSize = configuration.getVirtualSpaceSize();
        if (virtualAddress < 0 || virtualAddress >= virtualSpaceSize) {
            throw new IllegalArgumentException(
                    "Virtual address " + virtualAddress + " is out of range [0, " + (virtualSpaceSize - 1) + "].");
        }

        List<TranslationStep> steps = new ArrayList<>();
        int pageSize = configuration.getPageSize();

        int pageNumber = virtualAddress / pageSize;
        int offset = virtualAddress % pageSize;
        steps.add(new TranslationStep(1, "Split virtual address",
                "Virtual address " + virtualAddress + " is split using page size " + pageSize
                        + " -> page number = " + virtualAddress + " / " + pageSize + " = " + pageNumber
                        + ", offset = " + virtualAddress + " % " + pageSize + " = " + offset));

        steps.add(new TranslationStep(2, "Compute page number", "Page number = " + pageNumber));
        steps.add(new TranslationStep(3, "Compute offset", "Offset = " + offset));

        Optional<PageTableEntry> entry = pageTable.findByPageNumber(pageNumber);
        if (entry.isEmpty()) {
            steps.add(new TranslationStep(4, "Lookup in page table",
                    "Page " + pageNumber + " does not exist in the page table (out of configured pages)."));
            return new TranslationResult(virtualAddress, pageNumber, offset, true, null, null, steps);
        }

        PageTableEntry pageTableEntry = entry.get();
        if (!pageTableEntry.isValid()) {
            steps.add(new TranslationStep(4, "Lookup in page table",
                    "Page " + pageNumber + " is marked as NOT LOADED (invalid bit = 0) -> PAGE FAULT."));
            return new TranslationResult(virtualAddress, pageNumber, offset, true, null, null, steps);
        }

        int frameNumber = pageTableEntry.getFrameNumber();
        steps.add(new TranslationStep(4, "Lookup in page table",
                "Page " + pageNumber + " is valid and mapped to frame " + frameNumber + "."));

        long physicalAddress = (long) frameNumber * pageSize + offset;
        steps.add(new TranslationStep(5, "Obtain frame", "Frame number = " + frameNumber));
        steps.add(new TranslationStep(6, "Compute physical address",
                "Physical address = (frame * pageSize) + offset = (" + frameNumber + " * " + pageSize
                        + ") + " + offset + " = " + physicalAddress));

        return new TranslationResult(virtualAddress, pageNumber, offset, false, frameNumber, physicalAddress, steps);
    }
}
