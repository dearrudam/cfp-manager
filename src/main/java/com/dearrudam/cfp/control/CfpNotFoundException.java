package com.dearrudam.cfp.control;

public class CfpNotFoundException extends RuntimeException {

    public CfpNotFoundException() {
        super("cfp not found");
    }
}
