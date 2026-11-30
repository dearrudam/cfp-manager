package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProposalNotFoundExceptionMapper implements ExceptionMapper<ProposalNotFoundException> {

    @Override
    public Response toResponse(ProposalNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
