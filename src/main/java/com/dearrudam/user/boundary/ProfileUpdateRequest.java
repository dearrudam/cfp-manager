package com.dearrudam.user.boundary;

import com.dearrudam.user.control.ProfileUpdateInput;

public record ProfileUpdateRequest(
        @OptionalNonBlank(max = 255) String name,
        @OptionalNonBlank(max = 1000) String bio) {

    ProfileUpdateInput toInput() {
        return new ProfileUpdateInput(name, bio);
    }
}
