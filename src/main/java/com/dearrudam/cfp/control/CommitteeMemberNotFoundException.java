package com.dearrudam.cfp.control;

public class CommitteeMemberNotFoundException extends RuntimeException {

    public CommitteeMemberNotFoundException() {
        super("committee member not found");
    }
}
