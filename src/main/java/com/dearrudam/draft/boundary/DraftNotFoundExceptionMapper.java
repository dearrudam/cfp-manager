package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.DraftNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DraftNotFoundExceptionMapper implements ExceptionMapper<DraftNotFoundException> {

    @Override
    public Response toResponse(DraftNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
