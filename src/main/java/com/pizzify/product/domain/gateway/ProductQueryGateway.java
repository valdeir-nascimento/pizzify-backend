package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.enums.ProductAvailability;

import java.util.List;

/**
 * Consulta de leitura de produtos com filtros opcionais por categoria e disponibilidade (LIST-001).
 * {@code categoryId}/{@code availability} nulos significam "sem filtro".
 */
public interface ProductQueryGateway {

    List<Product> findAll(CategoryId categoryId, ProductAvailability availability, int page, int size);

    long count(CategoryId categoryId, ProductAvailability availability);
}
