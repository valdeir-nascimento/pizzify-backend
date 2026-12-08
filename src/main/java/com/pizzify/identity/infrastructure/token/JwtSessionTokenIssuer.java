package com.pizzify.identity.infrastructure.token;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.SessionTokenIssuer;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.SessionToken;
import com.pizzify.identity.infrastructure.config.IdentitySecurityProperties;
import com.pizzify.identity.infrastructure.security.JwtDecoderConfig;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class JwtSessionTokenIssuer implements SessionTokenIssuer {

    private final JwtEncoder encoder;
    private final Duration ttl;

    public JwtSessionTokenIssuer(final IdentitySecurityProperties properties) {
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(JwtDecoderConfig.hmacKey(properties.getSecurity().getJwt().getSecret())));
        this.ttl = properties.getSecurity().getJwt().getTtl();
    }

    @Override
    public SessionToken issue(final AuthenticatedPrincipal principal) {
        final Instant issuedAt = Instant.now();
        final Instant expiresAt = issuedAt.plus(ttl);
        final List<String> roles = principal.roles().stream().map(Role::name).toList();

        final JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(principal.accountId().toString())
            .issuedAt(issuedAt)
            .expiresAt(expiresAt)
            .claim("loginId", principal.loginIdentifier())
            .claim("roles", roles)
            .build();

        final JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        final String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return SessionToken.of(token, issuedAt, expiresAt);
    }
}
