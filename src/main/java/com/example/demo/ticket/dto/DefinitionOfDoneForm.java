package com.example.demo.ticket.dto;

/**
 * Checklist obligatorio antes deResolver un ticket.
 */
public class DefinitionOfDoneForm {

    private boolean dodTested;
    private boolean dodReviewed;
    private boolean dodDocumented;

    public boolean isDodTested() {
        return dodTested;
    }

    public void setDodTested(boolean dodTested) {
        this.dodTested = dodTested;
    }

    public boolean isDodReviewed() {
        return dodReviewed;
    }

    public void setDodReviewed(boolean dodReviewed) {
        this.dodReviewed = dodReviewed;
    }

    public boolean isDodDocumented() {
        return dodDocumented;
    }

    public void setDodDocumented(boolean dodDocumented) {
        this.dodDocumented = dodDocumented;
    }

    public boolean isComplete() {
        return dodTested && dodReviewed && dodDocumented;
    }
}
