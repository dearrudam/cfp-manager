package com.dearrudam.draft.control;

public class DraftNotFoundException extends RuntimeException {

    public DraftNotFoundException() {
        super("draft not found");
    }
}
