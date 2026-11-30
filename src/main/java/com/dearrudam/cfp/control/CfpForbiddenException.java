package com.dearrudam.cfp.control;

public class CfpForbiddenException extends RuntimeException {

    public CfpForbiddenException() {
        super("forbidden");
    }
}
