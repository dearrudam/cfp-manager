package com.dearrudam.shared;

import static java.util.Comparator.comparing;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.hibernate.validator.runtime.jaxrs.ResteasyReactiveViolationException;
import io.quarkus.security.AuthenticationCompletionException;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolation;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ExceptionUnwrapStrategy;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.jboss.resteasy.reactive.server.UnwrapException;

@UnwrapException(value = { WebApplicationException.class }, strategy = ExceptionUnwrapStrategy.UNWRAP_IF_NO_EXACT_MATCH)
public class SharedExceptionMappers {

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> validationError(ResteasyReactiveViolationException exception) {
        if (exception.getConstraintViolations().isEmpty()) {
            return RestResponse.status(Response.Status.BAD_REQUEST, new ErrorResponse("invalid input", null));
        }
        var violation = exception.getConstraintViolations().stream()
                .min(comparing(item -> item.getPropertyPath().toString()))
                .orElseThrow();
        return RestResponse.status(
                Response.Status.BAD_REQUEST,
                new ErrorResponse(violation.getMessage(), field(violation)));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> malformedJson(JsonProcessingException exception) {
        return RestResponse.status(Response.Status.BAD_REQUEST, new ErrorResponse("malformed JSON", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> unauthorized(UnauthorizedException exception) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, new ErrorResponse("unauthorized", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> authenticationFailed(AuthenticationFailedException exception) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, new ErrorResponse("unauthorized", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> authenticationIncomplete(AuthenticationCompletionException exception) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, new ErrorResponse("unauthorized", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> forbidden(ForbiddenException exception) {
        return RestResponse.status(Response.Status.FORBIDDEN, new ErrorResponse("forbidden", null));
    }

    static String field(ConstraintViolation<?> violation) {
        var path = violation.getPropertyPath().toString();
        var separator = path.lastIndexOf('.');
        return separator < 0 ? path : path.substring(separator + 1);
    }
}
