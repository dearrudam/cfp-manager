package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.DraftForbiddenException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DraftForbiddenExceptionMapper implements ExceptionMapper<DraftForbiddenException> {

    @Override
    public Response toResponse(DraftForbiddenException exception) {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
