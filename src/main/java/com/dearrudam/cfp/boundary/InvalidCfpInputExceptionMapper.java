package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.InvalidCfpInputException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidCfpInputExceptionMapper implements ExceptionMapper<InvalidCfpInputException> {

    @Override
    public Response toResponse(InvalidCfpInputException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.of(exception.getMessage(), exception.field()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
