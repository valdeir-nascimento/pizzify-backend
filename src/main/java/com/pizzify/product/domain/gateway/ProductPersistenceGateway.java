package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;

import java.util.Optional;

public interface ProductPersistenceGateway {

    Product save(Product product);

    Optional<Product> findById(ProductId id);
}
