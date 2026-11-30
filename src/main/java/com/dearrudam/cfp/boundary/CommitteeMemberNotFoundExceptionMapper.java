package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.CommitteeMemberNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CommitteeMemberNotFoundExceptionMapper implements ExceptionMapper<CommitteeMemberNotFoundException> {

    @Override
    public Response toResponse(CommitteeMemberNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
