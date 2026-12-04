package com.pizzify.customer.application.address.lookup;

import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.gateway.AddressLookupGateway;
import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.customer.domain.valueobject.CepLookupResult;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Consulta de endereço por CEP. Valida o CEP via {@link Notification} (formato inválido não aciona a
 * fonte externa — FR-002) e traduz o {@link CepLookupResult} em {@link Result}, sem {@code try/catch}:
 * as falhas chegam como dado do gateway.
 */
@Service
@RequiredArgsConstructor
public class LookupAddressByCepUseCaseImpl implements LookupAddressByCepUseCase {

    private final AddressLookupGateway addressLookup;

    @Override
    public Result<CepLookupResponse> execute(final LookupAddressByCepQuery query) {
        final Notification notification = Notification.create();
        final Cep cep = notification.validate(() -> Cep.of(query.cep()));
        if (notification.hasErrors()) {
            return Result.failure(CustomerRefusals.from(notification));
        }

        return switch (addressLookup.lookup(cep)) {
            case CepLookupResult.Found found -> Result.success(CepLookupResponse.from(found.address()));
            case CepLookupResult.NotFound ignored -> Result.failure(CustomerRefusals.cepNotFound());
            case CepLookupResult.Unavailable ignored -> Result.failure(CustomerRefusals.cepLookupUnavailable());
        };
    }
}
