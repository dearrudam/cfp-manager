package com.dearrudam.draft.control;

public class InvalidDraftInputException extends RuntimeException {

    String field;

    public InvalidDraftInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
