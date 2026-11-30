package com.dearrudam.shared;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.StreamSupport;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        var violation = exception.getConstraintViolations().stream()
                .min(Comparator.comparing(item -> item.getPropertyPath().toString()));
        var error = violation.map(ConstraintViolation::getMessage).orElse("invalid request");
        var field = violation.map(ConstraintViolationExceptionMapper::fieldName).orElse("request");
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(ErrorResponse.of(error, field))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    static String fieldName(ConstraintViolation<?> violation) {
        var field = StreamSupport.stream(violation.getPropertyPath().spliterator(), false)
                .filter(node -> node.getKind() == ElementKind.PROPERTY)
                .map(Path.Node::getName)
                .reduce((first, last) -> last)
                .orElse("request");
        return externalFieldName(violation.getLeafBean(), field);
    }

    static String externalFieldName(Object leafBean, String field) {
        if (leafBean == null || "request".equals(field)) {
            return field;
        }
        return Arrays.stream(leafBean.getClass().getDeclaredFields())
                .filter(candidate -> candidate.getName().equals(field))
                .map(candidate -> candidate.getAnnotation(JsonProperty.class))
                .filter(annotation -> annotation != null && !annotation.value().isBlank())
                .map(JsonProperty::value)
                .findFirst()
                .orElse(field);
    }
}
