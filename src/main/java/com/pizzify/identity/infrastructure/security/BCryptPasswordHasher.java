package com.pizzify.identity.infrastructure.security;

import com.pizzify.identity.domain.gateway.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(final String raw) {
        return encoder.encode(raw);
    }

    @Override
    public boolean matches(final String raw, final String hash) {
        return encoder.matches(raw, hash);
    }
}
