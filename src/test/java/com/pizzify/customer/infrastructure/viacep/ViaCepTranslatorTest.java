package com.pizzify.customer.infrastructure.viacep;

import com.pizzify.customer.domain.valueobject.CepLookupResult;
import com.pizzify.customer.infrastructure.integration.viacep.ViaCepResponse;
import com.pizzify.customer.infrastructure.integration.viacep.ViaCepTranslator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ViaCepTranslator (ACL translator)")
class ViaCepTranslatorTest {

    private final ViaCepTranslator translator = new ViaCepTranslator();

    @Test
    @DisplayName("Translates a complete response into Found with the domain address")
    void givenCompleteResponse_whenTranslating_thenFound() {
        ViaCepResponse body = new ViaCepResponse("01001-000", "Praça da Sé", "Sé", "São Paulo", "SP", null);

        CepLookupResult result = translator.toLookupResult(body);

        assertThat(result).isInstanceOfSatisfying(CepLookupResult.Found.class, found -> {
            assertThat(found.address().zipCode()).isEqualTo("01001000");
            assertThat(found.address().street()).isEqualTo("Praça da Sé");
            assertThat(found.address().district()).isEqualTo("Sé");
            assertThat(found.address().city()).isEqualTo("São Paulo");
            assertThat(found.address().state()).isEqualTo("SP");
        });
    }

    @Test
    @DisplayName("Translates a city-wide response (no street/district) into a partial Found")
    void givenCityWideResponse_whenTranslating_thenPartialFound() {
        ViaCepResponse body = new ViaCepResponse("01000-000", "", "", "São Paulo", "SP", null);

        CepLookupResult result = translator.toLookupResult(body);

        assertThat(result).isInstanceOfSatisfying(CepLookupResult.Found.class, found -> {
            assertThat(found.address().street()).isNull();
            assertThat(found.address().district()).isNull();
            assertThat(found.address().city()).isEqualTo("São Paulo");
        });
    }

    @Test
    @DisplayName("Translates an error-flagged response into NotFound")
    void givenErrorResponse_whenTranslating_thenNotFound() {
        ViaCepResponse body = new ViaCepResponse(null, null, null, null, null, "true");

        assertThat(translator.toLookupResult(body)).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Translates a response without locality/UF into NotFound")
    void givenResponseWithoutLocality_whenTranslating_thenNotFound() {
        ViaCepResponse body = new ViaCepResponse("00000-000", null, null, null, null, null);

        assertThat(translator.toLookupResult(body)).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Translates a null body into NotFound")
    void givenNullBody_whenTranslating_thenNotFound() {
        assertThat(translator.toLookupResult(null)).isInstanceOf(CepLookupResult.NotFound.class);
    }
}
