package com.dearrudam.draft.boundary;

import com.dearrudam.draft.control.DraftAccessDeniedException;
import com.dearrudam.draft.control.DraftNotFoundException;
import com.dearrudam.shared.ErrorResponse;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class DraftExceptionMappers {

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> draftNotFound(DraftNotFoundException exception) {
        return RestResponse.status(Response.Status.NOT_FOUND, new ErrorResponse("draft not found", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> draftAccessDenied(DraftAccessDeniedException exception) {
        return RestResponse.status(Response.Status.FORBIDDEN, new ErrorResponse("forbidden", null));
    }
}
