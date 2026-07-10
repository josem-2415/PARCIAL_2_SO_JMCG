package co.edu.os.simulator.model.translation;

import java.util.Collections;
import java.util.List;

/**
 * Immutable object that holds the complete outcome of translating one
 * virtual address into a physical address: the intermediate values
 * (page number, offset, frame number), whether the page was actually
 * present in memory, the resulting physical address (when applicable)
 * and the ordered list of {@link TranslationStep} used to explain the
 * process to the user.
 */
public final class TranslationResult {

    private final int virtualAddress;
    private final int pageNumber;
    private final int offset;
    private final boolean pageFault;
    private final Integer frameNumber;
    private final Long physicalAddress;
    private final List<TranslationStep> steps;

    public TranslationResult(int virtualAddress, int pageNumber, int offset, boolean pageFault,
                              Integer frameNumber, Long physicalAddress, List<TranslationStep> steps) {
        this.virtualAddress = virtualAddress;
        this.pageNumber = pageNumber;
        this.offset = offset;
        this.pageFault = pageFault;
        this.frameNumber = frameNumber;
        this.physicalAddress = physicalAddress;
        this.steps = Collections.unmodifiableList(steps);
    }

    public int getVirtualAddress() {
        return virtualAddress;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getOffset() {
        return offset;
    }

    public boolean isPageFault() {
        return pageFault;
    }

    public Integer getFrameNumber() {
        return frameNumber;
    }

    public Long getPhysicalAddress() {
        return physicalAddress;
    }

    public List<TranslationStep> getSteps() {
        return steps;
    }
}
