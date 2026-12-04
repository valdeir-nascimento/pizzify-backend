package com.pizzify.customer.infrastructure.viacep;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.customer.domain.valueobject.CepLookupResult;
import com.pizzify.customer.infrastructure.integration.viacep.ViaCepAddressLookupGateway;
import com.pizzify.customer.infrastructure.integration.viacep.ViaCepTranslator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ViaCepAddressLookupGateway (ACL)")
class ViaCepAddressLookupGatewayTest {

    private static final String EXAMPLE_JSON = """
        {
          "cep": "01001-000",
          "logradouro": "Praça da Sé",
          "complemento": "lado ímpar",
          "unidade": "",
          "bairro": "Sé",
          "localidade": "São Paulo",
          "uf": "SP",
          "estado": "São Paulo",
          "regiao": "Sudeste",
          "ibge": "3550308",
          "gia": "1004",
          "ddd": "11",
          "siafi": "7107"
        }
        """;

    @RegisterExtension
    static WireMockExtension wm = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build();

    private ViaCepAddressLookupGateway gateway;

    @BeforeEach
    void setUp() {
        // read-timeout curto para o caso de lentidão não esperar segundos reais.
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.DEFAULTS
            .withConnectTimeout(Duration.ofMillis(500))
            .withReadTimeout(Duration.ofMillis(500));
        RestClient restClient = RestClient.builder()
            .baseUrl(wm.baseUrl())
            .requestFactory(ClientHttpRequestFactories.get(settings))
            .build();
        gateway = new ViaCepAddressLookupGateway(restClient, new ViaCepTranslator());
    }

    @Test
    @DisplayName("Maps a 200 response with address data to Found")
    void givenExistingCep_whenLookingUp_thenReturnFoundWithTranslatedAddress() {
        // given
        wm.stubFor(get(urlEqualTo("/01001000/json/")).willReturn(okJson(EXAMPLE_JSON)));

        // when
        CepLookupResult result = gateway.lookup(Cep.of("01001000"));

        // then
        assertThat(result).isInstanceOfSatisfying(CepLookupResult.Found.class, found -> {
            assertThat(found.address().zipCode()).isEqualTo("01001000");
            assertThat(found.address().street()).isEqualTo("Praça da Sé");
            assertThat(found.address().district()).isEqualTo("Sé");
            assertThat(found.address().city()).isEqualTo("São Paulo");
            assertThat(found.address().state()).isEqualTo("SP");
        });
    }

    @Test
    @DisplayName("Maps a city-wide CEP (no street/district) to a partial Found")
    void givenCityWideCep_whenLookingUp_thenReturnPartialFound() {
        // given
        wm.stubFor(get(urlEqualTo("/01000000/json/")).willReturn(okJson(
            "{\"cep\":\"01000-000\",\"logradouro\":\"\",\"bairro\":\"\",\"localidade\":\"São Paulo\",\"uf\":\"SP\"}")));

        // when
        CepLookupResult result = gateway.lookup(Cep.of("01000000"));

        // then
        assertThat(result).isInstanceOfSatisfying(CepLookupResult.Found.class, found -> {
            assertThat(found.address().street()).isNull();
            assertThat(found.address().district()).isNull();
            assertThat(found.address().city()).isEqualTo("São Paulo");
            assertThat(found.address().state()).isEqualTo("SP");
        });
    }

    @Test
    @DisplayName("Maps erro:\"true\" (string) to NotFound")
    void givenErrorAsString_whenLookingUp_thenReturnNotFound() {
        // given
        wm.stubFor(get(urlEqualTo("/99999999/json/")).willReturn(okJson("{\"erro\": \"true\"}")));

        // when / then
        assertThat(gateway.lookup(Cep.of("99999999"))).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Maps erro:true (boolean) to NotFound")
    void givenErrorAsBoolean_whenLookingUp_thenReturnNotFound() {
        // given
        wm.stubFor(get(urlEqualTo("/99999998/json/")).willReturn(okJson("{\"erro\": true}")));

        // when / then
        assertThat(gateway.lookup(Cep.of("99999998"))).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Maps a 200 without locality/UF to NotFound")
    void givenResponseWithoutLocality_whenLookingUp_thenReturnNotFound() {
        // given
        wm.stubFor(get(urlEqualTo("/00000000/json/")).willReturn(okJson("{\"cep\":\"00000-000\"}")));

        // when / then
        assertThat(gateway.lookup(Cep.of("00000000"))).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Maps HTTP 400 (rejected format) to NotFound")
    void givenBadRequest_whenLookingUp_thenReturnNotFound() {
        // given
        wm.stubFor(get(urlEqualTo("/40000000/json/")).willReturn(aResponse().withStatus(400)));

        // when / then
        assertThat(gateway.lookup(Cep.of("40000000"))).isInstanceOf(CepLookupResult.NotFound.class);
    }

    @Test
    @DisplayName("Maps HTTP 500 to Unavailable")
    void givenServerError_whenLookingUp_thenReturnUnavailable() {
        // given
        wm.stubFor(get(urlEqualTo("/50000000/json/")).willReturn(aResponse().withStatus(500)));

        // when / then
        assertThat(gateway.lookup(Cep.of("50000000"))).isInstanceOf(CepLookupResult.Unavailable.class);
    }

    @Test
    @DisplayName("Maps a slow response (beyond read-timeout) to Unavailable")
    void givenSlowSource_whenLookingUp_thenReturnUnavailable() {
        // given
        wm.stubFor(get(urlEqualTo("/70000000/json/"))
            .willReturn(okJson(EXAMPLE_JSON).withFixedDelay(1500)));

        // when / then
        assertThat(gateway.lookup(Cep.of("70000000"))).isInstanceOf(CepLookupResult.Unavailable.class);
    }

    @Test
    @DisplayName("Maps a malformed body to Unavailable")
    void givenMalformedBody_whenLookingUp_thenReturnUnavailable() {
        // given
        wm.stubFor(get(urlEqualTo("/80000000/json/")).willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("<<< not json >>>")));

        // when / then
        assertThat(gateway.lookup(Cep.of("80000000"))).isInstanceOf(CepLookupResult.Unavailable.class);
    }
}
