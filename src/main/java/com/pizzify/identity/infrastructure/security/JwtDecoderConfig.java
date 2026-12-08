package com.pizzify.identity.infrastructure.security;

import com.pizzify.identity.infrastructure.config.IdentitySecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtDecoderConfig {

    @Bean
    public JwtDecoder jwtDecoder(final IdentitySecurityProperties properties) {
        return NimbusJwtDecoder.withSecretKey(hmacKey(properties.getSecurity().getJwt().getSecret()))
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
    }

    public static SecretKey hmacKey(final String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
