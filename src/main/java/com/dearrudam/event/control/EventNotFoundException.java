package com.dearrudam.event.control;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException() {
        super("event not found");
    }
}
