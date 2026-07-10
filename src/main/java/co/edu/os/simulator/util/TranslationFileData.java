package co.edu.os.simulator.util;

/**
 * Data Transfer Object holding the four values expected inside a
 * translation-simulator input file (pageSize, frames, pages,
 * virtualAddress).
 */
public final class TranslationFileData {

    private final int pageSize;
    private final int frames;
    private final int pages;
    private final int virtualAddress;

    public TranslationFileData(int pageSize, int frames, int pages, int virtualAddress) {
        this.pageSize = pageSize;
        this.frames = frames;
        this.pages = pages;
        this.virtualAddress = virtualAddress;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getFrames() {
        return frames;
    }

    public int getPages() {
        return pages;
    }

    public int getVirtualAddress() {
        return virtualAddress;
    }
}
