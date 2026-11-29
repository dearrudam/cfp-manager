package com.dearrudam.draft.boundary;

interface InputPatterns {
    String NON_BLANK_WHEN_PRESENT = "(?s)^.*\\S.*$";
    String LEVELS = "BEGINNER|INTERMEDIATE|ADVANCED";
    String LEVEL_MESSAGE = "must be one of BEGINNER, INTERMEDIATE, ADVANCED";
}
