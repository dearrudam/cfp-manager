package com.dearrudam.event.control;

public class InvalidEventInputException extends RuntimeException {

    String field;

    public InvalidEventInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
