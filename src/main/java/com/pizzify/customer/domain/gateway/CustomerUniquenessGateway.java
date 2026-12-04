package com.pizzify.customer.domain.gateway;

import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.service.CustomerUniquenessService;
import com.pizzify.customer.domain.valueobject.Email;

/**
 * Port de verificação do domínio Clientes: checagens booleanas que sustentam a
 * invariante de unicidade de e-mail. Consumido pelo serviço de domínio
 * {@link CustomerUniquenessService}. Implementado na infraestrutura.
 */
public interface CustomerUniquenessGateway {

    boolean existsActiveByEmail(Email email);

    boolean existsActiveByEmailExcluding(Email email, CustomerId excludeId);
}
