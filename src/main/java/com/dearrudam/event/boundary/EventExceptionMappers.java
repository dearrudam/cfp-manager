package com.dearrudam.event.boundary;

import com.dearrudam.event.control.EventNotFoundException;
import com.dearrudam.event.control.InvalidEventWindowException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class EventExceptionMappers {

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> eventNotFound(EventNotFoundException exception) {
        return RestResponse.status(Response.Status.NOT_FOUND, new ErrorResponse("event not found", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> invalidEventWindow(InvalidEventWindowException exception) {
        return RestResponse.status(Response.Status.BAD_REQUEST, new ErrorResponse("must be after startAt", "endAt"));
    }
}
