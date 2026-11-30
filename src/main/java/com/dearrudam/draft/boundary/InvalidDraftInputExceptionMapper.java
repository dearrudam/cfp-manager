package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.InvalidDraftInputException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidDraftInputExceptionMapper implements ExceptionMapper<InvalidDraftInputException> {

    @Override
    public Response toResponse(InvalidDraftInputException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.of(exception.getMessage(), exception.field()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
