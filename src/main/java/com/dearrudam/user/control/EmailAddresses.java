package com.dearrudam.user.control;

import java.util.Locale;

interface EmailAddresses {

    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
