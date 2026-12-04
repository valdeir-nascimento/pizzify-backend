package com.pizzify.customer.application.address.lookup;

import com.pizzify.shared.application.Query;

/**
 * Query que consulta os dados de endereço a partir de um CEP informado (bruto, como recebido no path).
 */
public record LookupAddressByCepQuery(String cep) implements Query<CepLookupResponse> {
}
