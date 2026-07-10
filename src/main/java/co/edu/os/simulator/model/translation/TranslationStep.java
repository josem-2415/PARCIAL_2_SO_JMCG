package co.edu.os.simulator.model.translation;

/**
 * Represents one explanatory step of the address-translation process
 * (for example: "Split virtual address", "Lookup in page table",
 * "Compute physical address"). Used by the view to render a step-by-step
 * breakdown of the translation, satisfying the requirement of showing
 * the process, not just the final result.
 */
public final class TranslationStep {

    private final int order;
    private final String title;
    private final String detail;

    public TranslationStep(int order, String title, String detail) {
        this.order = order;
        this.title = title;
        this.detail = detail;
    }

    public int getOrder() {
        return order;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }

    @Override
    public String toString() {
        return order + ". " + title + " - " + detail;
    }
}
