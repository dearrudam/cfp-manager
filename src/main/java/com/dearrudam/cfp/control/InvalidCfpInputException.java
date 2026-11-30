package com.dearrudam.cfp.control;

public class InvalidCfpInputException extends RuntimeException {

    final String field;

    public InvalidCfpInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
