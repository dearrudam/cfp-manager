package com.dearrudam.proposal.control;

public class ProposalNotFoundException extends RuntimeException {

    public ProposalNotFoundException() {
        super("proposal not found");
    }
}
