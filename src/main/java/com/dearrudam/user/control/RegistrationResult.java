package com.dearrudam.user.control;

import com.dearrudam.user.entity.User;

public record RegistrationResult(User user, boolean created) {
}
