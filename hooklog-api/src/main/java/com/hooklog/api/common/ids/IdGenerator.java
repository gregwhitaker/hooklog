package com.hooklog.api.common.ids;

import com.github.f4b6a3.ulid.UlidCreator;
import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    private static final char[] TOKEN_ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    private final SecureRandom random = new SecureRandom();

    public String ulid() {
        return UlidCreator.getUlid().toString();
    }

    public String endpointPublicId() {
        return "hk_" + token(10);
    }

    public String requestUid() {
        return "req_" + token(12);
    }

    private String token(int length) {
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(TOKEN_ALPHABET[random.nextInt(TOKEN_ALPHABET.length)]);
        }
        return value.toString();
    }
}
