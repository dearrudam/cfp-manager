package com.dearrudam.event.boundary;

import com.dearrudam.event.control.InvalidEventInputException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidEventInputExceptionMapper implements ExceptionMapper<InvalidEventInputException> {

    @Override
    public Response toResponse(InvalidEventInputException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.of(exception.getMessage(), exception.field()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
