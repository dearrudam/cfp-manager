package com.dearrudam.evaluation.boundary;

import com.dearrudam.evaluation.control.EvaluationConflictException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class EvaluationConflictExceptionMapper implements ExceptionMapper<EvaluationConflictException> {

    @Override
    public Response toResponse(EvaluationConflictException exception) {
        return Response.status(Response.Status.CONFLICT).entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON).build();
    }
}
