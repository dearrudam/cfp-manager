package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalConflictException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProposalConflictExceptionMapper implements ExceptionMapper<ProposalConflictException> {

    @Override
    public Response toResponse(ProposalConflictException exception) {
        return Response.status(Response.Status.CONFLICT)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
