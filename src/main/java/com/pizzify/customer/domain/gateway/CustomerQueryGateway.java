package com.pizzify.customer.domain.gateway;

import com.pizzify.customer.domain.aggregate.Customer;

import java.util.List;

/**
 * Port de consulta do domínio Clientes: leituras de listagem/contagem (lado de
 * leitura). Separado da persistência e da verificação para que cada cliente
 * dependa só do que usa. Implementado na infraestrutura.
 */
public interface CustomerQueryGateway {
    List<Customer> findActive(int page, int size);

    long countActive();
}
