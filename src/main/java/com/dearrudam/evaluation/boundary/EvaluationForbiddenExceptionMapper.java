package com.dearrudam.evaluation.boundary;

import com.dearrudam.evaluation.control.EvaluationForbiddenException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class EvaluationForbiddenExceptionMapper implements ExceptionMapper<EvaluationForbiddenException> {

    @Override
    public Response toResponse(EvaluationForbiddenException exception) {
        return Response.status(Response.Status.FORBIDDEN).entity(ErrorResponse.of(exception.getMessage()))
                .type(MediaType.APPLICATION_JSON).build();
    }
}
