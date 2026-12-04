package com.pizzify.customer.infrastructure.integration.viacep;

import com.pizzify.customer.domain.gateway.AddressLookupGateway;
import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.customer.domain.valueobject.CepLookupResult;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
public class ViaCepAddressLookupGateway implements AddressLookupGateway {

    private static final Logger log = LoggerFactory.getLogger(ViaCepAddressLookupGateway.class);

    private final RestClient viaCepRestClient;
    private final ViaCepTranslator translator;

    @Override
    public CepLookupResult lookup(final Cep cep) {
        try {
            return translator.toLookupResult(fetch(cep));
        } catch (final RestClientResponseException ex) {
            return mapHttpError(ex);
        } catch (final RestClientException | HttpMessageConversionException ex) {
            log.warn("ViaCEP indisponível ao consultar o CEP informado: {}", ex.getClass().getSimpleName());
            return new CepLookupResult.Unavailable();
        }
    }

    private ViaCepResponse fetch(final Cep cep) {
        return viaCepRestClient.get()
            .uri("/{cep}/json/", cep.value())
            .retrieve()
            .body(ViaCepResponse.class);
    }

    private CepLookupResult mapHttpError(final RestClientResponseException ex) {
        if (ex.getStatusCode().isSameCodeAs(HttpStatus.BAD_REQUEST)) {
            return new CepLookupResult.NotFound();
        }
        log.warn("ViaCEP respondeu status {} ao consultar o CEP informado.", ex.getStatusCode().value());
        return new CepLookupResult.Unavailable();
    }
}
