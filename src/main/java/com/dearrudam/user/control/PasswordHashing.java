package com.dearrudam.user.control;

import static java.nio.charset.StandardCharsets.UTF_8;
import io.quarkus.elytron.security.common.BcryptUtil;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

final class PasswordHashing {

    static final String PREFIX = "sha256:";

    static String hash(String password) {
        return PREFIX + BcryptUtil.bcryptHash(preHash(password));
    }

    static boolean matches(String password, String passwordHash) {
        if (passwordHash.startsWith(PREFIX)) {
            return BcryptUtil.matches(preHash(password), passwordHash.substring(PREFIX.length()));
        }
        return BcryptUtil.matches(password, passwordHash);
    }

    static boolean requiresUpgrade(String passwordHash) {
        return !passwordHash.startsWith(PREFIX);
    }

    static String preHash(String password) {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
