package com.dearrudam.user.control;

import java.util.Locale;

public interface EmailNormalization {

    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
