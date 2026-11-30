package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.CfpConflictException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CfpConflictExceptionMapper implements ExceptionMapper<CfpConflictException> {

    @Override
    public Response toResponse(CfpConflictException exception) {
        return Response.status(Response.Status.CONFLICT)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
