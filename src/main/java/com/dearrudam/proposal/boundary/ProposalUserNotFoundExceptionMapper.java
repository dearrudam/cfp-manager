package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalUserNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProposalUserNotFoundExceptionMapper implements ExceptionMapper<ProposalUserNotFoundException> {

    @Override
    public Response toResponse(ProposalUserNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
