package com.dearrudam.user.boundary;

import com.dearrudam.shared.ErrorResponse;
import com.dearrudam.user.control.InvalidCredentialsException;
import com.dearrudam.user.control.UnknownAccountException;
import com.dearrudam.user.control.UserNotFoundException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class UserExceptionMappers {

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> invalidCredentials(InvalidCredentialsException exception) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, new ErrorResponse("invalid credentials", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> unknownAccount(UnknownAccountException exception) {
        return RestResponse.status(Response.Status.UNAUTHORIZED, new ErrorResponse("unknown account", null));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> userNotFound(UserNotFoundException exception) {
        return RestResponse.status(Response.Status.NOT_FOUND, new ErrorResponse("user not found", null));
    }
}
