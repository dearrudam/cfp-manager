package com.dearrudam.draft.control;

public class DraftForbiddenException extends RuntimeException {

    public DraftForbiddenException() {
        super("forbidden");
    }
}
