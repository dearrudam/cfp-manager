package com.dearrudam.proposal.control;

public class ProposalUserNotFoundException extends RuntimeException {

    public ProposalUserNotFoundException() {
        super("user not found");
    }
}
