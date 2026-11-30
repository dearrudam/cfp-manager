package com.dearrudam.evaluation.boundary;

import com.dearrudam.evaluation.control.EvaluationNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class EvaluationNotFoundExceptionMapper implements ExceptionMapper<EvaluationNotFoundException> {

    @Override
    public Response toResponse(EvaluationNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND).entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON).build();
    }
}
