package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.CfpForbiddenException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CfpForbiddenExceptionMapper implements ExceptionMapper<CfpForbiddenException> {

    @Override
    public Response toResponse(CfpForbiddenException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
