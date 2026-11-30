package com.dearrudam.proposal.control;

public class ProposalForbiddenException extends RuntimeException {

    public ProposalForbiddenException() {
        super("forbidden");
    }
}
