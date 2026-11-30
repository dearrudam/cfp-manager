package com.dearrudam.user.control;

public class InvalidInputException extends RuntimeException {

    String field;

    public InvalidInputException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
