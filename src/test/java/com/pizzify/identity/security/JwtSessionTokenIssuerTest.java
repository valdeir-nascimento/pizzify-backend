package com.pizzify.identity.security;

import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.SessionToken;
import com.pizzify.identity.infrastructure.config.IdentitySecurityProperties;
import com.pizzify.identity.infrastructure.security.JwtDecoderConfig;
import com.pizzify.identity.infrastructure.token.JwtSessionTokenIssuer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtSessionTokenIssuer (HMAC HS256)")
class JwtSessionTokenIssuerTest {

    private static final String SECRET = "dev-only-secret-change-me-please-32bytes-min!!";

    private static IdentitySecurityProperties properties(final Duration ttl) {
        IdentitySecurityProperties properties = new IdentitySecurityProperties();
        properties.getSecurity().getJwt().setSecret(SECRET);
        properties.getSecurity().getJwt().setTtl(ttl);
        return properties;
    }

    @Test
    @DisplayName("issues a token with sub/loginId/roles/exp decodable by the matching decoder")
    void givenPrincipal_whenIssuing_thenVerifiableToken() {
        Duration ttl = Duration.ofHours(1);
        JwtSessionTokenIssuer issuer = new JwtSessionTokenIssuer(properties(ttl));
        UUID accountId = UUID.randomUUID();
        AuthenticatedPrincipal principal = AuthenticatedPrincipal.of(
            accountId, "boss@pizzify.com", Set.of(Role.MANAGER, Role.ATTENDANT));

        SessionToken token = issuer.issue(principal);

        assertThat(token.value()).isNotBlank();
        assertThat(token.expiresAt()).isCloseTo(
            token.issuedAt().plus(ttl), org.assertj.core.api.Assertions.within(5, ChronoUnit.SECONDS));

        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(JwtDecoderConfig.hmacKey(SECRET))
            .macAlgorithm(MacAlgorithm.HS256)
            .build();
        Jwt decoded = decoder.decode(token.value());

        assertThat(decoded.getSubject()).isEqualTo(accountId.toString());
        assertThat(decoded.getClaimAsString("loginId")).isEqualTo("boss@pizzify.com");
        assertThat(decoded.getClaimAsStringList("roles"))
            .containsExactlyInAnyOrder("MANAGER", "ATTENDANT");
        assertThat(decoded.getExpiresAt()).isNotNull();
    }

    @Test
    @DisplayName("a token signed with a different secret is rejected by the decoder")
    void givenForeignSecret_whenDecoding_thenRejected() {
        JwtSessionTokenIssuer issuer = new JwtSessionTokenIssuer(properties(Duration.ofHours(1)));
        SessionToken token = issuer.issue(AuthenticatedPrincipal.of(
            UUID.randomUUID(), "u@pizzify.com", Set.of(Role.CUSTOMER)));

        NimbusJwtDecoder foreign = NimbusJwtDecoder
            .withSecretKey(JwtDecoderConfig.hmacKey("another-totally-different-secret-32bytes!!"))
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> foreign.decode(token.value()))
            .isInstanceOf(org.springframework.security.oauth2.jwt.JwtException.class);
    }
}
