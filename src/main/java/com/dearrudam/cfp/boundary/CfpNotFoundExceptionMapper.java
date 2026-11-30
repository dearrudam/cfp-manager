package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.control.CfpNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CfpNotFoundExceptionMapper implements ExceptionMapper<CfpNotFoundException> {

    @Override
    public Response toResponse(CfpNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
