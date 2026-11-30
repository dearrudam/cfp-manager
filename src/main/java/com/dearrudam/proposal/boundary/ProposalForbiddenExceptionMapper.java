package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalForbiddenException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProposalForbiddenExceptionMapper implements ExceptionMapper<ProposalForbiddenException> {

    @Override
    public Response toResponse(ProposalForbiddenException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
